package com.restaurant.auth_service.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthCookieService {

    public static final String COOKIE_NAME = "access_token";

    private final long expirationMinutes;
    private final boolean secureCookie;

    public AuthCookieService(
            @Value("${jwt.expiration-minutes}") long expirationMinutes,
            @Value("${jwt.cookie-secure:false}") boolean secureCookie
    ) {
        this.expirationMinutes = expirationMinutes;
        this.secureCookie = secureCookie;
    }

    public void addTokenCookie(HttpServletResponse response, String token) {
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(token, Duration.ofMinutes(expirationMinutes)).toString());
    }

    public void clearTokenCookie(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie("", Duration.ZERO).toString());
    }

    private ResponseCookie buildCookie(String token, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .sameSite("Lax")
                .maxAge(maxAge)
                .build();
    }
}
