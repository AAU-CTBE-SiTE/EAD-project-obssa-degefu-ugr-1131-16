package com.restaurant.ai_service.service;

import com.restaurant.ai_service.dto.AiQueryRequest;
import com.restaurant.ai_service.dto.AiQueryResponse;
import com.restaurant.ai_service.exception.ServiceUnavailableException;
import com.restaurant.ai_service.security.JwtUsers;
import com.restaurant.ai_service.tools.CustomerOrderTools;
import com.restaurant.ai_service.tools.RestaurantTools;
import com.restaurant.ai_service.tools.StaffOrderTools;
import com.restaurant.ai_service.tools.ToolCallRecorder;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final RestaurantTools restaurantTools;
    private final CustomerOrderTools customerOrderTools;
    private final StaffOrderTools staffOrderTools;
    private final ToolCallRecorder toolCallRecorder;
    private final String model;

    public AiAssistantService(
            ChatClient chatClient,
            RestaurantTools restaurantTools,
            CustomerOrderTools customerOrderTools,
            StaffOrderTools staffOrderTools,
            ToolCallRecorder toolCallRecorder,
            @Value("${spring.ai.ollama.chat.model:llama3.2:3b}") String model
    ) {
        this.chatClient = chatClient;
        this.restaurantTools = restaurantTools;
        this.customerOrderTools = customerOrderTools;
        this.staffOrderTools = staffOrderTools;
        this.toolCallRecorder = toolCallRecorder;
        this.model = model;
    }

    public AiQueryResponse answer(Jwt jwt, AiQueryRequest request) {
        String role = JwtUsers.role(jwt);
        try {
            String answer = chatClient.prompt()
                    .system(systemPrompt(role))
                    .user(request.question())
                    .tools(toolsFor(role))
                    .call()
                    .content();
            return new AiQueryResponse(
                    request.question(),
                    answer == null ? "" : answer,
                    model,
                    toolCallRecorder.records()
            );
        } catch (Exception exception) {
            throw new ServiceUnavailableException("The assistant could not reach the language model");
        }
    }

    private Object[] toolsFor(String role) {
        List<Object> tools = new ArrayList<>();
        tools.add(restaurantTools);
        if ("CUSTOMER".equals(role)) {
            tools.add(customerOrderTools);
        }
        if ("STAFF".equals(role) || "ADMIN".equals(role)) {
            tools.add(staffOrderTools);
        }
        return tools.toArray();
    }

    private String systemPrompt(String role) {
        return """
                You are the Ferfer Tera Restaurant assistant.
                Use the available tools for any fact about branches, menus, or orders.
                Never invent prices, hours, occupancy, or order statuses.
                If a tool fails, say that the live data is unavailable.
                An empty order list means there are no orders. Do not treat an empty list as a failure.
                When listing branches, include every branch returned by listBranches.
                For vegetarian menu questions, use listVegetarianMenuItems.
                Do not dump the entire menu unless the user asks for the full menu.
                Prices and totals are in Ethiopian Birr (ETB).
                Answer briefly in plain language.
                The current user role is %s.
                Customers may only ask about branches, menus, and their own orders.
                Staff and admin may ask about branches, menus, and branch order lists or summaries.
                """.formatted(role);
    }
}
