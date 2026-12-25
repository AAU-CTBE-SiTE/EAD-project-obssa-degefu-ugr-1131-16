package com.restaurant.restaurant_service.dto;

import com.restaurant.restaurant_service.entity.Branch;
import com.restaurant.restaurant_service.entity.Branch.OccupancyLevel;

import java.time.LocalTime;

public record BranchResponse(
        Long branchId,
        String branchName,
        String code,
        String city,
        String address,
        double latitude,
        double longitude,
        LocalTime openTime,
        LocalTime closeTime,
        boolean active,
        boolean deliveryEnabled,
        boolean dineInEnabled,
        OccupancyLevel occupancyLevel,
        double maxDeliveryRadiusKm
) {
    public static BranchResponse from(Branch branch) {
        return new BranchResponse(
                branch.getBranchId(),
                branch.getBranchName(),
                branch.getCode(),
                branch.getCity(),
                branch.getAddress(),
                branch.getLatitude(),
                branch.getLongitude(),
                branch.getOpenTime(),
                branch.getCloseTime(),
                branch.isActive(),
                branch.isDeliveryEnabled(),
                branch.isDineInEnabled(),
                branch.getOccupancyLevel(),
                branch.getMaxDeliveryRadiusKm()
        );
    }
}
