package com.restaurant.ai_service.controller;

import com.restaurant.ai_service.dto.AiQueryRequest;
import com.restaurant.ai_service.dto.AiQueryResponse;
import com.restaurant.ai_service.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/query")
    public AiQueryResponse query(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AiQueryRequest request
    ) {
        return aiAssistantService.answer(jwt, request);
    }
}
