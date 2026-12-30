package com.restaurant.ai_service.tools;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

final class CompactJson {

    private CompactJson() {
    }

    static String branches(ObjectMapper mapper, String body) {
        try {
            JsonNode content = mapper.readTree(body).path("content");
            ArrayNode compact = mapper.createArrayNode();
            if (content.isArray()) {
                for (JsonNode branch : content) {
                    ObjectNode item = mapper.createObjectNode();
                    copy(item, branch, "branchId", "branchName", "city", "openTime", "closeTime", "active", "occupancyLevel");
                    compact.add(item);
                }
            }
            return mapper.writeValueAsString(compact);
        } catch (Exception exception) {
            return body;
        }
    }

    static String branch(ObjectMapper mapper, String body) {
        try {
            JsonNode branch = mapper.readTree(body);
            ObjectNode item = mapper.createObjectNode();
            copy(item, branch, "branchId", "branchName", "city", "address", "openTime", "closeTime", "active", "occupancyLevel", "deliveryEnabled");
            return mapper.writeValueAsString(item);
        } catch (Exception exception) {
            return body;
        }
    }

    static String menu(ObjectMapper mapper, String body) {
        return filterMenu(mapper, body, false);
    }

    static String vegetarianMenu(ObjectMapper mapper, String body) {
        return filterMenu(mapper, body, true);
    }

    private static String filterMenu(ObjectMapper mapper, String body, boolean vegetarianOnly) {
        try {
            JsonNode menu = mapper.readTree(body);
            ArrayNode compact = mapper.createArrayNode();
            if (menu.isArray()) {
                for (JsonNode itemNode : menu) {
                    if (vegetarianOnly && !itemNode.path("vegetarian").asBoolean(false)) {
                        continue;
                    }
                    ObjectNode item = mapper.createObjectNode();
                    copy(item, itemNode, "name", "categoryName", "price", "vegetarian", "available");
                    compact.add(item);
                }
            }
            return mapper.writeValueAsString(compact);
        } catch (Exception exception) {
            return body;
        }
    }

    static String orders(ObjectMapper mapper, String body) {
        try {
            JsonNode root = mapper.readTree(body);
            JsonNode content = root.has("content") ? root.path("content") : root;
            ArrayNode compact = mapper.createArrayNode();
            if (content.isArray()) {
                for (JsonNode order : content) {
                    compact.add(orderSummary(mapper, order));
                }
                return mapper.writeValueAsString(compact);
            }
            if (root.has("id")) {
                return mapper.writeValueAsString(orderSummary(mapper, root));
            }
            return body;
        } catch (Exception exception) {
            return body;
        }
    }

    private static ObjectNode orderSummary(ObjectMapper mapper, JsonNode order) {
        ObjectNode item = mapper.createObjectNode();
        copy(item, order, "id", "branchId", "fulfillmentType", "status", "paymentStatus", "total", "createdAt");
        return item;
    }

    private static void copy(ObjectNode target, JsonNode source, String... fields) {
        for (String field : fields) {
            if (source.has(field)) {
                target.set(field, source.get(field));
            }
        }
    }
}
