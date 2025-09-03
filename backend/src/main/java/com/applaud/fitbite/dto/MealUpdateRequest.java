package com.applaud.fitbite.dto;

import java.time.LocalDate;
import java.util.List;

public class MealUpdateRequest {
    private Long userId;
    private LocalDate date;
    private String mealType;
    private Double totalCalorie;
    private List<String> itemNames; // Array of item names

    public MealUpdateRequest() {
    }

    public MealUpdateRequest(Long userId, LocalDate date, String mealType, Double totalCalorie, List<String> itemNames) {
        this.userId = userId;
        this.date = date;
        this.mealType = mealType;
        this.totalCalorie = totalCalorie;
        this.itemNames = itemNames;
    }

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

    public Double getTotalCalorie() {
        return totalCalorie;
    }

    public void setTotalCalorie(Double totalCalorie) {
        this.totalCalorie = totalCalorie;
    }

    public List<String> getItemNames() {
        return itemNames;
    }

    public void setItemNames(List<String> itemNames) {
        this.itemNames = itemNames;
    }

    public void setUpdatedItems(String grilledChicken) {

    }
}
