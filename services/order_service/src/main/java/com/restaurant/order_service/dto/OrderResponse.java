package com.restaurant.order_service.dto;

import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.entity.Order.FulfillmentType;
import com.restaurant.order_service.entity.Order.PaymentStatus;
import com.restaurant.order_service.entity.Order.Status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerUserId,
        Long branchId,
        FulfillmentType fulfillmentType,
        Status status,
        PaymentStatus paymentStatus,
        Long savedAddressId,
        String deliveryStreetAddress,
        String deliverySubCity,
        Double deliveryLatitude,
        Double deliveryLongitude,
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal total,
        Instant createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerUserId(),
                order.getBranchId(),
                order.getFulfillmentType(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getSavedAddressId(),
                order.getDeliveryStreetAddress(),
                order.getDeliverySubCity(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                order.getSubtotal(),
                order.getDeliveryFee(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList()
        );
    }
}
