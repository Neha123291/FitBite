package com.applaud.fitbite.responses;

import java.util.List;

public class MealItemsResponse {
    private List<String> itemNames; // List of item names instead of item IDs

    public MealItemsResponse(List<String> itemNames) {
        this.itemNames = itemNames;
    }

    public List<String> getItemNames() {
        return itemNames;
    }

    public void setItemNames(List<String> itemNames) {
        this.itemNames = itemNames;
    }
}

