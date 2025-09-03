package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DietaryPreference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DietaryPreferrenceBuilderTest {

    private static final int EXPECTED_RESULT_LIST_SIZE = 2;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void build_ValidJsonNode_ShouldReturnDietaryPreference() throws Exception {
        String json = "{ \"Id\": \"D001\", \"Name\": \"Vegetarian\" }";
        JsonNode jsonNode = objectMapper.readTree(json);

        DietaryPreference result = DietaryPreferrenceBuilder.build(jsonNode, new DietaryPreference());

        assertNotNull(result);
        assertEquals("D001", result.getDietId());
        assertEquals("Vegetarian", result.getDietName());
    }

    @Test
    void buildArray_ValidJsonArray_ShouldReturnListOfDietaryPreferences() throws Exception {
        String jsonArray = "[ { \"Id\": \"D001\", \"Name\": \"Vegetarian\" }, { \"Id\": \"D002\", \"Name\": \"Vegan\" } ]";
        JsonNode jsonNodeArray = objectMapper.readTree(jsonArray);

        List<DietaryPreference> resultList = DietaryPreferrenceBuilder.buildArray(jsonNodeArray, new DietaryPreference());

        assertNotNull(resultList);
        assertEquals(EXPECTED_RESULT_LIST_SIZE, resultList.size());
        assertEquals("D001", resultList.get(0).getDietId());
        assertEquals("Vegan", resultList.get(1).getDietName());
    }

    @Test
    void buildArray_InvalidJson_ShouldThrowException() throws Exception {
        // Arrange
        String invalidJson = "{ \"Id\": \"D003\", \"Name\": \"Keto\" }";
        JsonNode invalidNode = objectMapper.readTree(invalidJson);
        DietaryPreference preference = new DietaryPreference();

        // Act
        Executable buildOperation = () ->
                DietaryPreferrenceBuilder.buildArray(invalidNode, preference);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, buildOperation);

        // Assert
        String expectedMessage = "The given json array is not an array";
        assertEquals(expectedMessage, exception.getMessage());
    }
}