package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.MealRequest;
import com.applaud.fitbite.dto.MealUpdateRequest;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.services.MealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    @Autowired
    private MealService mealService;

    @PostMapping("/items")
    public GenericResponse getItemNames(@RequestBody MealRequest mealRequest) {
        return mealService.getItemNames(
                mealRequest.getUserId(),
                mealRequest.getDate(),
                mealRequest.getMealType()
        );
    }

    @PutMapping("/update")
    public GenericResponse updateMeal(@RequestBody MealUpdateRequest mealUpdateRequest) {
        if (mealUpdateRequest == null) {
            throw new NullPointerException("Meal update request cannot be null");
        }
        return mealService.updateMeal(mealUpdateRequest);
    }
}
