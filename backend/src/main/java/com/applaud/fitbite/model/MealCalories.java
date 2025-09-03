package com.applaud.fitbite.model;

import jakarta.persistence.*;

@Entity
@Table(name = "meal_calories")
public class MealCalories {

    @Id
    @Column(name = "meal", nullable = false, unique = true)
    private String meal;

    @Column(name = "calories")
    private Integer calories;

    public MealCalories() {}

    public MealCalories(String meal, Integer calories) {
        this.meal = meal;
        this.calories = calories;
    }

    public String getMeal() {
        return meal;
    }

    public void setMeal(String meal) {
        this.meal = meal;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }
}
