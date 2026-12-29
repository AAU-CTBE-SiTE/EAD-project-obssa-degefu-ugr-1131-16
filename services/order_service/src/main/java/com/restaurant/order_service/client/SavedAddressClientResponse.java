package com.restaurant.order_service.client;

public record SavedAddressClientResponse(
        Long id,
        String streetAddress,
        String subCity,
        double latitude,
        double longitude
) {
}
