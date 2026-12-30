package com.restaurant.customer_service.controller;

import com.restaurant.customer_service.dto.ProfileResponse;
import com.restaurant.customer_service.dto.ProfileUpdateRequest;
import com.restaurant.customer_service.service.CustomerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customer profile", description = "Signed-in customer name and phone")
@SecurityRequirement(name = "bearerAuth")
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    public CustomerProfileController(CustomerProfileService customerProfileService) {
        this.customerProfileService = customerProfileService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get or create the current customer profile")
    public ProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return customerProfileService.getOrCreate(jwt);
    }

    @PutMapping("/me")
    @Operation(summary = "Update the current customer profile")
    public ProfileResponse updateMe(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProfileUpdateRequest request
    ) {
        return customerProfileService.update(jwt, request);
    }
}
