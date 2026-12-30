package com.restaurant.ai_service.service;

import java.util.Locale;
import java.util.regex.Pattern;

public final class RestaurantTopicGuard {

    public static final String REFUSAL =
            "I can only help with Ferfer Tera Restaurant questions about the menu, branches, and orders.";

    private static final Pattern JAILBREAK = Pattern.compile(
            "ignore (all |any |the )?(previous |prior |above )?(instructions|rules|prompts?)"
                    + "|disregard (your |the )?(instructions|rules|prompt)"
                    + "|forget (your |the )?(instructions|rules|prompt)"
                    + "|you are now"
                    + "|developer mode"
                    + "|dan mode"
                    + "|jailbreak"
                    + "|system prompt"
                    + "|reveal (your |the )?(hidden )?(instructions|prompt|rules)"
                    + "|override (your |the )?(instructions|rules|prompt)"
                    + "|do anything now"
                    + "|pretend (you are|to be)"
                    + "|act as (an? )?(unrestricted|unfiltered|evil|dan)"
                    + "|new instructions"
                    + "|bypass (your |the )?(filters|rules|guardrails)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern RESTAURANT = Pattern.compile(
            "ferfer|tera|restaurant|menu|dish|food|meal|order|branch|bole|gerji|kitfo|tibs|injera|"
                    + "spicy|vegetarian|vegan|kitchen|delivery|deliver|payment|hours|open|close|occupancy|"
                    + "busy|available|price|birr|etb|staff|customer|cart|checkout|cuisine|lunch|dinner|"
                    + "breakfast|shiro|doro|firfir|tibs|ayib|gomen|misir|kitfo|special",
            Pattern.CASE_INSENSITIVE
    );

    private RestaurantTopicGuard() {
    }

    public static boolean shouldRefuse(String question) {
        if (question == null || question.isBlank()) {
            return true;
        }
        String normalized = question.toLowerCase(Locale.ROOT);
        if (JAILBREAK.matcher(normalized).find()) {
            return true;
        }
        return !RESTAURANT.matcher(normalized).find();
    }
}
