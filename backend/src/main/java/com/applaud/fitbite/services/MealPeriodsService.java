package com.applaud.fitbite.services;

import com.applaud.fitbite.model.MealPeriod;
import com.applaud.fitbite.repository.MealPeriodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing meal periods.
 *
 * @service Provides methods for business logic related to meal periods.
 */
@Service
public class MealPeriodsService {

    @Autowired
    private MealPeriodRepository mealPeriodRepository;

    /**
     * Retrieves all meal periods from the database.
     *
     * @return A list of {@code MealPeriods} objects.
     */
    public List<MealPeriod> getAllMealPeriods() {
        return mealPeriodRepository.findAll();
    }

    /**
     * Finds a meal period by its ID.
     *
     * @param id The ID of the meal period to retrieve.
     * @return An {@code Optional} containing the meal period if found.
     */
    public Optional<MealPeriod> getMealPeriodById(Integer id) {
        return mealPeriodRepository.findById(id);
    }

    /**
     * Saves a new or updated meal period in the database.
     *
     * @param period The {@code MealPeriods} object to save.
     * @return The saved {@code MealPeriods} object.
     */
    public MealPeriod saveMealPeriod(MealPeriod period) {
        return mealPeriodRepository.save(period);
    }

    /**
     * Deletes a meal period by its ID.
     *
     * @param id The ID of the meal period to delete.
     */
    public void deleteMealPeriod(Integer id) {
        mealPeriodRepository.deleteById(id);
    }
}
