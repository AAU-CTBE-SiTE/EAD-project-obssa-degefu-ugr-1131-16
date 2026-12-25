package com.restaurant.auth_service.dto;

import com.restaurant.auth_service.entity.UserAccount;
import com.restaurant.auth_service.entity.UserAccount.Role;

public record UserResponse(
        Long id,
        String email,
        Role role
) {
    public static UserResponse from(UserAccount userAccount) {
        return new UserResponse(
                userAccount.getId(),
                userAccount.getEmail(),
                userAccount.getRole()
        );
    }
}
