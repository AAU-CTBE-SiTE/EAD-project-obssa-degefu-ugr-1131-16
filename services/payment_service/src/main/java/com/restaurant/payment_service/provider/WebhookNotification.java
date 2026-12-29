package com.restaurant.payment_service.provider;

import com.restaurant.payment_service.entity.Payment;

public record WebhookNotification(
        String providerReference,
        Payment.Status status
) {
}
