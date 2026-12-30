package com.restaurant.ai_service.tools;

import com.restaurant.ai_service.dto.ToolCallRecord;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class DownstreamApiClient {

    private final AccessTokenHolder accessTokenHolder;
    private final ToolCallRecorder toolCallRecorder;

    public DownstreamApiClient(AccessTokenHolder accessTokenHolder, ToolCallRecorder toolCallRecorder) {
        this.accessTokenHolder = accessTokenHolder;
        this.toolCallRecorder = toolCallRecorder;
    }

    public String get(RestClient client, String uri, String toolName, String arguments) {
        long start = System.currentTimeMillis();
        try {
            RestClient.RequestHeadersSpec<?> spec = client.get().uri(uri);
            String bearer = accessTokenHolder.bearerHeader();
            if (bearer != null) {
                spec = spec.header(HttpHeaders.AUTHORIZATION, bearer);
            }
            String body = spec.retrieve().body(String.class);
            String result = body == null ? "{}" : body;
            toolCallRecorder.record(new ToolCallRecord(
                    toolName,
                    arguments,
                    "OK",
                    summarize(result),
                    System.currentTimeMillis() - start
            ));
            return result;
        } catch (RestClientResponseException exception) {
            String detail = exception.getStatusCode().value() + " " + exception.getResponseBodyAsString();
            toolCallRecorder.record(new ToolCallRecord(
                    toolName,
                    arguments,
                    "ERROR",
                    summarize(detail),
                    System.currentTimeMillis() - start
            ));
            return "{\"status\":\"ERROR\",\"detail\":\"" + escape(detail) + "\"}";
        } catch (Exception exception) {
            toolCallRecorder.record(new ToolCallRecord(
                    toolName,
                    arguments,
                    "UNAVAILABLE",
                    summarize(exception.getMessage()),
                    System.currentTimeMillis() - start
            ));
            return "{\"status\":\"UNAVAILABLE\",\"detail\":\"" + escape(exception.getMessage()) + "\"}";
        }
    }

    public void recordComputed(String toolName, String arguments, String status, String summary, long durationMs) {
        toolCallRecorder.record(new ToolCallRecord(toolName, arguments, status, summarize(summary), durationMs));
    }

    private String summarize(String value) {
        if (value == null) {
            return "";
        }
        String compact = value.replaceAll("\\s+", " ").trim();
        if (compact.length() <= 180) {
            return compact;
        }
        return compact.substring(0, 177) + "...";
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "'");
    }
}
