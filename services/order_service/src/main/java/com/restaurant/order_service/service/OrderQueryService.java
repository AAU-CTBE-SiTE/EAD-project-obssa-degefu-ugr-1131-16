package com.restaurant.order_service.service;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.repository.OrderRepository;
import com.restaurant.order_service.security.JwtUsers;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public OrderQueryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> listMine(Jwt jwt) {
        Long customerUserId = JwtUsers.userId(jwt);
        return orderRepository.findByCustomerUserIdWithItems(customerUserId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse getMine(Jwt jwt, Long orderId) {
        Long customerUserId = JwtUsers.userId(jwt);
        return orderRepository.findByIdAndCustomerUserIdWithItems(orderId, customerUserId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
    }
}
