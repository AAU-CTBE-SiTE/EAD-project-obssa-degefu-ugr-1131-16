package com.restaurant.order_service.client;

import java.math.BigDecimal;

public record BranchMenuItemClientResponse(
        Long foodItemId,
        String sku,
        String name,
        BigDecimal price,
        boolean available
) {
}
