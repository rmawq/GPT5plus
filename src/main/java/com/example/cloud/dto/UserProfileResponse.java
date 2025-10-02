package com.example.cloud.dto;

import com.example.cloud.domain.SecurityQuestion;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.domain.UserRole;

import java.time.Instant;
import java.util.List;

public record UserProfileResponse(
        String id,
        String username,
        UserRole role,
        boolean active,
        String name,
        String phone,
        String employeeNo,
        String gender,
        String email,
        Integer age,
        String title,
        String departmentId,
        Instant createdAt,
        Instant updatedAt,
        List<SecurityQuestion> securityQuestions
) {
    public static UserProfileResponse from(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                profile.getUsername(),
                profile.getRole(),
                profile.isActive(),
                profile.getName(),
                profile.getPhone(),
                profile.getEmployeeNo(),
                profile.getGender(),
                profile.getEmail(),
                profile.getAge(),
                profile.getTitle(),
                profile.getDepartmentId(),
                profile.getCreatedAt(),
                profile.getUpdatedAt(),
                profile.getSecurityQuestions()
        );
    }
}
