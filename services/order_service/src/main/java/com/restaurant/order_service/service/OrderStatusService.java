package com.restaurant.order_service.service;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.entity.Order.FulfillmentType;
import com.restaurant.order_service.entity.Order.Status;
import com.restaurant.order_service.exception.ConflictException;
import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.repository.OrderRepository;
import com.restaurant.order_service.security.JwtUsers;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
public class OrderStatusService {

    private static final Map<Status, Set<Status>> DELIVERY_TRANSITIONS = Map.of(
            Status.PENDING, EnumSet.of(Status.CONFIRMED, Status.CANCELLED),
            Status.CONFIRMED, EnumSet.of(Status.PREPARING, Status.CANCELLED),
            Status.PREPARING, EnumSet.of(Status.READY),
            Status.READY, EnumSet.of(Status.OUT_FOR_DELIVERY),
            Status.OUT_FOR_DELIVERY, EnumSet.of(Status.DELIVERED)
    );

    private static final Map<Status, Set<Status>> PICKUP_TRANSITIONS = Map.of(
            Status.PENDING, EnumSet.of(Status.CONFIRMED, Status.CANCELLED),
            Status.CONFIRMED, EnumSet.of(Status.PREPARING, Status.CANCELLED),
            Status.PREPARING, EnumSet.of(Status.READY),
            Status.READY, EnumSet.of(Status.COMPLETED)
    );

    private final OrderRepository orderRepository;

    public OrderStatusService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, Status nextStatus) {
        Order order = getOrder(orderId);
        transition(order, nextStatus);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancelMine(Jwt jwt, Long orderId) {
        Long customerUserId = JwtUsers.userId(jwt);
        Order order = orderRepository.findByIdAndCustomerUserIdWithItems(orderId, customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
        transition(order, Status.CANCELLED);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancelForStaff(Long orderId) {
        Order order = getOrder(orderId);
        transition(order, Status.CANCELLED);
        return OrderResponse.from(order);
    }

    private Order getOrder(Long orderId) {
        return orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
    }

    private void transition(Order order, Status nextStatus) {
        Set<Status> allowed = allowedNext(order).getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new ConflictException(
                    "Order " + order.getId() + " cannot move from " + order.getStatus() + " to " + nextStatus
            );
        }
        order.setStatus(nextStatus);
        order.setUpdatedAt(Instant.now());
    }

    private Map<Status, Set<Status>> allowedNext(Order order) {
        return order.getFulfillmentType() == FulfillmentType.DELIVERY
                ? DELIVERY_TRANSITIONS
                : PICKUP_TRANSITIONS;
    }
}
