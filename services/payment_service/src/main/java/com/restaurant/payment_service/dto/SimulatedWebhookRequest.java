package com.restaurant.payment_service.dto;

import jakarta.validation.constraints.NotBlank;

public record SimulatedWebhookRequest(
        @NotBlank String providerReference,
        @NotBlank String status
) {
}
