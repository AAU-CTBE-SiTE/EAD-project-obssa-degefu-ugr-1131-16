package com.restaurant.auth_service.service;

import com.restaurant.auth_service.dto.AuthResponse;
import com.restaurant.auth_service.dto.LoginRequest;
import com.restaurant.auth_service.dto.RegisterRequest;
import com.restaurant.auth_service.dto.UserResponse;
import com.restaurant.auth_service.entity.UserAccount;
import com.restaurant.auth_service.entity.UserAccount.Role;
import com.restaurant.auth_service.exception.ConflictException;
import com.restaurant.auth_service.exception.UnauthorizedException;
import com.restaurant.auth_service.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final RefreshTokenService refreshTokenService;
    private final long expirationMinutes;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            RefreshTokenService refreshTokenService,
            @Value("${jwt.expiration-minutes}") long expirationMinutes
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.refreshTokenService = refreshTokenService;
        this.expirationMinutes = expirationMinutes;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email " + email + " is already registered");
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setEmail(email);
        userAccount.setPasswordHash(passwordEncoder.encode(request.password()));
        userAccount.setRole(Role.CUSTOMER);
        userAccount.setEnabled(true);
        userAccount.setCreatedAt(Instant.now());

        UserAccount saved = userAccountRepository.save(userAccount);
        return toAuthResponse(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!userAccount.isEnabled() || !passwordEncoder.matches(request.password(), userAccount.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return toAuthResponse(userAccount);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String email) {
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated account was not found"));
        return UserResponse.from(userAccount);
    }

    private AuthResponse toAuthResponse(UserAccount userAccount) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(userAccount.getEmail())
                .claim("userId", userAccount.getId())
                .claim("role", userAccount.getRole().name())
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();

        return new AuthResponse(
                token,
                refreshTokenService.issue(userAccount),
                "Bearer",
                expirationMinutes,
                UserResponse.from(userAccount)
        );
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        UserAccount userAccount = refreshTokenService.consume(rawRefreshToken);
        return toAuthResponse(userAccount);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }
}
