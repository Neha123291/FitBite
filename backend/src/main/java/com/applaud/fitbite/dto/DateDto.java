package com.applaud.fitbite.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object representing a single date.
 */
public class DateDto {
    @NotNull(message = "Date cannot be null")
    private String date;

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}