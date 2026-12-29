package com.restaurant.payment_service.provider;

public record CheckoutSession(
        String providerReference,
        String checkoutUrl
) {
}
