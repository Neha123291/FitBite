package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.AllergenType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AllergenTypeBuilderTest {

    private static final int ALLERGEN_TYPES_COUNT = 2;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void build_ValidJsonNode_ShouldReturnAllergenType() throws Exception {
        String json = "{ \"Id\": \"A001\", \"Name\": \"Peanuts\" }";
        JsonNode jsonNode = objectMapper.readTree(json);

        AllergenType allergenType = AllergenTypeBuilder.build(jsonNode, new AllergenType());

        assertNotNull(allergenType);
        assertEquals("A001", allergenType.getAllergenId());
        assertEquals("Peanuts", allergenType.getAllergenName());
    }

    @Test
    void buildArray_ValidJsonArray_ShouldReturnListOfAllergenTypes() throws Exception {
        String jsonArray = "[ { \"Id\": \"A001\", \"Name\": \"Peanuts\" }, { \"Id\": \"A002\", \"Name\": \"Dairy\" } ]";
        JsonNode jsonNodeArray = objectMapper.readTree(jsonArray);

        List<AllergenType> allergenTypes = AllergenTypeBuilder.buildArray(jsonNodeArray, new AllergenType());
        assertNotNull(allergenTypes);
        assertEquals(ALLERGEN_TYPES_COUNT, allergenTypes.size());
        assertEquals("A001", allergenTypes.get(0).getAllergenId());
        assertEquals("Dairy", allergenTypes.get(1).getAllergenName());
    }

    @Test
    void buildArray_InvalidJson_ShouldThrowException() throws Exception {
        String notAnArray = "{ \"Id\": \"A003\", \"Name\": \"Gluten\" }";
        JsonNode jsonNode = objectMapper.readTree(notAnArray);

        AllergenType target = new AllergenType();
        Executable executable = () -> AllergenTypeBuilder.buildArray(jsonNode, target);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, executable);

        assertEquals("The given json array is not an array", exception.getMessage());
    }
}