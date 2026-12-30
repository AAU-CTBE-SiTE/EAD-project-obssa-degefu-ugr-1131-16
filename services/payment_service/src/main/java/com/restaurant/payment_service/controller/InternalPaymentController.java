package com.restaurant.payment_service.controller;

import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.security.InternalSecretVerifier;
import com.restaurant.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/api/v1/internal/payments")
public class InternalPaymentController {

    private final PaymentService paymentService;
    private final InternalSecretVerifier internalSecretVerifier;

    public InternalPaymentController(PaymentService paymentService, InternalSecretVerifier internalSecretVerifier) {
        this.paymentService = paymentService;
        this.internalSecretVerifier = internalSecretVerifier;
    }

    @GetMapping("/orders/{orderId}")
    public PaymentResponse getByOrder(
            @RequestHeader(value = "X-Internal-Secret", required = false) String internalSecret,
            @PathVariable Long orderId
    ) {
        internalSecretVerifier.require(internalSecret);
        return paymentService.getForStaffByOrderId(orderId);
    }
}
