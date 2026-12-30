package com.restaurant.ai_service.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
public class RestaurantTools {

    private final RestClient restaurantRestClient;
    private final DownstreamApiClient downstreamApiClient;
    private final ObjectMapper objectMapper;

    public RestaurantTools(
            RestClient restaurantRestClient,
            DownstreamApiClient downstreamApiClient,
            ObjectMapper objectMapper
    ) {
        this.restaurantRestClient = restaurantRestClient;
        this.downstreamApiClient = downstreamApiClient;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "List every Ferfer Tera restaurant branch, including city, hours, occupancy, and whether the branch is active")
    public String listBranches() {
        String body = downstreamApiClient.get(
                restaurantRestClient,
                "/api/v1/branches?size=20",
                "listBranches",
                "none"
        );
        return CompactJson.branches(objectMapper, body);
    }

    @Tool(description = "Get one Ferfer Tera branch by its numeric branch id")
    public String getBranch(@ToolParam(description = "Branch id, for example 1 for Bole") Long branchId) {
        String body = downstreamApiClient.get(
                restaurantRestClient,
                "/api/v1/branches/" + branchId,
                "getBranch",
                "branchId=" + branchId
        );
        return CompactJson.branch(objectMapper, body);
    }

    @Tool(description = "Get the menu for one Ferfer Tera branch, including unavailable items marked available=false")
    public String getBranchMenu(@ToolParam(description = "Branch id whose menu should be loaded") Long branchId) {
        String body = downstreamApiClient.get(
                restaurantRestClient,
                "/api/v1/branches/" + branchId + "/menu",
                "getBranchMenu",
                "branchId=" + branchId
        );
        return CompactJson.menu(objectMapper, body);
    }

    @Tool(description = "List vegetarian items on one Ferfer Tera branch menu, including whether each item is currently available")
    public String listVegetarianMenuItems(@ToolParam(description = "Branch id whose vegetarian items should be loaded") Long branchId) {
        String body = downstreamApiClient.get(
                restaurantRestClient,
                "/api/v1/branches/" + branchId + "/menu",
                "listVegetarianMenuItems",
                "branchId=" + branchId
        );
        return CompactJson.vegetarianMenu(objectMapper, body);
    }

    @Tool(description = "Find dishes on one branch menu by food name or keyword, such as kitfo, firfir, coffee, or spicy")
    public String findMenuItems(
            @ToolParam(description = "Branch id whose menu should be searched") Long branchId,
            @ToolParam(description = "Food name or keyword to search for") String query
    ) {
        String body = downstreamApiClient.get(
                restaurantRestClient,
                "/api/v1/branches/" + branchId + "/menu",
                "findMenuItems",
                "branchId=" + branchId + ", query=" + query
        );
        return CompactJson.searchMenu(objectMapper, body, query);
    }
}
