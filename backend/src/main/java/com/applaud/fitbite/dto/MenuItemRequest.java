package com.applaud.fitbite.dto;

public class MenuItemRequest {
    private Integer locationId;
    private  Integer mealPeriodId;

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(Integer locationId) {
        this.locationId = locationId;
    }

    public Integer getMealPeriodId() {
        return mealPeriodId;
    }

    public void setMealPeriodId(Integer mealPeriodId) {
        this.mealPeriodId = mealPeriodId;
    }
}
