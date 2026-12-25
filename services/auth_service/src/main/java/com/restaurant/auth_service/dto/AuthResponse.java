package com.restaurant.auth_service.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMinutes,
        UserResponse user
) {
}
