package com.restaurant.ai_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AiChatRequest(
        @NotBlank @Size(max = 1000) String question,
        @Size(max = 12) List<@Valid AiChatMessage> history
) {
}
