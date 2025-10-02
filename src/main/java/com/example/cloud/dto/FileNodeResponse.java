package com.example.cloud.dto;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.SharePermission;
import com.example.cloud.domain.ShareTarget;
import com.example.cloud.domain.SpaceType;

import java.time.Instant;
import java.util.List;

public record FileNodeResponse(
        String id,
        String name,
        boolean folder,
        String ownerId,
        SpaceType spaceType,
        String spaceId,
        String parentId,
        long size,
        Instant createdAt,
        Instant updatedAt,
        List<String> versions,
        SharePermission permission,
        ShareTarget shareTarget
) {
    public static FileNodeResponse from(FileNode node) {
        return new FileNodeResponse(
                node.getId(),
                node.getName(),
                node.isFolder(),
                node.getOwnerId(),
                node.getSpaceType(),
                node.getSpaceId(),
                node.getParentId(),
                node.getSize(),
                node.getCreatedAt(),
                node.getUpdatedAt(),
                node.getVersions(),
                node.getPermission(),
                node.getShareTarget()
        );
    }
}
