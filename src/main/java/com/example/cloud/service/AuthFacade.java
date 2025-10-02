package com.example.cloud.service;

import com.example.cloud.domain.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class AuthFacade {
    private final TokenService tokenService;
    private final UserService userService;

    public AuthFacade(TokenService tokenService, UserService userService) {
        this.tokenService = tokenService;
        this.userService = userService;
    }

    public UserProfile requireUser(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("missing token");
        }
        String userId = tokenService.resolveUserId(token)
                .orElseThrow(() -> new IllegalArgumentException("invalid token"));
        return userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
    }
}
