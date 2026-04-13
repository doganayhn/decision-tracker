package com.decisiontracker.dto.auth;

public record AuthResponse(
        String token,
        String username
) {
}
