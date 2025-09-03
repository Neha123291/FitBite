package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.model.MealPeriod;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MealPeriodBuilder {
    
    public static MealPeriod build(JsonNode jsonNode, DiningLocation diningLocation) {
        MealPeriod mealPeriod = new MealPeriod();
        mealPeriod.setMealPeriodName(jsonNode.get("Name").asText());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssX");
        String startTimeText = getTextOrDefault(jsonNode, "UtcMealPeriodStartTime", "Not Available");
        String endTimeText = getTextOrDefault(jsonNode, "UtcMealPeriodEndTime", "Not Available");
        LocalDateTime mealStartTime = parseDateTime(startTimeText, formatter);
        LocalDateTime mealEndTime = parseDateTime(endTimeText, formatter);
        mealPeriod.setMealStartTime(mealStartTime);
        mealPeriod.setMealEndTime(mealEndTime);
        mealPeriod.setPeriodId(jsonNode.get("PeriodId").asInt());
        return mealPeriod;
    }

    private static String getTextOrDefault(JsonNode jsonNode, String field, String defaultValue) {
        return jsonNode.has(field) && !jsonNode.get(field).isNull() ? jsonNode.get(field).asText() : defaultValue;
    }

    private static LocalDateTime parseDateTime(String text, DateTimeFormatter formatter) {
        return !"Not Available".equals(text) ? LocalDateTime.parse(text, formatter) : null;
    }

    public static List<MealPeriod> buildArray(JsonNode jsonNodeArray, DiningLocation diningLocation) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given json array is not an array");
        }
        List<MealPeriod> mealPeriodList = new ArrayList<>();
        for (JsonNode item : jsonNodeArray) {
            mealPeriodList.add(MealPeriodBuilder.build(item, diningLocation));
        }
        return mealPeriodList;
    }
    
    
}
