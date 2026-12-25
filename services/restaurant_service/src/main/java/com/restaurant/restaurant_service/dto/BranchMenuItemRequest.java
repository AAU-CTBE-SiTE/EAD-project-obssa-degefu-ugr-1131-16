package com.restaurant.restaurant_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BranchMenuItemRequest(
        @NotNull Long foodItemId,
        @NotNull @DecimalMin("0.01") BigDecimal branchPrice,
        Boolean available
) {
}
