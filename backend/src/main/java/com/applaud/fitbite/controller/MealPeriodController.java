package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.MealPeriod;
import com.applaud.fitbite.services.MealPeriodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing meal periods.
 *
 * @apiNote Provides endpoints to create, retrieve, update, and delete meal periods.
 */
@RestController
@RequestMapping("/api/period")
public class MealPeriodController {

    @Autowired
    private MealPeriodsService mealPeriodsService;

    /**
     * Retrieves a list of all meal periods.
     *
     * @return A list of {@code MealPeriods} objects.
     */
    @GetMapping
    public List<MealPeriod> getAllMealPeriods() {
        return mealPeriodsService.getAllMealPeriods();
    }

    /**
     * Retrieves a meal period by its ID.
     *
     * @param id The ID of the meal period to retrieve.
     * @return A {@code ResponseEntity} containing the meal period if found, or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MealPeriod> getMealPeriodById(@PathVariable Integer id) {
        return mealPeriodsService.getMealPeriodById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new meal period.
     *
     * @param period The {@code MealPeriods} object to create.
     * @return The created {@code MealPeriods} object.
     */
    @PostMapping
    public MealPeriod createMealPeriod(@RequestBody MealPeriod period) {
        return mealPeriodsService.saveMealPeriod(period);
    }

    /**
     * Deletes a meal period by its ID.
     *
     * @param id The ID of the meal period to delete.
     * @return A {@code ResponseEntity} indicating no content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealPeriod(@PathVariable Integer id) {
        mealPeriodsService.deleteMealPeriod(id);
        return ResponseEntity.noContent().build();
    }
}
