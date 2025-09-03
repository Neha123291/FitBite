package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DiningLocation;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

public class DiningLocationBuilder {

    public static DiningLocation build(JsonNode jsonNode) {
        DiningLocation diningLocation = new DiningLocation();
        diningLocation.setLocationId(Integer.parseInt(jsonNode.get("Id").textValue()));
        diningLocation.setLocationName(jsonNode.get("DisplayName").asText());
        diningLocation.setLocationUrl(jsonNode.get("LocationUrl").asText());
        diningLocation.setLocationImageUrl(jsonNode.get("LocationImageUrl").asText());
        diningLocation.setStreetAddress(jsonNode.get("Address").asText());
        diningLocation.setFullAddress(jsonNode.get("GlobalAddress").asText());
        String operationHours = getTextOrDefault(jsonNode, "HoursOfOperations", "Not Available");
        diningLocation.setOperationHours(operationHours);
        return diningLocation;
    }

    private static String getTextOrDefault(JsonNode jsonNode, String field, String defaultValue) {
        return jsonNode.has(field) && !jsonNode.get(field).isNull() ? jsonNode.get(field).asText() : defaultValue;
    }

    public static List<DiningLocation> buildArray(JsonNode jsonNodeArray) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given json array is not an array");
        }
        List<DiningLocation> menuItemList = new ArrayList<>();
        for (JsonNode item : jsonNodeArray) {
            menuItemList.add(DiningLocationBuilder.build(item));
        }
        return menuItemList;
    }


}
