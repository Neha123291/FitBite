package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.MealRequest;
import com.applaud.fitbite.dto.MealUpdateRequest;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.services.MealService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealControllerTest {

    @Mock
    private MealService mealService;

    @InjectMocks
    private MealController mealController;

    private MealRequest validMealRequest;
    private MealUpdateRequest validMealUpdateRequest;
    private GenericResponse successResponse;
    private GenericResponse errorResponse;

    @BeforeEach
    void setUp() {
        validMealRequest = new MealRequest();
        validMealRequest.setUserId(1L);
        validMealRequest.setDate(LocalDate.parse("2025-03-10"));
        validMealRequest.setMealType("Lunch");
        validMealUpdateRequest = new MealUpdateRequest();
        validMealUpdateRequest.setUpdatedItems("Grilled Chicken");
        successResponse = GenericResponse.success("Operation completed successfully", null);
        errorResponse = GenericResponse.error("Invalid request");
    }

    /**Test Should return a success response when a valid meal request is provided.
     *
     */
    @Test
    void getItemNames_ValidRequest_ShouldReturnSuccessResponse() {
        // Arrange
        Long userId = validMealRequest.getUserId();
        LocalDate date = validMealRequest.getDate();
        String mealType = validMealRequest.getMealType();

        when(mealService.getItemNames(userId, date, mealType))
                .thenReturn(successResponse);

        // Act
        GenericResponse response = mealController.getItemNames(validMealRequest);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Operation completed successfully", response.getMessage());

        verify(mealService, times(1)).getItemNames(userId, date, mealType);
    }

    /**Test Should throw NullPointerException when the request is null.
     *
     */
    @Test
    void getItemNames_NullRequest_ShouldThrowException() {
        assertThrows(NullPointerException.class, () -> mealController.getItemNames(null));
        verify(mealService, never()).getItemNames(any(), any(), any());
    }


    /**Test Should return a success response when a valid meal update request is provided.
     *
     */
    @Test
    void updateMeal_ValidRequest_ShouldReturnSuccessResponse() {
        when(mealService.updateMeal(validMealUpdateRequest)).thenReturn(successResponse);
        GenericResponse response = mealController.updateMeal(validMealUpdateRequest);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Operation completed successfully", response.getMessage());

        verify(mealService, times(1)).updateMeal(validMealUpdateRequest);
    }


    /**Test Should throw NullPointerException when the meal update request is null.
     *
     */
    @Test
    void updateMeal_NullRequest_ShouldThrowException() {
        Exception exception = assertThrows(NullPointerException.class, () -> {
            mealController.updateMeal(null);
        });
        assertEquals("Meal update request cannot be null", exception.getMessage());
        verify(mealService, never()).updateMeal(any());
    }

    /**Test Should throw RuntimeException when the service fails while updating a meal.
     *
     */
    @Test
    void updateMeal_ServiceFailure_ShouldReturnErrorResponse() {
        when(mealService.updateMeal(any())).thenThrow(new RuntimeException("Database Error"));
        Exception exception = assertThrows(RuntimeException.class, () -> {
            mealController.updateMeal(validMealUpdateRequest);
        });
        assertEquals("Database Error", exception.getMessage());
        verify(mealService, times(1)).updateMeal(validMealUpdateRequest);
    }
}