package com.applaud.fitbite.builder;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.model.MenuItem;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;

class MenuItemBuilderTest {
    private static final int PRODUCT_ID = 2106;
    private static final int EXPECTED_MENUITEMS_SIZE = 2;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private DiningLocation diningLocation;

    @BeforeEach
    void setUp() {
        diningLocation = new DiningLocation();
        diningLocation.setLocationId(1);
        diningLocation.setLocationName("Main Dining Hall");
    }

    @Test
    void build_ShouldReturnMenuItemWithMinimalData() throws IOException {
        String json = """
    {
      "ProductId": "A1252_5140",
      "MarketingName": "Oktoberfest Pizza",
      "Description": "",
      "ImageUrl": "/-/media/Food_Images/CulinaryMaster/A1252",
      "ShortDescription": "",
      "AvailableFilters": {
        "IsGlutenFree": false,
        "IsVegan": false,
        "IsVegetarian": false
      },
      "DietaryInformation": [],
      "NutritionalTree": []
    }
    """;

        JsonNode jsonNode = objectMapper.readTree(json);
        MenuItem menuItem = MenuItemBuilder.build(jsonNode, diningLocation, PRODUCT_ID);

        assertNotNull(menuItem);
        assertEquals("A1252_5140", menuItem.getItemId());
        assertEquals("Oktoberfest Pizza", menuItem.getItemName());
        assertEquals("", menuItem.getItemDescription());
        assertEquals("", menuItem.getItemShortDesc());
        assertEquals("/-/media/Food_Images/CulinaryMaster/A1252", menuItem.getItemImageUrl());
        assertEquals(PRODUCT_ID, menuItem.getMealPeriodId());
        assertEquals(diningLocation, menuItem.getDiningLocation());
        assertEquals(LocalDate.now(), menuItem.getAssignedDate()); // This is set to today by builder

        assertFalse(menuItem.isGlutenFree());
        assertFalse(menuItem.isVegan());
        assertFalse(menuItem.isVegetarian());

        // Nutrition is optional
        assertNull(menuItem.getNutritionalInformation());
    }

    @Test
    void buildArray_ShouldReturnListOfMenuItems() throws IOException {
        String jsonArray = """
        [
            {
                "Product": {
                    "ProductId": "ITEM1",
                    "MarketingName": "Salad",
                    "Description": "Fresh green salad",
                    "ImageUrl": "http://example.com/salad.jpg",
                    "ShortDescription": "Green salad",
                    "AvailableFilters": {},
                    "DietaryInformation": [],
                    "NutritionalTree": []
                },
                "PeriodId": "201"
            },
            {
                "Product": {
                    "ProductId": "ITEM2",
                    "MarketingName": "Pizza",
                    "Description": "Cheese pizza",
                    "ImageUrl": "http://example.com/pizza.jpg",
                    "ShortDescription": "Cheesy pizza",
                    "AvailableFilters": {},
                    "DietaryInformation": [],
                    "NutritionalTree": []
                },
                "PeriodId": "202"
            }
        ]
        """;

        JsonNode jsonNodeArray = objectMapper.readTree(jsonArray);
        List<MenuItem> menuItems = MenuItemBuilder.buildArray(jsonNodeArray, diningLocation);

        assertEquals(EXPECTED_MENUITEMS_SIZE, menuItems.size());
        assertEquals("ITEM1", menuItems.get(0).getItemId());
        assertEquals("ITEM2", menuItems.get(1).getItemId());
        assertEquals(LocalDate.now(), menuItems.get(0).getAssignedDate());
        assertEquals(LocalDate.now(), menuItems.get(1).getAssignedDate());
    }

    @Test
    void buildArray_ShouldThrowException_WhenJsonIsNotArray() {
        JsonNode nonArrayNode = objectMapper.createObjectNode().put("key", "value");

        // Extracting the lambda expression into a variable
        Executable action = () -> MenuItemBuilder.buildArray(nonArrayNode, diningLocation);

        // Asserting that the exception is thrown
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);

        assertEquals("The given JSON array is not valid.", exception.getMessage());
    }
}