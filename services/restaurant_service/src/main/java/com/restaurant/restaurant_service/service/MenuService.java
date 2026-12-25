package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.BranchMenuItemRequest;
import com.restaurant.restaurant_service.dto.BranchMenuItemResponse;
import com.restaurant.restaurant_service.dto.BranchMenuItemUpdateRequest;
import com.restaurant.restaurant_service.entity.Branch;
import com.restaurant.restaurant_service.entity.BranchMenuItem;
import com.restaurant.restaurant_service.entity.FoodItem;
import com.restaurant.restaurant_service.exception.ConflictException;
import com.restaurant.restaurant_service.exception.ResourceNotFoundException;
import com.restaurant.restaurant_service.repository.BranchMenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MenuService {

    private final BranchService branchService;
    private final FoodItemService foodItemService;
    private final BranchMenuItemRepository branchMenuItemRepository;

    public MenuService(
            BranchService branchService,
            FoodItemService foodItemService,
            BranchMenuItemRepository branchMenuItemRepository
    ) {
        this.branchService = branchService;
        this.foodItemService = foodItemService;
        this.branchMenuItemRepository = branchMenuItemRepository;
    }

    public List<BranchMenuItemResponse> findMenuByBranchId(Long branchId) {
        branchService.getBranch(branchId);
        return branchMenuItemRepository.findMenuByBranchId(branchId).stream()
                .map(BranchMenuItemResponse::from)
                .toList();
    }

    @Transactional
    public BranchMenuItemResponse addItem(Long branchId, BranchMenuItemRequest request) {
        Branch branch = branchService.getBranch(branchId);
        FoodItem foodItem = foodItemService.getFoodItem(request.foodItemId());

        if (!foodItem.isActive()) {
            throw new ConflictException("Food item " + foodItem.getId() + " is inactive and cannot be added to a branch menu");
        }
        if (branchMenuItemRepository.existsByBranchBranchIdAndFoodItemId(branchId, foodItem.getId())) {
            throw new ConflictException("Food item " + foodItem.getId() + " is already on the menu for branch " + branchId);
        }

        BranchMenuItem branchMenuItem = new BranchMenuItem();
        branchMenuItem.setBranch(branch);
        branchMenuItem.setFoodItem(foodItem);
        branchMenuItem.setBranchPrice(request.branchPrice());
        branchMenuItem.setAvailable(request.available() == null || request.available());

        BranchMenuItem saved = branchMenuItemRepository.save(branchMenuItem);
        return BranchMenuItemResponse.from(saved);
    }

    @Transactional
    public BranchMenuItemResponse updateItem(Long branchId, Long foodItemId, BranchMenuItemUpdateRequest request) {
        branchService.getBranch(branchId);
        BranchMenuItem branchMenuItem = branchMenuItemRepository.findByBranchIdAndFoodItemId(branchId, foodItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Food item " + foodItemId + " is not on the menu for branch " + branchId
                ));

        branchMenuItem.setBranchPrice(request.branchPrice());
        branchMenuItem.setAvailable(request.available());
        return BranchMenuItemResponse.from(branchMenuItem);
    }
}
