package com.restaurant.order_service.client;

public record PaymentClientResponse(
        Long id,
        Long orderId,
        String status
) {
}
