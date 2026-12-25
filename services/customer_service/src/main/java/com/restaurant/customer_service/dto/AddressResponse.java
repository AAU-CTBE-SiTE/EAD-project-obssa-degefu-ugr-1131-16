package com.restaurant.customer_service.dto;

import com.restaurant.customer_service.entity.SavedAddress;

public record AddressResponse(
        Long id,
        String label,
        String streetAddress,
        String subCity,
        double latitude,
        double longitude,
        boolean defaultAddress
) {
    public static AddressResponse from(SavedAddress address) {
        return new AddressResponse(
                address.getId(),
                address.getLabel(),
                address.getStreetAddress(),
                address.getSubCity(),
                address.getLatitude(),
                address.getLongitude(),
                address.isDefaultAddress()
        );
    }
}
