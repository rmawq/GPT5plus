package com.example.cloud.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public String generateToken(String userId) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, userId);
        return token;
    }

    public Optional<String> resolveUserId(String token) {
        return Optional.ofNullable(tokens.get(token));
    }
}
