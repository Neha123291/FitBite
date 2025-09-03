package com.applaud.fitbite.dto;

import java.time.LocalDate;

public class MealRequest {

    private Long userId;
    private LocalDate date;
    private String mealType;

    // Default constructor
    public MealRequest() {
    }

    // Parameterized constructor
    public MealRequest(Long userId, LocalDate date, String mealType) {
        this.userId = userId;
        this.date = date;
        this.mealType = mealType;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }
}
