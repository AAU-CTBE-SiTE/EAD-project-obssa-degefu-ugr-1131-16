package com.restaurant.ai_service.tools;

import com.restaurant.ai_service.dto.ToolCallRecord;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.ArrayList;
import java.util.List;

@Component
@RequestScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class ToolCallRecorder {

    private final List<ToolCallRecord> records = new ArrayList<>();

    public void record(ToolCallRecord record) {
        records.add(record);
    }

    public List<ToolCallRecord> records() {
        return List.copyOf(records);
    }
}
