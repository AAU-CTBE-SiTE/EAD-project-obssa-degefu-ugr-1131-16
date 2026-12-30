package com.restaurant.ai_service.service;

import com.restaurant.ai_service.dto.AiChatMessage;
import com.restaurant.ai_service.dto.AiChatRequest;
import com.restaurant.ai_service.dto.AiQueryRequest;
import com.restaurant.ai_service.dto.AiQueryResponse;
import com.restaurant.ai_service.exception.ServiceUnavailableException;
import com.restaurant.ai_service.security.JwtUsers;
import com.restaurant.ai_service.tools.AccessTokenHolder;
import com.restaurant.ai_service.tools.CustomerOrderTools;
import com.restaurant.ai_service.tools.RestaurantTools;
import com.restaurant.ai_service.tools.StaffOrderTools;
import com.restaurant.ai_service.tools.ToolCallRecorder;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final RestaurantTools restaurantTools;
    private final CustomerOrderTools customerOrderTools;
    private final StaffOrderTools staffOrderTools;
    private final ToolCallRecorder toolCallRecorder;
    private final AccessTokenHolder accessTokenHolder;
    private final ObjectMapper objectMapper;
    private final Executor aiStreamExecutor;
    private final String model;

    public AiAssistantService(
            ChatClient chatClient,
            RestaurantTools restaurantTools,
            CustomerOrderTools customerOrderTools,
            StaffOrderTools staffOrderTools,
            ToolCallRecorder toolCallRecorder,
            AccessTokenHolder accessTokenHolder,
            ObjectMapper objectMapper,
            Executor aiStreamExecutor,
            @Value("${spring.ai.ollama.chat.model:llama3.2:3b}") String model
    ) {
        this.chatClient = chatClient;
        this.restaurantTools = restaurantTools;
        this.customerOrderTools = customerOrderTools;
        this.staffOrderTools = staffOrderTools;
        this.toolCallRecorder = toolCallRecorder;
        this.accessTokenHolder = accessTokenHolder;
        this.objectMapper = objectMapper;
        this.aiStreamExecutor = aiStreamExecutor;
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

    public SseEmitter stream(Jwt jwt, AiChatRequest request) {
        SseEmitter emitter = new SseEmitter(Duration.ofMinutes(5).toMillis());
        String role = JwtUsers.role(jwt);
        String bearer = accessTokenHolder.bearerHeader();
        emitter.onTimeout(emitter::complete);
        aiStreamExecutor.execute(() -> {
            try {
                runStream(role, bearer, request, emitter);
            } catch (Exception exception) {
                try {
                    send(emitter, "error", Map.of("text", "The assistant could not reach the language model"));
                } catch (Exception ignored) {
                    // The browser may already have closed the stream.
                }
                emitter.complete();
            }
        });
        return emitter;
    }

    private void runStream(String role, String bearer, AiChatRequest request, SseEmitter emitter) {
        accessTokenHolder.useBearer(bearer);
        toolCallRecorder.start();
        try {
            send(emitter, "status", Map.of("text", "Looking up live restaurant data..."));
            String answer = chatClient.prompt()
                    .system(systemPrompt(role))
                    .messages(historyMessages(request.history()))
                    .user(request.question())
                    .tools(toolsFor(role))
                    .call()
                    .content();
            if (answer == null) {
                answer = "";
            }
            streamAnswer(emitter, answer);

            Map<String, Object> done = new LinkedHashMap<>();
            done.put("question", request.question());
            done.put("answer", answer);
            done.put("model", model);
            done.put("toolCalls", toolCallRecorder.records());
            send(emitter, "done", done);
            emitter.complete();
        } catch (Exception exception) {
            try {
                send(emitter, "error", Map.of("text", "The assistant could not reach the language model"));
            } catch (Exception ignored) {
                // The browser may already have closed the stream.
            }
            emitter.complete();
        } finally {
            toolCallRecorder.stop();
            accessTokenHolder.clearOverride();
        }
    }

    private List<Message> historyMessages(List<AiChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return List.of();
        }
        List<Message> messages = new ArrayList<>();
        int start = Math.max(0, history.size() - 8);
        for (AiChatMessage item : history.subList(start, history.size())) {
            if ("assistant".equals(item.role())) {
                messages.add(new AssistantMessage(item.content()));
            } else {
                messages.add(new UserMessage(item.content()));
            }
        }
        return messages;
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
        String shared = """
                You are the Ferfer Tera Restaurant assistant.
                Use the available tools for any fact about branches, menus, or orders.
                Never invent prices, hours, occupancy, or order statuses.
                If a tool fails, say that the live data is unavailable.
                An empty order list means there are no orders. Do not treat an empty list as a failure.
                When listing branches, include every branch returned by listBranches.
                For vegetarian menu questions, use listVegetarianMenuItems.
                For a named dish or food question, use findMenuItems with a short keyword such as kitfo.
                If findMenuItems returns items, answer from those items, including price, spicy, vegetarian, and availability.
                If findMenuItems returns an empty list, say that no matching dish was found.
                If the user does not name a branch, use branch 1 for Bole unless they ask about another kitchen.
                Do not dump the entire menu unless the user asks for the full menu.
                Do not say that live data is unavailable when a tool returned menu or order data.
                Prices and totals are in Ethiopian Birr (ETB).
                Answer briefly in plain language.
                The current user role is %s.
                """.formatted(role);
        if ("CUSTOMER".equals(role)) {
            return shared + """
                    You help this customer with foods, menus, branch hours, and their own orders only.
                    Never reveal another customer's orders, staff order boards, kitchen queues, or admin information.
                    If asked for that, refuse and say you can only discuss the menu, branches, and their own orders.
                    """;
        }
        if ("ADMIN".equals(role)) {
            return shared + """
                    You help administrators with restaurant branches, hours, occupancy, whether a branch is active, menus, and order summaries.
                    Staff order tools show restaurant-wide kitchen data. Do not invent customer personal details beyond what those tools return.
                    """;
        }
        return shared + """
                You help kitchen staff with branches, menus, and staff-visible order lists or summaries.
                Do not invent customer personal details beyond what the staff tools return.
                """;
    }

    private void streamAnswer(SseEmitter emitter, String answer) {
        if (answer.isBlank()) {
            return;
        }
        String[] parts = answer.split("(?<=\\s)");
        for (String part : parts) {
            if (!part.isEmpty()) {
                send(emitter, "token", Map.of("text", part));
            }
        }
    }

    private void send(SseEmitter emitter, String event, Object payload) {
        try {
            emitter.send(SseEmitter.event().name(event).data(objectMapper.writeValueAsString(payload)));
        } catch (IOException exception) {
            throw new ServiceUnavailableException("The assistant stream was closed");
        }
    }
}
