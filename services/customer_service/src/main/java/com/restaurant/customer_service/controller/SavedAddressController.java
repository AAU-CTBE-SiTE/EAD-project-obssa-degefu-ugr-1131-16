package com.restaurant.customer_service.controller;

import com.restaurant.customer_service.dto.AddressRequest;
import com.restaurant.customer_service.dto.AddressResponse;
import com.restaurant.customer_service.service.SavedAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/me/addresses")
@Tag(name = "Saved addresses", description = "Customer delivery addresses with map coordinates")
@SecurityRequirement(name = "bearerAuth")
public class SavedAddressController {

    private final SavedAddressService savedAddressService;

    public SavedAddressController(SavedAddressService savedAddressService) {
        this.savedAddressService = savedAddressService;
    }

    @GetMapping
    @Operation(summary = "List saved addresses")
    public List<AddressResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return savedAddressService.list(jwt);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Save a delivery address with latitude and longitude")
    public AddressResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressRequest request) {
        return savedAddressService.create(jwt, request);
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update a saved address")
    public AddressResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request
    ) {
        return savedAddressService.update(jwt, addressId, request);
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a saved address")
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long addressId) {
        savedAddressService.delete(jwt, addressId);
    }
}
