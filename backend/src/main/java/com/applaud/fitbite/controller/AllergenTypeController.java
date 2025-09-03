package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.AllergenType;
import com.applaud.fitbite.services.AllergenTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing allergen types.
 *
 * @apiNote Provides endpoints to create, retrieve, update, and delete allergen types.
 */
@RestController
@RequestMapping("/api/allergens")
public class AllergenTypeController {

    @Autowired
    private AllergenTypeService allergenTypeService;

    /**
     * Retrieves a list of all allergens.
     *
     * @return A list of {@code AllergenTypes} objects.
     */
    @GetMapping
    public List<AllergenType> getAllAllergens() {
        return allergenTypeService.getAllAllergens();
    }

    /**
     * Retrieves an allergen by its ID.
     *
     * @param id The ID of the allergen to retrieve.
     * @return A {@code ResponseEntity} containing the allergen if found, or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AllergenType> getAllergenById(@PathVariable Integer id) {
        return allergenTypeService.getAllergenById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new allergen type.
     *
     * @param allergen The {@code AllergenTypes} object to create.
     * @return The created {@code AllergenTypes} object.
     */
    @PostMapping
    public AllergenType createAllergen(@RequestBody AllergenType allergen) {
        return allergenTypeService.saveAllergen(allergen);
    }

    /**
     * Deletes an allergen by its ID.
     *
     * @param id The ID of the allergen to delete.
     * @return A {@code ResponseEntity} indicating no content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAllergen(@PathVariable Integer id) {
        allergenTypeService.deleteAllergen(id);
        return ResponseEntity.noContent().build();
    }
}
