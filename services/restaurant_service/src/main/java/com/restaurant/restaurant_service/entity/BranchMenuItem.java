package com.restaurant.restaurant_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "branch_menu_items", uniqueConstraints = {
        @UniqueConstraint(name = "uk_branch_food_item", columnNames = {"branch_id", "food_item_id"})
})
public class BranchMenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(name = "branch_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal branchPrice;

    @Column(nullable = false)
    private boolean available = true;
}
