package com.restaurant.payment_service.dto;

import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.entity.Payment.FulfillmentType;
import com.restaurant.payment_service.entity.Payment.Method;
import com.restaurant.payment_service.entity.Payment.Status;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        Long customerUserId,
        Long branchId,
        FulfillmentType fulfillmentType,
        BigDecimal amount,
        Method method,
        Payment.Provider provider,
        String providerReference,
        String checkoutUrl,
        Status status,
        Instant createdAt,
        Instant paidAt,
        Instant failedAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getCustomerUserId(),
                payment.getBranchId(),
                payment.getFulfillmentType(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getProvider(),
                payment.getProviderReference(),
                payment.getCheckoutUrl(),
                payment.getStatus(),
                payment.getCreatedAt(),
                payment.getPaidAt(),
                payment.getFailedAt()
        );
    }
}
