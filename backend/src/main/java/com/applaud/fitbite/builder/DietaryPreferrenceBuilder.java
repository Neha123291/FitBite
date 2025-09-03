package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DietaryPreference;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

public class DietaryPreferrenceBuilder {
    public static DietaryPreference build(JsonNode jsonNode,DietaryPreference dietaryPreference) {
        DietaryPreference dietaryPref = new DietaryPreference();
        dietaryPref.setDietId(jsonNode.get("Id").asText());
        dietaryPref.setDietName(jsonNode.get("Name").asText());
        return dietaryPref;
    }

    public static List<DietaryPreference> buildArray(JsonNode jsonNodeArray,DietaryPreference dietaryPreference) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given json array is not an array");
        }
        List<DietaryPreference> dietaryPreferences = new ArrayList<>();
        for(JsonNode jsonNode: jsonNodeArray) {
            dietaryPreferences.add(build(jsonNode,dietaryPreference));
        }
        return dietaryPreferences;
    }

}
