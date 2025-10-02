package com.example.cloud.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileNode {
    private final String id;
    private final boolean folder;
    private String name;
    private final String ownerId;
    private final SpaceType spaceType;
    private final String spaceId;
    private String parentId;
    private long size;
    private Instant createdAt;
    private Instant updatedAt;
    private final List<String> versions = new ArrayList<>();
    private SharePermission permission = new SharePermission();
    private ShareTarget shareTarget = new ShareTarget();

    public FileNode(String name, boolean folder, String ownerId, SpaceType spaceType, String spaceId, String parentId) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.folder = folder;
        this.ownerId = ownerId;
        this.spaceType = spaceType;
        this.spaceId = spaceId;
        this.parentId = parentId;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getId() {
        return id;
    }

    public boolean isFolder() {
        return folder;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public SpaceType getSpaceType() {
        return spaceType;
    }

    public String getSpaceId() {
        return spaceId;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void touch() {
        this.updatedAt = Instant.now();
    }

    public List<String> getVersions() {
        return versions;
    }

    public SharePermission getPermission() {
        return permission;
    }

    public void setPermission(SharePermission permission) {
        this.permission = permission;
    }

    public ShareTarget getShareTarget() {
        return shareTarget;
    }

    public void setShareTarget(ShareTarget shareTarget) {
        this.shareTarget = shareTarget;
    }
}
