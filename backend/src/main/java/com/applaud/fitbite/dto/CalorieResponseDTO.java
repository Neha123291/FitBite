package com.applaud.fitbite.dto;

public class CalorieResponseDTO {
    private Long userId;
    private double totalCalories;

    public CalorieResponseDTO(Long userId, double totalCalories) {
        this.userId = userId;
        this.totalCalories = totalCalories;
    }

    public CalorieResponseDTO() {

    }


    /**Getters and Setters
     *
     * @return
     */
    public Long getUserId() {
        return userId;
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(double totalCalories) {
        this.totalCalories = totalCalories;
    }
}