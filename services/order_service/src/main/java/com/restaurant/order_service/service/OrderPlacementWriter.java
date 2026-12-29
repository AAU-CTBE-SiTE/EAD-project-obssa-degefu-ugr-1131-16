package com.restaurant.order_service.service;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.dto.PlaceOrderResult;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderPlacementWriter {

    private final OrderRepository orderRepository;

    public OrderPlacementWriter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PlaceOrderResult saveNew(Order order) {
        return new PlaceOrderResult(OrderResponse.from(orderRepository.saveAndFlush(order)), true);
    }
}
