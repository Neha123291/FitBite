package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.responses.MealCaloriesResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@code MenuItems}.
 *
 * @interface Provides CRUD operations for menu items.
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, String> {

    Optional<MenuItem> getByItemId(String id);

    Optional<List<MenuItem>> getAllByDiningLocation_LocationId(Integer id);

    Optional<List<MenuItem>> getAllByDiningLocation_LocationIdAndMealPeriodId(Integer locationId, Integer mealPeriodId);

    /**
     * Fetches menu items for a specific location.
     * If assignedDate is provided, it filters by that date.
     */
    @Query("""
        SELECT mi FROM MenuItem mi 
        WHERE mi.diningLocation.locationId = :locationId 
        AND (:assignedDate IS NULL OR mi.assignedDate = :assignedDate)
    """)
    Optional<List<MenuItem>> getAllByLocationIdAndAssignedDate(
            @Param("locationId") Integer locationId,
            @Param("assignedDate") LocalDate assignedDate
    );

    // Custom Query to Fetch Distinct Meal Name and Any Calorie Value
    @Query("""
        SELECT new com.applaud.fitbite.responses.MealCaloriesResponse(mi.itemName, ni.calories) 
        FROM MenuItem mi 
        JOIN NutritionalInformation ni ON mi.itemId = ni.itemId 
        WHERE ni.calories IS NOT NULL
        GROUP BY mi.itemName, ni.calories
    """)
    List<MealCaloriesResponse> getMealCalories();

    // Fetch only one MenuItem per item name (selecting the first occurrence based on the lowest item_id)
    @Query("""
        SELECT mi FROM MenuItem mi 
        WHERE mi.itemId = (SELECT MIN(mi2.itemId) FROM MenuItem mi2 WHERE mi2.itemName = mi.itemName) 
        AND mi.itemName IN :itemNames
    """)
    List<MenuItem> findDistinctByItemNames(@Param("itemNames") List<String> itemNames);
}