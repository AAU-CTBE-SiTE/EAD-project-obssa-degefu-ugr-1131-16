package com.restaurant.order_service.dto;

import com.restaurant.order_service.entity.Order.Status;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull Status status
) {
}
