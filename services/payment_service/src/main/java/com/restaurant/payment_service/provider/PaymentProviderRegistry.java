package com.restaurant.payment_service.provider;

import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentProviderRegistry {

    private final Map<Payment.Provider, PaymentProvider> providers = new EnumMap<>(Payment.Provider.class);

    public PaymentProviderRegistry(List<PaymentProvider> paymentProviders) {
        for (PaymentProvider paymentProvider : paymentProviders) {
            providers.put(paymentProvider.provider(), paymentProvider);
        }
    }

    public PaymentProvider require(Payment.Provider provider) {
        PaymentProvider paymentProvider = providers.get(provider);
        if (paymentProvider == null) {
            throw new BadRequestException("No payment provider is configured for " + provider);
        }
        return paymentProvider;
    }

    public PaymentProvider require(String providerName) {
        try {
            return require(Payment.Provider.valueOf(providerName.trim().toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadRequestException("Unknown payment provider " + providerName);
        }
    }
}
