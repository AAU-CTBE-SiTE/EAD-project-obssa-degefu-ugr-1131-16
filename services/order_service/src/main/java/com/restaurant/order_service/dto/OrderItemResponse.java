package com.restaurant.order_service.dto;

import com.restaurant.order_service.entity.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long foodItemId,
        String sku,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getFoodItemId(),
                item.getSku(),
                item.getName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }
}
