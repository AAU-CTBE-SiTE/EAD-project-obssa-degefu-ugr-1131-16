package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.BranchResponse;
import com.restaurant.restaurant_service.entity.Branch;
import com.restaurant.restaurant_service.exception.ResourceNotFoundException;
import com.restaurant.restaurant_service.repository.BranchRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BranchService {

    private static final Sort BRANCH_ORDER = Sort.by("branchId");

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public List<BranchResponse> findBranches(String city, Boolean active) {
        boolean hasCity = StringUtils.hasText(city);
        List<Branch> branches;

        if (hasCity && active != null) {
            branches = branchRepository.findByCityIgnoreCaseAndActive(city.trim(), active, BRANCH_ORDER);
        } else if (hasCity) {
            branches = branchRepository.findByCityIgnoreCase(city.trim(), BRANCH_ORDER);
        } else if (active != null) {
            branches = branchRepository.findByActive(active, BRANCH_ORDER);
        } else {
            branches = branchRepository.findAll(BRANCH_ORDER);
        }

        return branches.stream().map(BranchResponse::from).toList();
    }

    public BranchResponse findById(Long branchId) {
        return BranchResponse.from(getBranch(branchId));
    }

    public Branch getBranch(Long branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch " + branchId + " was not found"));
    }
}
