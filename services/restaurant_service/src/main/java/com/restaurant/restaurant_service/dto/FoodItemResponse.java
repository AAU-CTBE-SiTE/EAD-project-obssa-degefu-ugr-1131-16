package com.restaurant.restaurant_service.dto;

import com.restaurant.restaurant_service.entity.FoodItem;

import java.math.BigDecimal;

public record FoodItemResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String sku,
        String name,
        String description,
        String imageUrl,
        BigDecimal basePrice,
        boolean vegetarian,
        boolean spicy,
        int prepTimeMinutes,
        boolean active
) {
    public static FoodItemResponse from(FoodItem foodItem) {
        return new FoodItemResponse(
                foodItem.getId(),
                foodItem.getCategory().getId(),
                foodItem.getCategory().getName(),
                foodItem.getSku(),
                foodItem.getName(),
                foodItem.getDescription(),
                foodItem.getImageUrl(),
                foodItem.getBasePrice(),
                foodItem.isVegetarian(),
                foodItem.isSpicy(),
                foodItem.getPrepTimeMinutes(),
                foodItem.isActive()
        );
    }
}
