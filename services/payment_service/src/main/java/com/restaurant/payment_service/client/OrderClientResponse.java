package com.restaurant.payment_service.client;

import java.math.BigDecimal;

public record OrderClientResponse(
        Long id,
        Long customerUserId,
        Long branchId,
        String fulfillmentType,
        String status,
        String paymentStatus,
        BigDecimal total
) {
}
