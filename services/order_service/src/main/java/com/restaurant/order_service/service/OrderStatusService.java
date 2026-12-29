package com.restaurant.order_service.service;

import com.restaurant.order_service.client.PaymentClient;
import com.restaurant.order_service.client.PaymentClientResponse;
import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.entity.Order.FulfillmentType;
import com.restaurant.order_service.entity.Order.PaymentStatus;
import com.restaurant.order_service.entity.Order.Status;
import com.restaurant.order_service.exception.ConflictException;
import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.repository.OrderRepository;
import com.restaurant.order_service.security.AccessTokenResolver;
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
    private final PaymentClient paymentClient;
    private final AccessTokenResolver accessTokenResolver;

    public OrderStatusService(
            OrderRepository orderRepository,
            PaymentClient paymentClient,
            AccessTokenResolver accessTokenResolver
    ) {
        this.orderRepository = orderRepository;
        this.paymentClient = paymentClient;
        this.accessTokenResolver = accessTokenResolver;
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, Status nextStatus) {
        Order order = getOrder(orderId);
        if (nextStatus == Status.CONFIRMED) {
            markPaidIfPaymentReceived(order, true);
        }
        transition(order, nextStatus);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse markPaidForCustomer(Jwt jwt, Long orderId) {
        Long customerUserId = JwtUsers.userId(jwt);
        Order order = orderRepository.findByIdAndCustomerUserIdWithItems(orderId, customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
        markPaidIfPaymentReceived(order, false);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse markPaidForStaff(Long orderId) {
        Order order = getOrder(orderId);
        markPaidIfPaymentReceived(order, true);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse markPaidInternal(Long orderId) {
        Order order = getOrder(orderId);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return OrderResponse.from(order);
        }
        PaymentClientResponse payment;
        try {
            payment = paymentClient.getInternalPaymentByOrder(order.getId());
        } catch (ResourceNotFoundException exception) {
            throw new ConflictException("Order " + order.getId() + " has not been paid");
        }
        if (!"PAID".equals(payment.status())) {
            throw new ConflictException("Order " + order.getId() + " has not been paid");
        }
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setUpdatedAt(Instant.now());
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

    private void markPaidIfPaymentReceived(Order order, boolean staffLookup) {
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return;
        }
        String token = accessTokenResolver.currentToken();
        PaymentClientResponse payment;
        try {
            payment = staffLookup
                    ? paymentClient.getStaffPaymentByOrder(token, order.getId())
                    : paymentClient.getCustomerPaymentByOrder(token, order.getId());
        } catch (ResourceNotFoundException exception) {
            throw new ConflictException("Order " + order.getId() + " has not been paid");
        }
        if (!"PAID".equals(payment.status())) {
            throw new ConflictException("Order " + order.getId() + " has not been paid");
        }
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setUpdatedAt(Instant.now());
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
