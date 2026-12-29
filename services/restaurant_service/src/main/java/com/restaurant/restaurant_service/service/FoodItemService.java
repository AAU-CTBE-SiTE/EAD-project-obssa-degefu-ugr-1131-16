package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.FoodItemRequest;
import com.restaurant.restaurant_service.dto.FoodItemResponse;
import com.restaurant.restaurant_service.entity.FoodItem;
import com.restaurant.restaurant_service.entity.MenuCategory;
import com.restaurant.restaurant_service.exception.ConflictException;
import com.restaurant.restaurant_service.exception.ResourceNotFoundException;
import com.restaurant.restaurant_service.repository.FoodItemRepository;
import com.restaurant.restaurant_service.repository.MenuCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;
    private final MenuCategoryRepository menuCategoryRepository;

    public FoodItemService(FoodItemRepository foodItemRepository, MenuCategoryRepository menuCategoryRepository) {
        this.foodItemRepository = foodItemRepository;
        this.menuCategoryRepository = menuCategoryRepository;
    }

    public Page<FoodItemResponse> findAll(Pageable pageable) {
        Pageable sortedPageable = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));
        return foodItemRepository.findAllWithCategory(sortedPageable).map(FoodItemResponse::from);
    }

    public FoodItemResponse findById(Long foodItemId) {
        return FoodItemResponse.from(getFoodItem(foodItemId));
    }

    public FoodItem getFoodItem(Long foodItemId) {
        return foodItemRepository.findByIdWithCategory(foodItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Food item " + foodItemId + " was not found"));
    }

    @Transactional
    public FoodItemResponse create(FoodItemRequest request) {
        String sku = request.sku().trim();
        if (foodItemRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("Food item SKU " + sku + " is already used");
        }

        FoodItem foodItem = new FoodItem();
        apply(foodItem, request, true);
        return FoodItemResponse.from(foodItemRepository.save(foodItem));
    }

    @Transactional
    public FoodItemResponse update(Long foodItemId, FoodItemRequest request) {
        FoodItem foodItem = getFoodItem(foodItemId);
        String sku = request.sku().trim();
        if (foodItemRepository.existsBySkuIgnoreCaseAndIdNot(sku, foodItemId)) {
            throw new ConflictException("Food item SKU " + sku + " is already used");
        }

        apply(foodItem, request, false);
        return FoodItemResponse.from(foodItem);
    }

    private void apply(FoodItem foodItem, FoodItemRequest request, boolean creating) {
        MenuCategory category = menuCategoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu category " + request.categoryId() + " was not found"));

        foodItem.setCategory(category);
        foodItem.setSku(request.sku().trim());
        foodItem.setName(request.name().trim());
        foodItem.setDescription(request.description());
        foodItem.setImageUrl(request.imageUrl());
        foodItem.setBasePrice(request.basePrice());
        foodItem.setVegetarian(request.vegetarian());
        foodItem.setSpicy(request.spicy());
        foodItem.setPrepTimeMinutes(request.prepTimeMinutes() != null
                ? request.prepTimeMinutes()
                : creating ? 20 : foodItem.getPrepTimeMinutes());
        foodItem.setActive(request.active() != null ? request.active() : creating || foodItem.isActive());
    }
}
