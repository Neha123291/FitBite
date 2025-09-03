package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.UserCalorieDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface UserCalorieDetailsRepository extends JpaRepository<UserCalorieDetails, Long> {

    // Fetch item names for a user's meal on a specific date
    @Query("SELECT mi.itemName FROM UserCalorieDetails ucd " +
            "JOIN ucd.menuItems mi " +
            "WHERE ucd.userProfile.userId = :userId " +
            "AND ucd.date = :date " +
            "AND ucd.mealType = :mealType")
    List<String> findItemNamesByUserIdAndDateAndMealType(
            @Param("userId") Long userId,
            @Param("date") LocalDate date,
            @Param("mealType") String mealType
    );

    // Check if a meal record already exists for the user, date, and meal type
    @Query("SELECT ucd FROM UserCalorieDetails ucd " +
            "WHERE ucd.userProfile.userId = :userId " +
            "AND ucd.date = :date " +
            "AND ucd.mealType = :mealType")
    UserCalorieDetails findByUserIdAndDateAndMealType(
            @Param("userId") Long userId,
            @Param("date") LocalDate date,
            @Param("mealType") String mealType
    );

    // Queries total calorie sum for a user within a specified date range

    @Query(value = "SELECT SUM(total_calorie) FROM user_calorie_details WHERE user_id = :userId AND date BETWEEN :startDate AND :endDate", nativeQuery = true)
    Integer getTotalCalories(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

}

