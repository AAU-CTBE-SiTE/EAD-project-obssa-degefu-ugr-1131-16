package com.restaurant.auth_service.service;

import com.restaurant.auth_service.entity.RefreshToken;
import com.restaurant.auth_service.entity.UserAccount;
import com.restaurant.auth_service.exception.UnauthorizedException;
import com.restaurant.auth_service.repository.RefreshTokenRepository;
import com.restaurant.auth_service.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserAccountRepository userAccountRepository;
    private final long refreshExpirationDays;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            UserAccountRepository userAccountRepository,
            @Value("${jwt.refresh-expiration-days}") long refreshExpirationDays
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userAccountRepository = userAccountRepository;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    @Transactional
    public String issue(UserAccount userAccount) {
        String rawToken = newRawToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userAccount.getId());
        refreshToken.setTokenHash(hash(rawToken));
        refreshToken.setExpiresAt(Instant.now().plus(refreshExpirationDays, ChronoUnit.DAYS));
        refreshToken.setRevoked(false);
        refreshToken.setCreatedAt(Instant.now());
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    @Transactional
    public UserAccount consume(String rawToken) {
        RefreshToken stored = requireActive(rawToken);
        stored.setRevoked(true);
        UserAccount userAccount = userAccountRepository.findById(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));
        if (!userAccount.isEnabled()) {
            throw new UnauthorizedException("Refresh token is invalid");
        }
        return userAccount;
    }

    @Transactional
    public void revoke(String rawToken) {
        if (!StringUtils.hasText(rawToken)) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hash(rawToken.trim()))
                .ifPresent(token -> token.setRevoked(true));
    }

    private RefreshToken requireActive(String rawToken) {
        if (!StringUtils.hasText(rawToken)) {
            throw new UnauthorizedException("Refresh token is required");
        }

        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(rawToken.trim()))
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token is invalid");
        }
        return stored;
    }

    private String newRawToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
