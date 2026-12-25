package com.restaurant.customer_service.dto;

import com.restaurant.customer_service.entity.CustomerProfile;

public record ProfileResponse(
        Long userId,
        String fullName,
        String phone
) {
    public static ProfileResponse from(CustomerProfile profile) {
        return new ProfileResponse(
                profile.getUserId(),
                profile.getFullName(),
                profile.getPhone()
        );
    }
}
