package com.restaurant.auth_service.dto;

public record AuthResponse(
        String token,
        String refreshToken,
        String tokenType,
        long expiresInMinutes,
        UserResponse user
) {
}
