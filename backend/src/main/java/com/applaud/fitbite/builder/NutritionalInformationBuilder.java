package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.NutritionalInformation;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NutritionalInformationBuilder {

    public static NutritionalInformation build(Map<String, String> jsonNode, String menuItemId) {
        NutritionalInformation nutritionalInformation = new NutritionalInformation();

        nutritionalInformation.setItemId(menuItemId);
        nutritionalInformation.setCalcium((jsonNode.getOrDefault("Calcium", "0.0")));
        nutritionalInformation.setIron((jsonNode.getOrDefault("Iron", "0.0")));
        nutritionalInformation.setCalories((jsonNode.getOrDefault("Calories", "0")));
        nutritionalInformation.setCholesterol((jsonNode.getOrDefault("Cholesterol", "0")));
        nutritionalInformation.setCholesterol((jsonNode.getOrDefault("Calcium", "0")));
        nutritionalInformation.setDietaryFiber((jsonNode.getOrDefault("DietaryFiber", "0")));
        nutritionalInformation.setSugars((jsonNode.getOrDefault("Sugars", "0")));
        nutritionalInformation.setSodium((jsonNode.getOrDefault("Sodium", "0")));
        nutritionalInformation.setSaturatedFat((jsonNode.getOrDefault("SaturatedFat", "0.0")));
        nutritionalInformation.setTotalCarbohydrates((jsonNode.getOrDefault("TotalCarbohydrates", "0")));
        nutritionalInformation.setTotalFat((jsonNode.getOrDefault("TotalFat", "0")));
        nutritionalInformation.setTransFat((jsonNode.getOrDefault("TransFat", "0")));
        nutritionalInformation.setVitaminA((jsonNode.getOrDefault("VitaminA", "0.0")));
        nutritionalInformation.setVitaminC((jsonNode.getOrDefault("VitaminC", "0.0")));
        return nutritionalInformation;
    }

    public static List<NutritionalInformation> buildArray(JsonNode jsonNodeArray, String menuItemId) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given json array is not an array");
        }
        Map<String, String> flatMap = new HashMap<>();
        processJson(jsonNodeArray, "", flatMap);
        List<NutritionalInformation> menuItemList = new ArrayList<>();
        for (JsonNode item : jsonNodeArray) {
            menuItemList.add(NutritionalInformationBuilder.build(flatMap, menuItemId));
        }
        return menuItemList;
    }

    private static void processJson(JsonNode node, String parentKey, Map<String, String> flatMap) {
        if (node.isArray()) {
            for (JsonNode item : node) {
                String name = item.get("Name").asText();
                String value = item.get("Value").asText();
//                String unit = item.has("Unit") && !item.get("Unit").isNull() ? item.get("Unit").asText() : "";

                //                String fullKey = parentKey.isEmpty() ? name : parentKey + " > " + name;
//                + (unit.isEmpty() ? "" : " " + unit)
                flatMap.put(name, value);
                if (isValidSubList(item)) {
                    processJson(item.get("SubList"), name, flatMap);
                }
            }
        }
    }
    private static boolean isValidSubList(JsonNode item) {
        return item.has("SubList")
                && item.get("SubList") != null
                && item.get("SubList").isArray();
    }


}
