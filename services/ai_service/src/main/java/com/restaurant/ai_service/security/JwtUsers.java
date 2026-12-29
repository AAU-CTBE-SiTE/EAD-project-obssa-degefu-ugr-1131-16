package com.restaurant.ai_service.security;

import com.restaurant.ai_service.exception.UnauthorizedException;
import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtUsers {

    private JwtUsers() {
    }

    public static Long userId(Jwt jwt) {
        Object claim = jwt.getClaim("userId");
        if (claim instanceof Number number) {
            return number.longValue();
        }
        if (claim instanceof String text && !text.isBlank()) {
            return Long.valueOf(text);
        }
        throw new UnauthorizedException("Token is missing the user id");
    }

    public static String role(Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (role == null || role.isBlank()) {
            throw new UnauthorizedException("Token is missing the role");
        }
        return role;
    }
}
