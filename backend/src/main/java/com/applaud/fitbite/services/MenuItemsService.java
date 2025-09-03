package com.applaud.fitbite.services;

import com.applaud.fitbite.config.Scheduler;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.repository.MenuItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing menu items.
 *
 * @service Provides methods for business logic related to menu items.
 */
@Service
public class MenuItemsService {
    private static final Logger logger = LoggerFactory.getLogger(Scheduler.class);

    @Autowired
    private MenuItemRepository menuItemRepository;

    /**
     * Retrieves all menu items from the database.
     *
     * @return A list of {@code MenuItems} objects.
     */
    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    /**
     * Finds a menu item by its ID.
     *
     * @param id The ID of the menu item to retrieve.
     * @return An {@code Optional} containing the menu item if found.
     */
    public Optional<MenuItem> getMenuItemById(String id) {
        return menuItemRepository.getByItemId(id);
    }

    /**
     * Retrieves menu items by location ID.
     *
     * @param locationId The location ID.
     * @return A list of menu items for the given location.
     */
    public Optional<List<MenuItem>> getMenusByLocationId(Integer locationId) {
        return menuItemRepository.getAllByDiningLocation_LocationId(locationId);
    }

    /**
     * Retrieves menu items by location ID and assigned date.
     * If assignedDate is null, returns all menu items for the location.
     *
     * @param locationId   The location ID.
     * @param assignedDate (Optional) The assigned date.
     * @return A list of menu items for the given location and date.
     */
    public Optional<List<MenuItem>> getMenusByLocationIdAndDate(Integer locationId, String assignedDate) {
        LocalDate parsedDate = null;

        if (assignedDate != null && !assignedDate.isEmpty()) {

            try {
                parsedDate = LocalDate.parse(assignedDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (Exception e) {
                logger.info("Invalid date format: " + assignedDate);
                return Optional.empty();
            }
        }

        if (parsedDate == null) {
            return menuItemRepository.getAllByDiningLocation_LocationId(locationId);
        }
        return Optional.of(menuItemRepository.getAllByLocationIdAndAssignedDate(locationId, parsedDate).orElse(List.of()));
    }

    /**
     * Retrieves menu items by location and meal period.
     *
     * @param locationId The location ID.
     * @param mealPeriodId The meal period ID.
     * @return A list of menu items for the given location and meal period.
     */
    public Optional<List<MenuItem>> getMenusByLocationAndPeriod(Integer locationId, Integer mealPeriodId) {
        return menuItemRepository.getAllByDiningLocation_LocationIdAndMealPeriodId(locationId, mealPeriodId);
    }

    /**
     * Saves a new or updated menu item in the database.
     *
     * @param item The {@code MenuItems} object to save.
     * @return The saved {@code MenuItems} object.
     */
    public MenuItem saveMenuItem(MenuItem item) {
        return menuItemRepository.save(item);
    }

    /**
     * Deletes a menu item by its ID.
     *
     * @param id The ID of the menu item to delete.
     */
    public void deleteMenuItem(String id) {
        menuItemRepository.deleteById(id);
    }
}