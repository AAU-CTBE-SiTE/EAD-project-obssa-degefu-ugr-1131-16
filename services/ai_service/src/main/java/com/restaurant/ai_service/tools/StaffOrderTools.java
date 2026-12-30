package com.restaurant.ai_service.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class StaffOrderTools {

    private final RestClient orderRestClient;
    private final DownstreamApiClient downstreamApiClient;
    private final ObjectMapper objectMapper;

    public StaffOrderTools(
            RestClient orderRestClient,
            DownstreamApiClient downstreamApiClient,
            ObjectMapper objectMapper
    ) {
        this.orderRestClient = orderRestClient;
        this.downstreamApiClient = downstreamApiClient;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "List recent staff-visible orders. Optionally filter by branch id or status such as PENDING, CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED, COMPLETED, or CANCELLED")
    public String listStaffOrders(
            @ToolParam(description = "Optional branch id", required = false) Long branchId,
            @ToolParam(description = "Optional order status", required = false) String status
    ) {
        String uri = staffOrdersUri(branchId, status, 10);
        String body = downstreamApiClient.get(
                orderRestClient,
                uri,
                "listStaffOrders",
                "branchId=" + branchId + ", status=" + status
        );
        return CompactJson.orders(objectMapper, body);
    }

    @Tool(description = "Get one staff-visible order by order id")
    public String getStaffOrder(@ToolParam(description = "Order id") Long orderId) {
        String body = downstreamApiClient.get(
                orderRestClient,
                "/api/v1/staff/orders/" + orderId,
                "getStaffOrder",
                "orderId=" + orderId
        );
        return CompactJson.orders(objectMapper, body);
    }

    @Tool(description = "Summarize staff-visible orders by status and payment status. Optionally limit the summary to one branch id")
    public String summarizeStaffOrders(
            @ToolParam(description = "Optional branch id", required = false) Long branchId
    ) {
        long start = System.currentTimeMillis();
        String arguments = "branchId=" + branchId;
        String body = downstreamApiClient.get(
                orderRestClient,
                staffOrdersUri(branchId, null, 50),
                "summarizeStaffOrdersSource",
                arguments
        );
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode content = root.path("content");
            Map<String, Integer> byStatus = new LinkedHashMap<>();
            Map<String, Integer> byPayment = new LinkedHashMap<>();
            int counted = 0;
            if (content.isArray()) {
                for (JsonNode order : content) {
                    counted++;
                    increment(byStatus, order.path("status").asText("UNKNOWN"));
                    increment(byPayment, order.path("paymentStatus").asText("UNKNOWN"));
                }
            }
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("branchId", branchId);
            summary.put("ordersCounted", counted);
            summary.put("totalElements", root.path("totalElements").asInt(counted));
            summary.put("byStatus", byStatus);
            summary.put("byPaymentStatus", byPayment);
            String result = objectMapper.writeValueAsString(summary);
            downstreamApiClient.recordComputed(
                    "summarizeStaffOrders",
                    arguments,
                    "OK",
                    result,
                    System.currentTimeMillis() - start
            );
            return result;
        } catch (Exception exception) {
            downstreamApiClient.recordComputed(
                    "summarizeStaffOrders",
                    arguments,
                    "ERROR",
                    exception.getMessage(),
                    System.currentTimeMillis() - start
            );
            return "{\"status\":\"ERROR\",\"detail\":\"Could not summarize staff orders\"}";
        }
    }

    private String staffOrdersUri(Long branchId, String status, int size) {
        StringBuilder uri = new StringBuilder("/api/v1/staff/orders?size=").append(size);
        if (branchId != null) {
            uri.append("&branchId=").append(branchId);
        }
        if (status != null && !status.isBlank()) {
            uri.append("&status=").append(status.trim());
        }
        return uri.toString();
    }

    private void increment(Map<String, Integer> counts, String key) {
        counts.put(key, counts.getOrDefault(key, 0) + 1);
    }
}
