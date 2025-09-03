package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.model.MealPeriod;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MealPeriodBuilderTest {
    private static final int EXPECTED_PERIOD_ID = 2;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DiningLocation dummyLocation = new DiningLocation();

    @Test
    void build_ValidJsonWithTimes_ShouldReturnMealPeriod() throws Exception {
        String json = """
                {
                    "Name": "Breakfast",
                    "UtcMealPeriodStartTime": "2025-03-22 08:00:00Z",
                    "UtcMealPeriodEndTime": "2025-03-22 10:00:00Z",
                    "PeriodId": 1
                }
                """;
        JsonNode jsonNode = objectMapper.readTree(json);
        MealPeriod result = MealPeriodBuilder.build(jsonNode, dummyLocation);

        assertNotNull(result);
        assertEquals("Breakfast", result.getMealPeriodName());
        assertEquals(1, result.getPeriodId());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssX");
        assertEquals(LocalDateTime.parse("2025-03-22 08:00:00Z", formatter), result.getMealStartTime());
        assertEquals(LocalDateTime.parse("2025-03-22 10:00:00Z", formatter), result.getMealEndTime());
    }

    @Test
    void build_JsonWithNullTimes_ShouldReturnMealPeriodWithNullTimes() throws Exception {
        String json = """
                {
                    "Name": "Lunch",
                    "UtcMealPeriodStartTime": null,
                    "UtcMealPeriodEndTime": null,
                    "PeriodId": 2
                }
                """;
        JsonNode jsonNode = objectMapper.readTree(json);
        MealPeriod result = MealPeriodBuilder.build(jsonNode, dummyLocation);

        assertNotNull(result);
        assertEquals("Lunch", result.getMealPeriodName());
        assertEquals(EXPECTED_PERIOD_ID, result.getPeriodId());
        assertNull(result.getMealStartTime());
        assertNull(result.getMealEndTime());
    }

    @Test
    void buildArray_ValidJsonArray_ShouldReturnListOfMealPeriods() throws Exception {
        String json = """
                [
                    {
                        "Name": "Dinner",
                        "UtcMealPeriodStartTime": "2025-03-22 18:00:00Z",
                        "UtcMealPeriodEndTime": "2025-03-22 20:00:00Z",
                        "PeriodId": 3
                    },
                    {
                        "Name": "Snack",
                        "UtcMealPeriodStartTime": null,
                        "UtcMealPeriodEndTime": null,
                        "PeriodId": 4
                    }
                ]
                """;
        JsonNode jsonArray = objectMapper.readTree(json);
        List<MealPeriod> mealPeriods = MealPeriodBuilder.buildArray(jsonArray, dummyLocation);

        assertEquals(EXPECTED_PERIOD_ID, mealPeriods.size());
        assertEquals("Dinner", mealPeriods.get(0).getMealPeriodName());
        assertEquals("Snack", mealPeriods.get(1).getMealPeriodName());
    }

    @Test
    void buildArray_InvalidJson_ShouldThrowException() throws Exception {
        // Arrange
        String invalidJson = """
                {
                    "Name": "Brunch",
                    "UtcMealPeriodStartTime": "2025-03-22 11:00:00Z",
                    "UtcMealPeriodEndTime": "2025-03-22 12:30:00Z",
                    "PeriodId": 5
                }
                """;
        JsonNode invalidNode = objectMapper.readTree(invalidJson);

        // Act
        Executable buildArrayCall = () ->
                MealPeriodBuilder.buildArray(invalidNode, dummyLocation);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, buildArrayCall);

        // Assert
        String expectedMessage = "The given json array is not an array";
        assertEquals(expectedMessage, exception.getMessage());
    }
}