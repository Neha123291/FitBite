package com.applaud.fitbite.utils;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Utility class for processing `MenuItem` dietary data.
 */
public class MenuItemUtils {

    /**
     * Safely extracts a boolean value from JSON.
     *
     * @param availableFilters JSON node containing available filters.
     * @param key              The key to extract.
     * @return The boolean value if present; otherwise, false.
     */
    public static boolean extractBooleanValue(JsonNode availableFilters, String key) {
        return availableFilters != null &&
                availableFilters.has(key) &&
                availableFilters.get(key).asBoolean(false);
    }

    /**
     * Checks if a dietary label exists in the `DietaryInformation` JSON array.
     *
     * @param dietaryInformation JSON node containing dietary information.
     * @param tagName            The dietary label to check for.
     * @return True if the label is present, false otherwise.
     */
    public static boolean checkDietaryTag(JsonNode dietaryInformation, String tagName) {
        if (dietaryInformation != null && dietaryInformation.isArray()) {
            for (JsonNode tag : dietaryInformation) {
                if (tag.has("CleanName") && tag.get("CleanName").asText().equalsIgnoreCase(tagName)) {
                    return true;
                }
            }
        }
        return false;
    }
}
