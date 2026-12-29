package com.restaurant.payment_service.provider;

import com.restaurant.payment_service.entity.Payment;

public interface PaymentProvider {

    Payment.Provider provider();

    CheckoutSession initialize(Payment payment);

    Payment.Status verify(Payment payment);

    WebhookNotification parseWebhook(byte[] rawBody, String signatureHeader);
}
