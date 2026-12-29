package com.restaurant.payment_service.service;

import com.restaurant.payment_service.client.OrderClient;
import com.restaurant.payment_service.client.OrderClientResponse;
import com.restaurant.payment_service.dto.CreatePaymentRequest;
import com.restaurant.payment_service.dto.CreatePaymentResult;
import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.exception.BadRequestException;
import com.restaurant.payment_service.exception.ConflictException;
import com.restaurant.payment_service.exception.ResourceNotFoundException;
import com.restaurant.payment_service.repository.PaymentRepository;
import com.restaurant.payment_service.security.AccessTokenResolver;
import com.restaurant.payment_service.security.JwtUsers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final AccessTokenResolver accessTokenResolver;
    private final IdempotencySupport idempotencySupport;
    private final PaymentWriter paymentWriter;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            AccessTokenResolver accessTokenResolver,
            IdempotencySupport idempotencySupport,
            PaymentWriter paymentWriter
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.accessTokenResolver = accessTokenResolver;
        this.idempotencySupport = idempotencySupport;
        this.paymentWriter = paymentWriter;
    }

    public CreatePaymentResult create(Jwt jwt, CreatePaymentRequest request, String idempotencyKeyHeader) {
        Long customerUserId = JwtUsers.userId(jwt);
        String idempotencyKey = idempotencySupport.requireKey(idempotencyKeyHeader);
        String requestHash = idempotencySupport.hashRequest(request);

        var existing = paymentRepository.findByCustomerUserIdAndIdempotencyKey(customerUserId, idempotencyKey);
        if (existing.isPresent()) {
            return replayOrConflict(existing.get(), requestHash);
        }

        OrderClientResponse order = orderClient.getMyOrder(accessTokenResolver.currentToken(), request.orderId());

        if ("CANCELLED".equals(order.status())) {
            throw new ConflictException("Cancelled orders cannot be paid");
        }
        if ("PAID".equals(order.paymentStatus())) {
            throw new ConflictException("Order " + order.id() + " is already paid");
        }
        paymentRepository.findFirstByOrderIdOrderByIdDesc(order.id()).ifPresent(existingPayment -> {
            if (existingPayment.getStatus() != Payment.Status.FAILED) {
                throw new ConflictException("Order " + order.id() + " already has a payment");
            }
        });

        Payment.FulfillmentType fulfillmentType = Payment.FulfillmentType.valueOf(order.fulfillmentType());
        if (request.method() == Payment.Method.CASH && fulfillmentType != Payment.FulfillmentType.PICKUP) {
            throw new BadRequestException("Cash payment is only allowed for pickup orders");
        }

        Instant now = Instant.now();
        Payment payment = new Payment();
        payment.setOrderId(order.id());
        payment.setCustomerUserId(customerUserId);
        payment.setBranchId(order.branchId());
        payment.setFulfillmentType(fulfillmentType);
        payment.setAmount(order.total());
        payment.setMethod(request.method());
        payment.setProvider(Payment.Provider.valueOf(request.method().name()));
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setIdempotencyRequestHash(requestHash);

        if (request.method() == Payment.Method.SIMULATED) {
            payment.setStatus(Payment.Status.PAID);
            payment.setPaidAt(now);
        } else {
            payment.setStatus(Payment.Status.PENDING);
        }

        try {
            return paymentWriter.saveNew(payment);
        } catch (DataIntegrityViolationException exception) {
            var raced = paymentRepository.findByCustomerUserIdAndIdempotencyKey(customerUserId, idempotencyKey);
            if (raced.isPresent()) {
                return replayOrConflict(raced.get(), requestHash);
            }
            var latest = paymentRepository.findFirstByOrderIdOrderByIdDesc(order.id());
            if (latest.isPresent() && latest.get().getStatus() != Payment.Status.FAILED) {
                throw new ConflictException("Order " + order.id() + " already has a payment");
            }
            throw exception;
        }
    }

    private CreatePaymentResult replayOrConflict(Payment payment, String requestHash) {
        if (!requestHash.equals(payment.getIdempotencyRequestHash())) {
            throw new ConflictException("Idempotency-Key was already used with a different request");
        }
        if (payment.getStatus() == Payment.Status.PAID) {
            orderClient.markPaidForCustomer(accessTokenResolver.currentToken(), payment.getOrderId());
        }
        return new CreatePaymentResult(PaymentResponse.from(payment), false);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> listMine(Jwt jwt, Pageable pageable) {
        return paymentRepository.findByCustomerUserId(JwtUsers.userId(jwt), withDefaultSort(pageable))
                .map(PaymentResponse::from);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getMine(Jwt jwt, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        if (!payment.getCustomerUserId().equals(JwtUsers.userId(jwt))) {
            throw new ResourceNotFoundException("Payment " + paymentId + " was not found");
        }
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getMineByOrderId(Jwt jwt, Long orderId) {
        Payment payment = paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order " + orderId + " was not found"));
        if (!payment.getCustomerUserId().equals(JwtUsers.userId(jwt))) {
            throw new ResourceNotFoundException("Payment for order " + orderId + " was not found");
        }
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> listForStaff(Long branchId, Pageable pageable) {
        Pageable sortedPageable = withDefaultSort(pageable);
        Page<Payment> payments = branchId == null
                ? paymentRepository.findAll(sortedPageable)
                : paymentRepository.findByBranchId(branchId, sortedPageable);
        return payments.map(PaymentResponse::from);
    }

    private Pageable withDefaultSort(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getForStaff(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getForStaffByOrderId(Long orderId) {
        Payment payment = paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order " + orderId + " was not found"));
        return PaymentResponse.from(payment);
    }

    @Transactional
    public PaymentResponse receiveCash(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        if (payment.getMethod() != Payment.Method.CASH) {
            throw new ConflictException("Only cash payments can be marked as received");
        }
        if (payment.getStatus() == Payment.Status.PAID) {
            throw new ConflictException("Payment " + paymentId + " is already paid");
        }

        Instant now = Instant.now();
        payment.setStatus(Payment.Status.PAID);
        payment.setPaidAt(now);
        payment.setUpdatedAt(now);
        Payment saved = paymentRepository.save(payment);
        notifyOrderPaidAfterCommit(saved.getOrderId(), true);
        return PaymentResponse.from(saved);
    }

    private void notifyOrderPaidAfterCommit(Long orderId, boolean staffCall) {
        String accessToken = accessTokenResolver.currentToken();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (staffCall) {
                    orderClient.markPaidForStaff(accessToken, orderId);
                } else {
                    orderClient.markPaidForCustomer(accessToken, orderId);
                }
            }
        });
    }
}
