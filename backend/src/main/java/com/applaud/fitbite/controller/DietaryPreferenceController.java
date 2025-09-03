package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.DietaryPreference;
import com.applaud.fitbite.services.DietaryPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing dietary preferences.
 *
 * @apiNote Provides endpoints to create, retrieve, update, and delete dietary preferences.
 */
@RestController
@RequestMapping("/api/dietary-preferences")
public class DietaryPreferenceController {

    @Autowired
    private DietaryPreferenceService dietaryPreferenceService;

    /**
     * Retrieves a list of all dietary preferences.
     *
     * @return A list of {@code DietaryPreferences}.
     */
    @GetMapping
    public List<DietaryPreference> getAllDiets() {
        return dietaryPreferenceService.getAllDiets();
    }

    /**
     * Retrieves a dietary preference by its ID.
     *
     * @param id It is id of the dietary preference to retrieve it.
     * @return A {@code ResponseEntity}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DietaryPreference> getDietById(@PathVariable Integer id) {
        return dietaryPreferenceService.getDietById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new dietary preference.
     *
     * @param diet The {@code DietaryPreferences} object to create.
     * @return The created {@code DietaryPreferences} object.
     */
    @PostMapping
    public DietaryPreference createDiet(@RequestBody DietaryPreference diet) {
        return dietaryPreferenceService.saveDiet(diet);
    }

    /**
     * Deletes a dietary preference by its ID.
     *
     * @param id It is id of the dietary preference to delete.
     * @return A {@code ResponseEntity}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiet(@PathVariable Integer id) {
        dietaryPreferenceService.deleteDiet(id);
        return ResponseEntity.noContent().build();
    }
}
