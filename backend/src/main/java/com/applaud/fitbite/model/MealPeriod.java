package com.applaud.fitbite.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing meal periods.
 *
 * @entity Maps to the {@code meal_periods} table in the database.
 */
@Entity
@Table(name = "meal_period")
public class MealPeriod {

    @Id
    private Integer periodId;

    @Column(nullable = false, length = 100)
    private String periodName;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    // Getters and Setters
    public String getMealPeriodName() { return periodName; }
    public void setMealPeriodName(String periodName) { this.periodName = periodName; }

    public LocalDateTime getMealStartTime() { return startTime; }
    public void setMealStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getMealEndTime() { return endTime; }
    public void setMealEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getPeriodId() { return periodId; }
    public void setPeriodId(Integer periodId) { this.periodId = periodId; }




}
