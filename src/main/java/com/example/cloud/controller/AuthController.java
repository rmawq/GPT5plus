package com.example.cloud.controller;

import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.LoginRequest;
import com.example.cloud.dto.RegisterRequest;
import com.example.cloud.dto.TokenResponse;
import com.example.cloud.dto.UserProfileResponse;
import com.example.cloud.service.TokenService;
import com.example.cloud.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final TokenService tokenService;

    public AuthController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserProfile profile = userService.register(request.getUsername(), request.getPassword(), request.getRole());
        return ResponseEntity.ok(UserProfileResponse.from(profile));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request.getUsername(), request.getPassword())
                .map(user -> ResponseEntity.ok(new TokenResponse(tokenService.generateToken(user.getId()))))
                .orElseGet(() -> ResponseEntity.status(403).build());
    }

    @PostMapping("/activate/{userId}")
    public ResponseEntity<Void> activate(@PathVariable String userId) {
        userService.activateUser(userId);
        return ResponseEntity.noContent().build();
    }
}
