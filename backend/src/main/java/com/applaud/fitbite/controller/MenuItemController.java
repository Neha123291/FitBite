package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.MenuItemRequest;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.services.MenuItemsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing menu items.
 *
 * @apiNote Provides endpoints to create, retrieve, update, and delete menu items.
 */
@RestController
@RequestMapping("/api/item")
public class MenuItemController {

    @Autowired
    private MenuItemsService menuItemsService;

    /**
     * Retrieves a list of all menu items.
     *
     * @return A list of {@code MenuItems} objects.
     */
    @GetMapping
    public List<MenuItem> getAllMenuItems() {
        return menuItemsService.getAllMenuItems();
    }

    /**
     * Retrieves a menu item by its ID.
     *
     * @param id The ID of the menu item to retrieve.
     * @return A {@code ResponseEntity} containing the menu item if found, or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable String id) {
        return ResponseEntity.of(menuItemsService.getMenuItemById(id));
    }

    /**
     * Retrieves menu items by location ID and optionally by assigned date.
     *
     * @param id   The location ID.
     * @param date (Optional) The assigned date in "yyyy-MM-dd" format.
     * @return A list of menu items for the specified location and date.
     */
    @GetMapping("/getByLocationId/{id}")
    public ResponseEntity<List<MenuItem>> getMenusByLocationIdAndDate(
            @PathVariable Integer id,
            @RequestParam(required = false) String date) {
        if (id == null) {
            throw new IllegalArgumentException("Location ID cannot be null");
        }
        return ResponseEntity.ok(menuItemsService.getMenusByLocationIdAndDate(id, date).orElse(List.of()));
    }

    @PostMapping("/getByPeriod")
    public ResponseEntity<List<MenuItem>> getMenuByPeriodAndLocation(@RequestBody MenuItemRequest request) {
        Integer locationId = request.getLocationId();
        Integer mealPeriodId = request.getMealPeriodId();
        List<MenuItem> menuItems = menuItemsService.getMenusByLocationAndPeriod(locationId, mealPeriodId).get();
        return ResponseEntity.ok(menuItems);
    }

    /**
     * Creates a new menu item.
     *
     * @param item The {@code MenuItems} object to create.
     * @return The created {@code MenuItems} object.
     */
    @PostMapping
    public MenuItem createMenuItem(@RequestBody MenuItem item) {
        return menuItemsService.saveMenuItem(item);
    }

    /**
     * Deletes a menu item by its ID.
     *
     * @param id The ID of the menu item to delete.
     * @return A {@code ResponseEntity} indicating no content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable String id) {
        menuItemsService.deleteMenuItem(id);
        return ResponseEntity.noContent().build();
    }
}