package com.restaurant.payment_service.security;

import com.restaurant.payment_service.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class InternalSecretVerifier {

    private final String internalSecret;

    public InternalSecretVerifier(@Value("${internal.service-secret}") String internalSecret) {
        this.internalSecret = internalSecret;
    }

    public void require(String providedSecret) {
        if (!StringUtils.hasText(providedSecret)
                || !MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new UnauthorizedException("Internal service secret is invalid");
        }
    }
}
