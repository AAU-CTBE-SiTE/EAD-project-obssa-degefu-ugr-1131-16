package com.restaurant.restaurant_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(name="branches")
@Getter
@Setter
@NoArgsConstructor
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long branchId;

    @Column(nullable=false, length = 120)
    private String branchName;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "delivery_enabled", nullable = false)
    private boolean deliveryEnabled = true;

    @Column(name = "dine_in_enabled", nullable = false)
    private boolean dineInEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "occupancy_level", nullable = false, length = 20)
    private OccupancyLevel occupancyLevel = OccupancyLevel.LOW;

    @Column(name = "max_delivery_radius_km", nullable = false)
    private double maxDeliveryRadiusKm = 10.0;

    public enum OccupancyLevel { LOW, MEDIUM, HIGH }
}
