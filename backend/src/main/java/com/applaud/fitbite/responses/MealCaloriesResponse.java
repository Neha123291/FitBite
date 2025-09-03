package com.applaud.fitbite.responses;

public class MealCaloriesResponse {
    private String meal;
    private String calories;

    public MealCaloriesResponse(String meal, String calories) {
        this.meal = meal;
        this.calories = calories;
    }

    public String getMeal() {
        return meal;
    }

    public void setMeal(String meal) {
        this.meal = meal;
    }

    public String getCalories() {
        return calories;
    }

    public void setCalories(String calories) {
        this.calories = calories;
    }

    public String getMealName() {
        return meal;
    }
}
