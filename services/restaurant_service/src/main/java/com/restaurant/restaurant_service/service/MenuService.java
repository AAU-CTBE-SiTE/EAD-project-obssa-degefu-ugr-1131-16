package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.BranchMenuItemResponse;
import com.restaurant.restaurant_service.repository.BranchMenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MenuService {

    private final BranchService branchService;
    private final BranchMenuItemRepository branchMenuItemRepository;

    public MenuService(BranchService branchService, BranchMenuItemRepository branchMenuItemRepository) {
        this.branchService = branchService;
        this.branchMenuItemRepository = branchMenuItemRepository;
    }

    public List<BranchMenuItemResponse> findMenuByBranchId(Long branchId) {
        branchService.getBranch(branchId);
        return branchMenuItemRepository.findMenuByBranchId(branchId).stream()
                .map(BranchMenuItemResponse::from)
                .toList();
    }
}
