package com.restaurant.ai_service.controller;

import com.restaurant.ai_service.dto.AiChatRequest;
import com.restaurant.ai_service.dto.AiQueryRequest;
import com.restaurant.ai_service.dto.AiQueryResponse;
import com.restaurant.ai_service.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AiChatRequest request
    ) {
        return aiAssistantService.stream(jwt, request);
    }
}
