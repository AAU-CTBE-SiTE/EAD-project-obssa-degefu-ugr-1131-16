package com.restaurant.order_service.service;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.repository.OrderRepository;
import com.restaurant.order_service.security.JwtUsers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public OrderQueryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Page<OrderResponse> listMine(Jwt jwt, Pageable pageable) {
        Long customerUserId = JwtUsers.userId(jwt);
        Page<Order> page = orderRepository.findByCustomerUserId(customerUserId, withDefaultSort(pageable));
        return toResponsePage(page);
    }

    public OrderResponse getMine(Jwt jwt, Long orderId) {
        Long customerUserId = JwtUsers.userId(jwt);
        return orderRepository.findByIdAndCustomerUserIdWithItems(orderId, customerUserId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
    }

    public Page<OrderResponse> listForStaff(Long branchId, Order.Status status, Pageable pageable) {
        Page<Order> page = orderRepository.findStaffOrders(branchId, status, withDefaultSort(pageable));
        return toResponsePage(page);
    }

    private Page<OrderResponse> toResponsePage(Page<Order> page) {
        if (page.isEmpty()) {
            return Page.empty(page.getPageable());
        }

        List<Long> orderIds = page.getContent().stream().map(Order::getId).toList();
        Map<Long, Order> ordersById = orderRepository.findByIdInWithItems(orderIds).stream()
                .collect(Collectors.toMap(Order::getId, Function.identity()));
        List<OrderResponse> content = orderIds.stream()
                .map(ordersById::get)
                .map(OrderResponse::from)
                .toList();
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    private Pageable withDefaultSort(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public OrderResponse getForStaff(Long orderId) {
        return orderRepository.findByIdWithItems(orderId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " was not found"));
    }
}
