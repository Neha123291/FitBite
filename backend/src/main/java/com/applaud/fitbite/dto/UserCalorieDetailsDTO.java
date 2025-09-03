package com.applaud.fitbite.dto;

import com.applaud.fitbite.model.UserCalorieDetails;
import java.time.LocalDate;

public class UserCalorieDetailsDTO {
    private Long id;
    private LocalDate date;
    private Double totalCalorie;
    private Long userId;
    private String mealType;


    public UserCalorieDetailsDTO() {}

    public UserCalorieDetailsDTO(UserCalorieDetails details) {
        this.id = details.getId();
        this.date = details.getDate();
        this.totalCalorie = details.getTotalCalorie();
        this.userId = details.getUserProfile().getUserId();
        this.mealType = details.getMealType();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Double getTotalCalorie() { return totalCalorie; }
    public void setTotalCalorie(Double totalCalorie) { this.totalCalorie = totalCalorie; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

}