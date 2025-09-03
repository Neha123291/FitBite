package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.NutritionalInformation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class NutritionalInformationBuilderTest {

    private static final int EXPECTED_RESULT_LIST_SIZE = 2;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void build_WithCompleteData_ShouldMapCorrectly() {
        Map<String, String> mockData = new HashMap<>();
        mockData.put("Calcium", "20.5");
        mockData.put("Iron", "1.1");
        mockData.put("Calories", "250");
        mockData.put("Cholesterol", "10");
        mockData.put("DietaryFiber", "5");
        mockData.put("Sugars", "12");
        mockData.put("Sodium", "200");
        mockData.put("SaturatedFat", "1.5");
        mockData.put("TotalCarbohydrates", "30");
        mockData.put("TotalFat", "15");
        mockData.put("TransFat", "0");
        mockData.put("VitaminA", "10");
        mockData.put("VitaminC", "5");

        NutritionalInformation result = NutritionalInformationBuilder.build(mockData, "ITEM123");

        assertEquals("ITEM123", result.getItemId());
        assertEquals("20.5", result.getCalcium());
        assertEquals("1.1", result.getIron());
        assertEquals("250", result.getCalories());
        assertEquals("20.5", result.getCholesterol());
        assertEquals("5", result.getDietaryFiber());
        assertEquals("12", result.getSugars());
        assertEquals("200", result.getSodium());
        assertEquals("1.5", result.getSaturatedFat());
        assertEquals("30", result.getTotalCarbohydrates());
        assertEquals("15", result.getTotalFat());
        assertEquals("0", result.getTransFat());
        assertEquals("10", result.getVitaminA());
        assertEquals("5", result.getVitaminC());
    }

    @Test
    void build_WithMissingData_ShouldFallbackToDefaults() {
        NutritionalInformation result = NutritionalInformationBuilder.build(new HashMap<>(), "ITEM456");

        assertEquals("ITEM456", result.getItemId());
        assertEquals("0.0", result.getCalcium());
        assertEquals("0.0", result.getIron());
        assertEquals("0", result.getCalories());
        assertEquals("0", result.getCholesterol());
        assertEquals("0", result.getDietaryFiber());
        assertEquals("0", result.getSugars());
        assertEquals("0", result.getSodium());
        assertEquals("0.0", result.getSaturatedFat());
        assertEquals("0", result.getTotalCarbohydrates());
        assertEquals("0", result.getTotalFat());
        assertEquals("0", result.getTransFat());
        assertEquals("0.0", result.getVitaminA());
        assertEquals("0.0", result.getVitaminC());
    }

    @Test
    void buildArray_WithValidJsonArray_ShouldReturnList() throws Exception {
        String json = """
        [
            {
                "Name": "Calories",
                "Value": "180",
                "Unit": "kcal"
            },
            {
                "Name": "Sodium",
                "Value": "500",
                "Unit": "mg"
            }
        ]
        """;

        JsonNode jsonNodeArray = objectMapper.readTree(json);
        List<NutritionalInformation> result = NutritionalInformationBuilder.buildArray(jsonNodeArray, "ITEM789");

        assertNotNull(result);
        assertEquals(EXPECTED_RESULT_LIST_SIZE, result.size());

        NutritionalInformation info = result.get(0);
        assertEquals("180", info.getCalories());
        assertEquals("500", info.getSodium());
        assertEquals("ITEM789", info.getItemId());
    }

    @Test
    void buildArray_WithInvalidJson_ShouldThrowException() {
        String json = """
        {
            "Name": "Calories",
            "Value": "180"
        }
        """;

        assertThrows(IllegalArgumentException.class, () -> {
            JsonNode node = objectMapper.readTree(json);
            NutritionalInformationBuilder.buildArray(node, "ITEM321");
        });
    }
}