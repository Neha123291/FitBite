package com.applaud.fitbite.services;

import com.applaud.fitbite.responses.MealCaloriesResponse;
import com.applaud.fitbite.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MealCaloriesService {

    private final MenuItemRepository menuItemRepository;

    public MealCaloriesService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public List<MealCaloriesResponse> getMealCalories() {
        return menuItemRepository.getMealCalories();
    }
}
