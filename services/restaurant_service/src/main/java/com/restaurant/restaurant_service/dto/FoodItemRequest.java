package com.restaurant.restaurant_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FoodItemRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 40) String sku,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @Size(max = 300) String imageUrl,
        @NotNull @DecimalMin("0.01") BigDecimal basePrice,
        @NotNull Boolean vegetarian,
        @NotNull Boolean spicy,
        @Positive Integer prepTimeMinutes,
        Boolean active
) {
}
