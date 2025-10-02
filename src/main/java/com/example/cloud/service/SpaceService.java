package com.example.cloud.service;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.SharePermission;
import com.example.cloud.domain.ShareTarget;
import com.example.cloud.domain.SpaceType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class SpaceService {
    private final Map<String, FileNode> nodes = new ConcurrentHashMap<>();
    private final RecycleBinService recycleBinService;

    public SpaceService(RecycleBinService recycleBinService) {
        this.recycleBinService = recycleBinService;
    }

    public FileNode createFolder(String ownerId, String name, SpaceType spaceType, String spaceId, String parentId) {
        FileNode node = new FileNode(name, true, ownerId, spaceType, spaceId, parentId);
        nodes.put(node.getId(), node);
        return node;
    }

    public FileNode uploadFile(String ownerId, String name, SpaceType spaceType, String spaceId, String parentId, long size) {
        FileNode node = new FileNode(name, false, ownerId, spaceType, spaceId, parentId);
        node.setSize(size);
        node.getVersions().add("v1");
        nodes.put(node.getId(), node);
        return node;
    }

    public List<FileNode> listSpace(SpaceType spaceType, String spaceId) {
        return nodes.values().stream()
                .filter(node -> node.getSpaceType() == spaceType && node.getSpaceId().equals(spaceId))
                .collect(Collectors.toList());
    }

    public List<FileNode> listChildren(String parentId) {
        return nodes.values().stream()
                .filter(node -> parentId == null ? node.getParentId() == null : parentId.equals(node.getParentId()))
                .collect(Collectors.toList());
    }

    public List<FileNode> listSharedWithUser(String userId, List<String> departmentIds) {
        return nodes.values().stream()
                .filter(FileNode::isFolder)
                .filter(node -> {
                    ShareTarget target = node.getShareTarget();
                    if (target.isShareToAll()) {
                        return true;
                    }
                    if (target.getUserIds().contains(userId)) {
                        return true;
                    }
                    if (departmentIds != null) {
                        return departmentIds.stream().anyMatch(target.getDepartmentIds()::contains);
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    public Optional<FileNode> findById(String fileId) {
        return Optional.ofNullable(nodes.get(fileId));
    }

    public void deleteNode(String userId, String fileId) {
        FileNode node = nodes.remove(fileId);
        if (node != null) {
            recycleBinService.addItem(userId, node);
        }
    }

    public void restoreNode(FileNode node) {
        nodes.put(node.getId(), node);
    }

    public void renameNode(String fileId, String newName) {
        FileNode node = requireNode(fileId);
        node.setName(newName);
        node.touch();
    }

    public void moveNode(String fileId, String newParentId) {
        FileNode node = requireNode(fileId);
        node.setParentId(newParentId);
        node.touch();
    }

    public FileNode copyNode(String fileId, String ownerId, String newParentId) {
        FileNode source = requireNode(fileId);
        FileNode copy = new FileNode(source.getName(), source.isFolder(), ownerId,
                source.getSpaceType(), source.getSpaceId(), newParentId);
        copy.setSize(source.getSize());
        copy.getVersions().addAll(source.getVersions());
        SharePermission permission = new SharePermission(
                source.getPermission().isAllowDownload(),
                source.getPermission().isAllowUpload(),
                source.getPermission().isAllowModify(),
                source.getPermission().isAllowMutualView(),
                source.getPermission().isOpen()
        );
        ShareTarget shareTarget = new ShareTarget();
        shareTarget.setShareToAll(source.getShareTarget().isShareToAll());
        shareTarget.getUserIds().addAll(source.getShareTarget().getUserIds());
        shareTarget.getDepartmentIds().addAll(source.getShareTarget().getDepartmentIds());
        copy.setPermission(permission);
        copy.setShareTarget(shareTarget);
        nodes.put(copy.getId(), copy);
        return copy;
    }

    public void updateShare(String fileId, SharePermission permission, ShareTarget shareTarget) {
        FileNode node = requireNode(fileId);
        node.setPermission(permission);
        node.setShareTarget(shareTarget);
        node.touch();
    }

    public List<FileNode> search(String keyword) {
        String normalized = keyword.toLowerCase();
        return nodes.values().stream()
                .filter(node -> node.getName().toLowerCase().contains(normalized))
                .collect(Collectors.toList());
    }

    public List<FileNode> listAll() {
        return new ArrayList<>(nodes.values());
    }

    private FileNode requireNode(String fileId) {
        FileNode node = nodes.get(fileId);
        if (node == null) {
            throw new IllegalArgumentException("file not found");
        }
        return node;
    }
}
