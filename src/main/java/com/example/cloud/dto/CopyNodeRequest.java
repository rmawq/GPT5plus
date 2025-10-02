package com.example.cloud.dto;

import jakarta.validation.constraints.NotBlank;

public class CopyNodeRequest {
    @NotBlank
    private String targetParentId;

    public String getTargetParentId() {
        return targetParentId;
    }

    public void setTargetParentId(String targetParentId) {
        this.targetParentId = targetParentId;
    }
}
