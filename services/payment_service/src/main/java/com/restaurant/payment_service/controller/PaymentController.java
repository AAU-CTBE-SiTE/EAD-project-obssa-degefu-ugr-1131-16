package com.restaurant.payment_service.controller;

import com.restaurant.payment_service.dto.CreatePaymentRequest;
import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody CreatePaymentRequest request
    ) {
        var result = paymentService.create(jwt, request, idempotencyKey);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.payment());
    }

    @GetMapping
    public Page<PaymentResponse> listMine(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return paymentService.listMine(jwt, pageable);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getMine(@AuthenticationPrincipal Jwt jwt, @PathVariable Long paymentId) {
        return paymentService.getMine(jwt, paymentId);
    }

    @GetMapping("/orders/{orderId}")
    public PaymentResponse getMineByOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return paymentService.getMineByOrderId(jwt, orderId);
    }

    @PostMapping("/{paymentId}/verify")
    public PaymentResponse verify(@AuthenticationPrincipal Jwt jwt, @PathVariable Long paymentId) {
        return paymentService.verifyMine(jwt, paymentId);
    }
}
