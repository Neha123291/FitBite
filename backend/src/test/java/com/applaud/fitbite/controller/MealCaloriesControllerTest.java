package com.applaud.fitbite.controller;

import com.applaud.fitbite.responses.MealCaloriesResponse;
import com.applaud.fitbite.services.MealCaloriesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealCaloriesControllerTest {

    @Mock
    private MealCaloriesService mealCaloriesService;

    @InjectMocks
    private MealCaloriesController mealCaloriesController;

    private List<MealCaloriesResponse> mockMealCalories;

    private static final String MEAL_1 = "Chicken Salad";
    private static final String CALORIES_1 = "450";
    private static final String MEAL_2 = "Veggie Wrap";
    private static final String CALORIES_2 = "300";
    private static final int EXPECTED_SIZE = 2;

    @BeforeEach
    void setUp() {
        mockMealCalories = createMockMealCalories();
    }

    private List<MealCaloriesResponse> createMockMealCalories() {
        return Arrays.asList(
                new MealCaloriesResponse(MEAL_1, CALORIES_1),
                new MealCaloriesResponse(MEAL_2, CALORIES_2)
        );
    }

    /**Test Should return a list of meal calories when the service provides valid data.*/
    @Test
    void getMealCalories_ShouldReturnListOfCalories() {
        // Arrange
        when(mealCaloriesService.getMealCalories()).thenReturn(mockMealCalories);

        // Act
        List<MealCaloriesResponse> response = mealCaloriesController.getMealCalories();

        // Assert
        assertNotNull(response);
        assertEquals(EXPECTED_SIZE, response.size());
        assertEquals(MEAL_1, response.get(0).getMealName());
        assertEquals(CALORIES_1, response.get(0).getCalories());

        verify(mealCaloriesService, times(1)).getMealCalories();
    }

    /**Test Should return an empty list when no meal data is available.*/
    @Test
    void getMealCalories_WhenNoMeals_ShouldReturnEmptyList() {
        // Arrange
        when(mealCaloriesService.getMealCalories()).thenReturn(Collections.emptyList());

        // Act
        List<MealCaloriesResponse> response = mealCaloriesController.getMealCalories();

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());
        verify(mealCaloriesService, times(1)).getMealCalories();
    }

    /**Test Should throw a RuntimeException when the service encounters an error.*/
    @Test
    void getMealCalories_WhenServiceThrowsException_ShouldThrowException() {
        // Arrange
        when(mealCaloriesService.getMealCalories()).thenThrow(new RuntimeException("Database Error"));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            mealCaloriesController.getMealCalories();
        });

        assertEquals("Database Error", exception.getMessage());
        verify(mealCaloriesService, times(1)).getMealCalories();
    }
}
