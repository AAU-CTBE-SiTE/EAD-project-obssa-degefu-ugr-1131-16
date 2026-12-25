package com.restaurant.restaurant_service.dto;

import com.restaurant.restaurant_service.entity.BranchMenuItem;
import com.restaurant.restaurant_service.entity.FoodItem;

import java.math.BigDecimal;

public record BranchMenuItemResponse(
        Long foodItemId,
        String sku,
        String name,
        String description,
        String imageUrl,
        String categoryName,
        BigDecimal price,
        boolean vegetarian,
        boolean spicy,
        int prepTimeMinutes,
        boolean available
) {
    public static BranchMenuItemResponse from(BranchMenuItem branchMenuItem) {
        FoodItem foodItem = branchMenuItem.getFoodItem();
        return new BranchMenuItemResponse(
                foodItem.getId(),
                foodItem.getSku(),
                foodItem.getName(),
                foodItem.getDescription(),
                foodItem.getImageUrl(),
                foodItem.getCategory().getName(),
                branchMenuItem.getBranchPrice(),
                foodItem.isVegetarian(),
                foodItem.isSpicy(),
                foodItem.getPrepTimeMinutes(),
                branchMenuItem.isAvailable()
        );
    }
}
