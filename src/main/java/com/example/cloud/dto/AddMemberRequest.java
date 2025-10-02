package com.example.cloud.dto;

import jakarta.validation.constraints.NotBlank;

public class AddMemberRequest {
    @NotBlank
    private String userId;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
