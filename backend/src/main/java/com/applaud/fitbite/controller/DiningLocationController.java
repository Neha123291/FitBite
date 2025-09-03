package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.services.DiningLocationsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing dining locations.
 *
 * @apiNote Provides endpoints to create, retrieve, update, and delete dining locations.
 */

@RestController
@RequestMapping("/api/locations")
public class DiningLocationController {

    @Autowired
    private DiningLocationsService diningLocationsService;

    /**
     * Retrieves a list of all dining locations.
     *
     * @return A list of {@code DiningLocations} objects.
     */
    @GetMapping
    public List<DiningLocation> getAllLocations() {
        return diningLocationsService.getAllLocations();
    }

    /**
     * Retrieves a dining location by its ID.
     *
     * @param id The ID of the dining location to retrieve.
     * @return A {@code ResponseEntity} containing the dining location if found, or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DiningLocation> getLocationById(@PathVariable Integer id) {
        return diningLocationsService.getLocationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new dining location.
     *
     * @param location The {@code DiningLocations} object to create.
     * @return The created {@code DiningLocations} object.
     */
    @PostMapping
    public DiningLocation createLocation(@RequestBody DiningLocation location) {
        return diningLocationsService.saveLocation(location);
    }

    /**
     * Deletes a dining location by its ID.
     *
     * @param id The ID of the dining location to delete.
     * @return A {@code ResponseEntity} indicating no content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Integer id) {
        diningLocationsService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
}
