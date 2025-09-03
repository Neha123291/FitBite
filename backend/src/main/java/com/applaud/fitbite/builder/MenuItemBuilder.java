package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.model.NutritionalInformation;
import com.applaud.fitbite.utils.MenuItemUtils;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder class for creating `MenuItem` objects from JSON data.
 */
public class MenuItemBuilder {

    /**
     * Builds a single `MenuItem` object from JSON.
     *
     * @param jsonNode        JSON node containing menu item data.
     * @param diningLocation  The dining location associated with the menu item.
     * @param periodId        The meal period ID for the item.
     * @return The constructed `MenuItem` object.
     */
    public static MenuItem build(JsonNode jsonNode, DiningLocation diningLocation, Integer periodId) {
        MenuItem menuItem = new MenuItem();
        menuItem.setItemId(jsonNode.get("ProductId").asText());
        menuItem.setItemName(jsonNode.get("MarketingName").asText());
        menuItem.setItemDescription(jsonNode.get("Description").asText());
        menuItem.setItemImageUrl(jsonNode.get("ImageUrl").asText());
        menuItem.setItemShortDesc(jsonNode.get("ShortDescription").asText());
        menuItem.setDiningLocation(diningLocation);
        menuItem.setMealPeriodId(periodId);

        //Force assign today's date, even if it was already set
        menuItem.setAssignedDate(LocalDate.now());

        // Extract dietary information
        JsonNode availableFilters = jsonNode.get("AvailableFilters");
        JsonNode dietaryInformation = jsonNode.get("DietaryInformation");

        boolean isGlutenFree = MenuItemUtils.extractBooleanValue(availableFilters, "IsGlutenFree");
        boolean isVegan = isVegan(availableFilters, dietaryInformation);
        boolean isVegetarian = isVegetarian(availableFilters, dietaryInformation);

        menuItem.setGlutenFree(isGlutenFree);
        menuItem.setVegan(isVegan);
        menuItem.setVegetarian(isVegetarian);

        // Extract and set nutritional information
        JsonNode nutritionalTree = jsonNode.get("NutritionalTree");
        String productId = jsonNode.get("ProductId").asText();
        List<NutritionalInformation> nutritionalInformationList;
        nutritionalInformationList = NutritionalInformationBuilder.buildArray(nutritionalTree, productId);

        if (!nutritionalInformationList.isEmpty()) {
            menuItem.setNutritionalInformation(nutritionalInformationList.get(0));
        }

        return menuItem;
    }

    private static boolean isVegan(JsonNode availableFilters, JsonNode dietaryInformation) {
        boolean isVeganFlag = MenuItemUtils.extractBooleanValue(availableFilters, "IsVegan");
        boolean hasVeganTag = MenuItemUtils.checkDietaryTag(dietaryInformation, "Vegan");
        return (isVeganFlag || hasVeganTag);

    }

    private static boolean isVegetarian(JsonNode availableFilters, JsonNode dietaryInformation) {
        boolean isVegetarianFlag = MenuItemUtils.extractBooleanValue(availableFilters, "IsVegetarian");
        boolean hasVegetarianTag = MenuItemUtils.checkDietaryTag(dietaryInformation, "Vegetarian");
        return (isVegetarianFlag || hasVegetarianTag);
    }

    /**
     * Builds a list of `MenuItem` objects from a JSON array.
     *
     * @param jsonNodeArray   JSON array containing menu item data.
     * @param diningLocation  The dining location associated with the menu items.
     * @return A list of constructed `MenuItem` objects.
     */
    public static List<MenuItem> buildArray(JsonNode jsonNodeArray, DiningLocation diningLocation) {
        if (!jsonNodeArray.isArray()) {
            throw new IllegalArgumentException("The given JSON array is not valid.");
        }
        List<MenuItem> menuItemList = new ArrayList<>();
        LocalDate today = LocalDate.now(); // Get today's date once

        for (JsonNode item : jsonNodeArray) {
            MenuItem menuItem = build(item.get("Product"), diningLocation, Integer.parseInt(item.get("PeriodId").asText()));

            // Overwrite assigned date even if it already has a previous date
            menuItem.setAssignedDate(today);

            menuItemList.add(menuItem);
        }
        return menuItemList;
    }
}
