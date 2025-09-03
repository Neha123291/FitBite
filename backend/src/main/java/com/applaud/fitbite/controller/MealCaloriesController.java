package com.applaud.fitbite.controller;

import com.applaud.fitbite.responses.MealCaloriesResponse;
import com.applaud.fitbite.services.MealCaloriesService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meals")
public class MealCaloriesController {

    private final MealCaloriesService mealCaloriesService;

    public MealCaloriesController(MealCaloriesService mealCaloriesService) {
        this.mealCaloriesService = mealCaloriesService;
    }

    @GetMapping("/calories")
    public List<MealCaloriesResponse> getMealCalories() {
        return mealCaloriesService.getMealCalories();
    }
}
