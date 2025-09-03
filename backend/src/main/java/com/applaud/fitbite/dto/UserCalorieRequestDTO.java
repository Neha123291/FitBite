package com.applaud.fitbite.dto;

import java.time.LocalDate;

public class UserCalorieRequestDTO {
    private Long userId;
    private LocalDate startDate;
    private LocalDate endDate;

    // Corrected constructor
    public UserCalorieRequestDTO(Long userId, LocalDate startDate, LocalDate endDate) {
        this.userId = userId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Default constructor
    public UserCalorieRequestDTO() {
    }

    // Getters
    public Long getUserId() {
        return userId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    // Setters
    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
