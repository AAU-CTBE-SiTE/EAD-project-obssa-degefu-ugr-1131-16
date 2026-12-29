package com.restaurant.auth_service.controller;

import com.restaurant.auth_service.dto.AuthResponse;
import com.restaurant.auth_service.dto.LoginRequest;
import com.restaurant.auth_service.dto.RefreshRequest;
import com.restaurant.auth_service.dto.RegisterRequest;
import com.restaurant.auth_service.dto.UserResponse;
import com.restaurant.auth_service.security.AuthCookieService;
import com.restaurant.auth_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthCookieService authCookieService;

    public AuthController(AuthService authService, AuthCookieService authCookieService) {
        this.authService = authService;
        this.authCookieService = authCookieService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        return writeAuthCookies(authService.register(request), response);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        return writeAuthCookies(authService.login(request), response);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody(required = false) RefreshRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse response
    ) {
        String refreshToken = authCookieService.resolveRefreshToken(
                httpRequest,
                request == null ? null : request.refreshToken()
        );
        return writeAuthCookies(authService.refresh(refreshToken), response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestBody(required = false) RefreshRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse response
    ) {
        String refreshToken = authCookieService.resolveRefreshToken(
                httpRequest,
                request == null ? null : request.refreshToken()
        );
        authService.logout(refreshToken);
        authCookieService.clearTokenCookie(response);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.currentUser(jwt.getSubject());
    }

    private AuthResponse writeAuthCookies(AuthResponse authResponse, HttpServletResponse response) {
        authCookieService.addTokenCookie(response, authResponse.token());
        authCookieService.addRefreshCookie(response, authResponse.refreshToken());
        return authResponse;
    }
}
