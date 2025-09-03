package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.NutritionalInformationDTO;
import com.applaud.fitbite.model.NutritionalInformation;
import com.applaud.fitbite.services.NutritionalInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller for managing nutritional information.
 */
@RestController
@RequestMapping("/api/nutri")
public class NutritionalInformationController {

    private final NutritionalInfoService nutritionalInfoService;

    @Autowired
    public NutritionalInformationController(NutritionalInfoService nutritionalInfoService) {
        this.nutritionalInfoService = nutritionalInfoService;
    }

    /**
     * Retrieves nutritional information by ID.
     *
     * @param id Nutritional information ID.
     * @return Nutritional information.
     */
    @GetMapping("/{id}")
    public ResponseEntity<NutritionalInformation> getNutritionById(@PathVariable Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        Optional<NutritionalInformation> nutrition = nutritionalInfoService.getNutritionById(id);
        return nutrition.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Retrieves nutritional information by item ID along with ingredients.
     *
     * @param itemId Item ID.
     * @return Nutritional information with ingredients.
     */
    @GetMapping("/listBy/{itemId}")
    public ResponseEntity<NutritionalInformationDTO> getNutritionByItemId(@PathVariable String itemId) {
        if (itemId == null) {
            throw new IllegalArgumentException("Item ID cannot be null or empty");
        }
        if (itemId.trim().isEmpty()){
            return ResponseEntity.badRequest().body(null);
        }
        Optional<NutritionalInformationDTO> nutritionDTO = nutritionalInfoService.getNutritionByItemId(itemId);
        return nutritionDTO.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}
