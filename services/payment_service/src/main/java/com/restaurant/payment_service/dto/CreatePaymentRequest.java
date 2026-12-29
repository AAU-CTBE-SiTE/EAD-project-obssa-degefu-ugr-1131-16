package com.restaurant.payment_service.dto;

import com.restaurant.payment_service.entity.Payment;
import jakarta.validation.constraints.NotNull;

public record CreatePaymentRequest(
        @NotNull Long orderId,
        @NotNull Payment.Method method
) {
}
