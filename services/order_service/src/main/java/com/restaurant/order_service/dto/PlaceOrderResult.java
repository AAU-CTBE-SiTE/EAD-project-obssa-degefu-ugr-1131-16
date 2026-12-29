package com.restaurant.order_service.dto;

public record PlaceOrderResult(
        OrderResponse order,
        boolean created
) {
}
