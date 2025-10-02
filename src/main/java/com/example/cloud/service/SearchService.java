package com.example.cloud.service;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.SpaceType;
import com.example.cloud.domain.UserProfile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SearchService {
    private final SpaceService spaceService;
    private final UserService userService;
    private final DepartmentService departmentService;

    public SearchService(SpaceService spaceService, UserService userService, DepartmentService departmentService) {
        this.spaceService = spaceService;
        this.userService = userService;
        this.departmentService = departmentService;
    }

    public List<FileNode> search(String userId, String keyword) {
        UserProfile user = userService.findById(userId).orElse(null);
        if (user == null) {
            return List.of();
        }
        Set<String> departmentIds = new HashSet<>();
        if (user.getDepartmentId() != null) {
            departmentIds.add(user.getDepartmentId());
        }
        departmentService.allDepartments().stream()
                .filter(department -> department.getMemberIds().contains(userId))
                .forEach(department -> departmentIds.add(department.getId()));

        return spaceService.search(keyword).stream()
                .filter(node -> isAccessible(userId, departmentIds, node))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private boolean isAccessible(String userId, Set<String> departmentIds, FileNode node) {
        if (node.getOwnerId().equals(userId)) {
            return true;
        }
        return switch (node.getSpaceType()) {
            case PERSONAL, SHARED -> matchesShare(node, userId, departmentIds);
            case DEPARTMENT -> departmentIds.contains(node.getSpaceId()) || matchesShare(node, userId, departmentIds);
            case ENTERPRISE -> matchesShare(node, userId, departmentIds) || node.getPermission().isOpen();
        };
    }

    private boolean matchesShare(FileNode node, String userId, Set<String> departmentIds) {
        if (node.getShareTarget().isShareToAll()) {
            return true;
        }
        if (node.getShareTarget().getUserIds().contains(userId)) {
            return true;
        }
        return departmentIds.stream().anyMatch(node.getShareTarget().getDepartmentIds()::contains);
    }
}
