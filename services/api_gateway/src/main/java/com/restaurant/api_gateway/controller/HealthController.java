package com.restaurant.api_gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public Mono<Map<String, String>> health() {
        return Mono.just(Map.of(
                "service", "api-gateway",
                "status", "UP"
        ));
    }
}
