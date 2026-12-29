package com.restaurant.order_service.dto;

import com.restaurant.order_service.entity.Order.FulfillmentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PlaceOrderRequest(
        @NotNull Long branchId,
        @NotNull FulfillmentType fulfillmentType,
        Long savedAddressId,
        @Valid DeliveryAddressRequest deliveryAddress,
        @NotEmpty List<@Valid OrderItemRequest> items
) {
}
