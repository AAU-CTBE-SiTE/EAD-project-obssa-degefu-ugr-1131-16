package com.restaurant.customer_service.service;

import com.restaurant.customer_service.dto.ProfileResponse;
import com.restaurant.customer_service.dto.ProfileUpdateRequest;
import com.restaurant.customer_service.entity.CustomerProfile;
import com.restaurant.customer_service.repository.CustomerProfileRepository;
import com.restaurant.customer_service.security.JwtUsers;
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
        Long userId = JwtUsers.userId(jwt);
        CustomerProfile profile = customerProfileRepository.findByUserId(userId)
                .orElseGet(() -> createEmpty(userId));
        return ProfileResponse.from(profile);
    }

    @Transactional
    public ProfileResponse update(Jwt jwt, ProfileUpdateRequest request) {
        Long userId = JwtUsers.userId(jwt);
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
}
