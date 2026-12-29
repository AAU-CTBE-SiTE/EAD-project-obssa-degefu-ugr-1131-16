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
import com.restaurant.payment_service.provider.CheckoutSession;
import com.restaurant.payment_service.provider.PaymentProviderRegistry;
import com.restaurant.payment_service.provider.WebhookNotification;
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
    private final PaymentProviderRegistry paymentProviderRegistry;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            AccessTokenResolver accessTokenResolver,
            IdempotencySupport idempotencySupport,
            PaymentWriter paymentWriter,
            PaymentProviderRegistry paymentProviderRegistry
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.accessTokenResolver = accessTokenResolver;
        this.idempotencySupport = idempotencySupport;
        this.paymentWriter = paymentWriter;
        this.paymentProviderRegistry = paymentProviderRegistry;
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

        payment.setStatus(Payment.Status.PENDING);
        if (request.method() == Payment.Method.SIMULATED) {
            CheckoutSession checkout = paymentProviderRegistry.require(Payment.Provider.SIMULATED).initialize(payment);
            payment.setProviderReference(checkout.providerReference());
            payment.setCheckoutUrl(checkout.checkoutUrl());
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

    public PaymentResponse verifyMine(Jwt jwt, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        if (!payment.getCustomerUserId().equals(JwtUsers.userId(jwt))) {
            throw new ResourceNotFoundException("Payment " + paymentId + " was not found");
        }
        if (payment.getMethod() == Payment.Method.CASH) {
            throw new BadRequestException("Cash payments are received by staff");
        }
        if (payment.getStatus() == Payment.Status.FAILED) {
            throw new ConflictException("Payment " + paymentId + " has failed");
        }
        if (payment.getStatus() == Payment.Status.PAID) {
            orderClient.markPaidForCustomer(accessTokenResolver.currentToken(), payment.getOrderId());
            return PaymentResponse.from(payment);
        }

        Payment.Status providerStatus = paymentProviderRegistry.require(payment.getProvider()).verify(payment);
        if (providerStatus == Payment.Status.PAID) {
            Instant now = Instant.now();
            payment.setStatus(Payment.Status.PAID);
            payment.setPaidAt(now);
            payment.setUpdatedAt(now);
            return PaymentResponse.from(paymentWriter.markPaid(payment));
        }
        if (providerStatus == Payment.Status.FAILED) {
            Instant now = Instant.now();
            payment.setStatus(Payment.Status.FAILED);
            payment.setFailedAt(now);
            payment.setUpdatedAt(now);
            return PaymentResponse.from(paymentRepository.save(payment));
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

    public PaymentResponse handleWebhook(String providerName, String signature, byte[] rawBody) {
        WebhookNotification notification = paymentProviderRegistry.require(providerName).parseWebhook(rawBody, signature);
        Payment payment = paymentRepository.findByProviderReference(notification.providerReference())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment for reference " + notification.providerReference() + " was not found"
                ));

        if (payment.getStatus() == Payment.Status.PAID) {
            if (notification.status() != Payment.Status.PAID) {
                throw new ConflictException("Payment " + payment.getId() + " is already paid");
            }
            orderClient.markPaidInternal(payment.getOrderId());
            return PaymentResponse.from(payment);
        }
        if (payment.getStatus() == Payment.Status.FAILED) {
            if (notification.status() != Payment.Status.FAILED) {
                throw new ConflictException("Payment " + payment.getId() + " has failed");
            }
            return PaymentResponse.from(payment);
        }

        Instant now = Instant.now();
        payment.setUpdatedAt(now);
        if (notification.status() == Payment.Status.PAID) {
            payment.setStatus(Payment.Status.PAID);
            payment.setPaidAt(now);
            return PaymentResponse.from(paymentWriter.markPaidFromWebhook(payment));
        }

        payment.setStatus(Payment.Status.FAILED);
        payment.setFailedAt(now);
        return PaymentResponse.from(paymentWriter.markFailed(payment));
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
        if (payment.getStatus() == Payment.Status.FAILED) {
            throw new ConflictException("Payment " + paymentId + " has failed");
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
