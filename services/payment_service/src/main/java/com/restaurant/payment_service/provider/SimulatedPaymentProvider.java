package com.restaurant.payment_service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.payment_service.dto.SimulatedWebhookRequest;
import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.exception.BadRequestException;
import com.restaurant.payment_service.exception.UnauthorizedException;
import com.restaurant.payment_service.security.HmacSignatures;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SimulatedPaymentProvider implements PaymentProvider {

    private final String checkoutBaseUrl;
    private final String webhookSecret;
    private final ObjectMapper objectMapper;

    public SimulatedPaymentProvider(
            @Value("${payment.simulated.checkout-base-url}") String checkoutBaseUrl,
            @Value("${payment.webhook-secret}") String webhookSecret,
            ObjectMapper objectMapper
    ) {
        this.checkoutBaseUrl = checkoutBaseUrl.endsWith("/")
                ? checkoutBaseUrl.substring(0, checkoutBaseUrl.length() - 1)
                : checkoutBaseUrl;
        this.webhookSecret = webhookSecret;
        this.objectMapper = objectMapper;
    }

    @Override
    public Payment.Provider provider() {
        return Payment.Provider.SIMULATED;
    }

    @Override
    public CheckoutSession initialize(Payment payment) {
        String reference = "sim-" + UUID.randomUUID().toString().replace("-", "");
        return new CheckoutSession(reference, checkoutBaseUrl + "/" + reference);
    }

    @Override
    public Payment.Status verify(Payment payment) {
        return Payment.Status.PAID;
    }

    @Override
    public WebhookNotification parseWebhook(byte[] rawBody, String signatureHeader) {
        if (!HmacSignatures.matches(webhookSecret, rawBody, signatureHeader)) {
            throw new UnauthorizedException("Webhook signature is invalid");
        }
        try {
            SimulatedWebhookRequest request = objectMapper.readValue(rawBody, SimulatedWebhookRequest.class);
            if (request.providerReference() == null || request.providerReference().isBlank()) {
                throw new BadRequestException("providerReference is required");
            }
            Payment.Status status = Payment.Status.valueOf(request.status());
            if (status != Payment.Status.PAID && status != Payment.Status.FAILED) {
                throw new BadRequestException("Webhook status must be PAID or FAILED");
            }
            return new WebhookNotification(request.providerReference().trim(), status);
        } catch (BadRequestException | UnauthorizedException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BadRequestException("Webhook body is invalid");
        }
    }
}
