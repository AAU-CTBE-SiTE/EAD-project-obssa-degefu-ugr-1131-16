package com.restaurant.payment_service.provider;

import com.restaurant.payment_service.entity.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SimulatedPaymentProvider implements PaymentProvider {

    private final String checkoutBaseUrl;

    public SimulatedPaymentProvider(
            @Value("${payment.simulated.checkout-base-url}") String checkoutBaseUrl
    ) {
        this.checkoutBaseUrl = checkoutBaseUrl.endsWith("/")
                ? checkoutBaseUrl.substring(0, checkoutBaseUrl.length() - 1)
                : checkoutBaseUrl;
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
}
