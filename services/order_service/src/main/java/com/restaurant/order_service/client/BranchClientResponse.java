package com.restaurant.order_service.client;

import java.time.LocalTime;

public record BranchClientResponse(
        Long branchId,
        String branchName,
        boolean active,
        boolean deliveryEnabled,
        LocalTime openTime,
        LocalTime closeTime
) {
}
