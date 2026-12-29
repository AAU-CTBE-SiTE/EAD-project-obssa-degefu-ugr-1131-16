package com.restaurant.payment_service.dto;

public record CreatePaymentResult(
        PaymentResponse payment,
        boolean created
) {
}
