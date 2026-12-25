package com.restaurant.customer_service.service;

import com.restaurant.customer_service.dto.ProfileResponse;
import com.restaurant.customer_service.dto.ProfileUpdateRequest;
import com.restaurant.customer_service.entity.CustomerProfile;
import com.restaurant.customer_service.exception.UnauthorizedException;
import com.restaurant.customer_service.repository.CustomerProfileRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileService(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public ProfileResponse getOrCreate(Jwt jwt) {
        Long userId = userId(jwt);
        CustomerProfile profile = customerProfileRepository.findByUserId(userId)
                .orElseGet(() -> createEmpty(userId));
        return ProfileResponse.from(profile);
    }

    @Transactional
    public ProfileResponse update(Jwt jwt, ProfileUpdateRequest request) {
        Long userId = userId(jwt);
        CustomerProfile profile = customerProfileRepository.findByUserId(userId)
                .orElseGet(() -> createEmpty(userId));
        profile.setFullName(request.fullName().trim());
        profile.setPhone(request.phone().trim());
        profile.setUpdatedAt(Instant.now());
        return ProfileResponse.from(profile);
    }

    private CustomerProfile createEmpty(Long userId) {
        CustomerProfile profile = new CustomerProfile();
        profile.setUserId(userId);
        Instant now = Instant.now();
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);
        return customerProfileRepository.save(profile);
    }

    private Long userId(Jwt jwt) {
        Object claim = jwt.getClaim("userId");
        if (claim instanceof Number number) {
            return number.longValue();
        }
        if (claim instanceof String text && !text.isBlank()) {
            return Long.valueOf(text);
        }
        throw new UnauthorizedException("Token is missing the user id");
    }
}
