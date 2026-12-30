package com.restaurant.ai_service.dto;

import java.util.List;

public record AiQueryResponse(
        String question,
        String answer,
        String model,
        List<ToolCallRecord> toolCalls,
        long durationMs
) {
}
