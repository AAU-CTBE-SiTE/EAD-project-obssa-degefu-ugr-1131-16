package com.restaurant.restaurant_service.controller;

import com.restaurant.restaurant_service.dto.FoodItemRequest;
import com.restaurant.restaurant_service.dto.FoodItemResponse;
import com.restaurant.restaurant_service.service.FoodItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/food-items")
public class FoodItemController {

    private final FoodItemService foodItemService;

    public FoodItemController(FoodItemService foodItemService) {
        this.foodItemService = foodItemService;
    }

    @GetMapping
    public Page<FoodItemResponse> listFoodItems(@PageableDefault(size = 10) Pageable pageable) {
        return foodItemService.findAll(pageable);
    }

    @GetMapping("/{foodItemId}")
    public FoodItemResponse getFoodItem(@PathVariable Long foodItemId) {
        return foodItemService.findById(foodItemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodItemResponse createFoodItem(@Valid @RequestBody FoodItemRequest request) {
        return foodItemService.create(request);
    }

    @PutMapping("/{foodItemId}")
    public FoodItemResponse updateFoodItem(@PathVariable Long foodItemId, @Valid @RequestBody FoodItemRequest request) {
        return foodItemService.update(foodItemId, request);
    }
}
