package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.AllergenType;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

public class AllergenTypeBuilder {
    public static AllergenType build(JsonNode jsonNode, AllergenType allergenType) {
        AllergenType allergenTypeObject = new AllergenType();
        allergenTypeObject.setAllergenId(jsonNode.get("Id").asText());
        allergenTypeObject.setAllergenName(jsonNode.get("Name").asText());
        return allergenTypeObject;

    }

    public static List<AllergenType> buildArray(JsonNode jsonNodeArray, AllergenType allergenType) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given json array is not an array");
        }
        List<AllergenType> allergenTypes = new ArrayList<>();
        for(JsonNode jsonNode : jsonNodeArray) {
            allergenTypes.add(build(jsonNode, allergenType));
        }
        return allergenTypes;

    }
}
