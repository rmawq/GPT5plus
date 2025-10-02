package com.example.cloud.domain;

import java.time.Instant;
import java.util.UUID;

public class RecycleItem {
    private final String id;
    private final String fileId;
    private final String ownerId;
    private final Instant deletedAt;
    private final FileNode snapshot;

    public RecycleItem(String fileId, String ownerId, FileNode snapshot) {
        this.id = UUID.randomUUID().toString();
        this.fileId = fileId;
        this.ownerId = ownerId;
        this.deletedAt = Instant.now();
        this.snapshot = snapshot;
    }

    public String getId() {
        return id;
    }

    public String getFileId() {
        return fileId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public FileNode getSnapshot() {
        return snapshot;
    }
}
