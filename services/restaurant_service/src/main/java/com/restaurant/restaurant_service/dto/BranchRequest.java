package com.restaurant.restaurant_service.dto;

import com.restaurant.restaurant_service.entity.Branch.OccupancyLevel;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record BranchRequest(
        @NotBlank @Size(max = 120) String branchName,
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(max = 255) String address,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @NotNull LocalTime openTime,
        @NotNull LocalTime closeTime,
        Boolean active,
        Boolean deliveryEnabled,
        Boolean dineInEnabled,
        OccupancyLevel occupancyLevel,
        @Positive Double maxDeliveryRadiusKm
) {
}
