package com.restaurant.ai_service.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
public class CustomerOrderTools {

    private final RestClient orderRestClient;
    private final DownstreamApiClient downstreamApiClient;
    private final ObjectMapper objectMapper;

    public CustomerOrderTools(
            RestClient orderRestClient,
            DownstreamApiClient downstreamApiClient,
            ObjectMapper objectMapper
    ) {
        this.orderRestClient = orderRestClient;
        this.downstreamApiClient = downstreamApiClient;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "List the logged-in customer's own recent orders, including status, payment status, and totals")
    public String listMyOrders() {
        String body = downstreamApiClient.get(
                orderRestClient,
                "/api/v1/orders?size=10",
                "listMyOrders",
                "none"
        );
        return CompactJson.orders(objectMapper, body);
    }

    @Tool(description = "Get one of the logged-in customer's own orders by order id")
    public String getMyOrder(@ToolParam(description = "Order id that belongs to the logged-in customer") Long orderId) {
        String body = downstreamApiClient.get(
                orderRestClient,
                "/api/v1/orders/" + orderId,
                "getMyOrder",
                "orderId=" + orderId
        );
        return CompactJson.orders(objectMapper, body);
    }
}
