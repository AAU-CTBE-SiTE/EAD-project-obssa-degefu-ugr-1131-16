package com.restaurant.restaurant_service.dto;

import com.restaurant.restaurant_service.entity.MenuCategory;

public record MenuCategoryResponse(
        Long id,
        String name,
        int displayOrder
) {
    public static MenuCategoryResponse from(MenuCategory category) {
        return new MenuCategoryResponse(
                category.getId(),
                category.getName(),
                category.getDisplayOrder()
        );
    }
}
