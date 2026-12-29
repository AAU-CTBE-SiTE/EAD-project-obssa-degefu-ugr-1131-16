package com.restaurant.payment_service.controller;

import com.restaurant.payment_service.dto.CreatePaymentRequest;
import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreatePaymentRequest request) {
        return paymentService.create(jwt, request);
    }

    @GetMapping
    public List<PaymentResponse> listMine(@AuthenticationPrincipal Jwt jwt) {
        return paymentService.listMine(jwt);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getMine(@AuthenticationPrincipal Jwt jwt, @PathVariable Long paymentId) {
        return paymentService.getMine(jwt, paymentId);
    }

    @GetMapping("/orders/{orderId}")
    public PaymentResponse getMineByOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return paymentService.getMineByOrderId(jwt, orderId);
    }
}
