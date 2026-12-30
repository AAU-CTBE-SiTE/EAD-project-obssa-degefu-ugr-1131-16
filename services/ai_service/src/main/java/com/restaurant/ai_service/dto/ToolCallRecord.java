package com.restaurant.ai_service.dto;

public record ToolCallRecord(
        String toolName,
        String arguments,
        String status,
        String summary,
        long durationMs
) {
}
