package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.MealUpdateRequest;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.model.UserCalorieDetails;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.MenuItemRepository;
import com.applaud.fitbite.repository.UserCalorieDetailsRepository;
import com.applaud.fitbite.repository.UserProfileRepository;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.responses.MealItemsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class MealService {

    @Autowired
    private UserCalorieDetailsRepository userCalorieDetailsRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    public GenericResponse getItemNames(Long userId, LocalDate date, String mealType) {
        List<String> itemNames = userCalorieDetailsRepository.findItemNamesByUserIdAndDateAndMealType(userId, date, mealType);

        if (itemNames.isEmpty()) {
            String errorMessage = String.format("No meal records found for userId: %d, mealType: %s, date: %s", userId, mealType, date);
            return GenericResponse.error(errorMessage);
        }

        return GenericResponse.success("Meal records found", new MealItemsResponse(itemNames));
    }

    private UserProfile getUserProfileOrThrow(Long userId) {
        return userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
    @Transactional
    public GenericResponse updateMeal(MealUpdateRequest request) {

        // Check if user exists
        Long userId = request.getUserId();
        UserProfile userProfile = getUserProfileOrThrow(userId);

        // Check if meal already exists
        LocalDate date = request.getDate();
        String mealType = request.getMealType();
        UserCalorieDetails meal = userCalorieDetailsRepository.findByUserIdAndDateAndMealType(userId, date, mealType);

        if (meal == null) {
            // Insert new meal record
            meal = new UserCalorieDetails();
            meal.setUserProfile(userProfile);
            meal.setDate(request.getDate());
            meal.setMealType(request.getMealType());
        }

        // Always update total calorie
        meal.setTotalCalorie(request.getTotalCalorie());

        // Handle menu item updates
        if (request.getItemNames() != null) {
            if (request.getItemNames().isEmpty()) {
                // If itemNames[] is empty, clear the menu items mapping in user_calorie_menu
                meal.getMenuItems().clear();
            } else {
                // Fetch item IDs for given item names, ensuring only one `item_id` per `item_name`
                List<MenuItem> menuItems = menuItemRepository.findDistinctByItemNames(request.getItemNames());

                if (menuItems.isEmpty()) {
                    return GenericResponse.error("Menu Items not found for itemNames: " + request.getItemNames());
                }

                // Convert List<MenuItem> to Set<MenuItem> and update meal
                Set<MenuItem> menuItemSet = new HashSet<>(menuItems);
                meal.setMenuItems(menuItemSet);
            }
        }

        // Save updated meal
        userCalorieDetailsRepository.save(meal);

        return GenericResponse.success("Meal updated successfully!", null);
    }

}
