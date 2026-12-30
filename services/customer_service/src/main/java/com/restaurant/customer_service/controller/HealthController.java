package com.restaurant.customer_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Service liveness")
public class HealthController {
    @GetMapping
    @Operation(summary = "Return customer service health")
    public Map<String, String> health() {
        return Map.of(
                "service", "customer-service",
                "status", "UP"
        );
    }
}
