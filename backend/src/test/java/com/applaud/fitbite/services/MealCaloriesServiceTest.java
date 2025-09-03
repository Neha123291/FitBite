package com.applaud.fitbite.services;

import com.applaud.fitbite.repository.MenuItemRepository;
import com.applaud.fitbite.responses.MealCaloriesResponse;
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
class MealCaloriesServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private MealCaloriesService mealCaloriesService;

    private List<MealCaloriesResponse> mockResponseList;

    private static final String MEAL_1_NAME = "Chicken Biryani";
    private static final String MEAL_2_NAME = "Veg Wrap";
    private static final String MEAL_1_CALORIES = "600";
    private static final String MEAL_2_CALORIES = "350";
    private static final int EXPECTED_MEAL_COUNT = 2;
    private static final String DATABASE_ERROR_MESSAGE = "Database error";

    @BeforeEach
    void setUp() {
        MealCaloriesResponse response1 = new MealCaloriesResponse(MEAL_1_NAME, MEAL_1_CALORIES);
        MealCaloriesResponse response2 = new MealCaloriesResponse(MEAL_2_NAME, MEAL_2_CALORIES);
        mockResponseList = Arrays.asList(response1, response2);
    }

    @Test
    void getMealCalories_ShouldReturnListOfCalories() {
        when(menuItemRepository.getMealCalories()).thenReturn(mockResponseList);

        List<MealCaloriesResponse> result = mealCaloriesService.getMealCalories();

        assertNotNull(result);
        assertEquals(EXPECTED_MEAL_COUNT, result.size());
        assertEquals(MEAL_1_NAME, result.get(0).getMealName());
        assertEquals(MEAL_1_CALORIES, result.get(0).getCalories());

        verify(menuItemRepository, times(1)).getMealCalories();
    }

    @Test
    void getMealCalories_EmptyList_ShouldReturnEmpty() {
        when(menuItemRepository.getMealCalories()).thenReturn(Collections.emptyList());

        List<MealCaloriesResponse> result = mealCaloriesService.getMealCalories();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(menuItemRepository, times(1)).getMealCalories();
    }

    @Test
    void getMealCalories_WhenRepositoryThrowsException_ShouldPropagate() {
        when(menuItemRepository.getMealCalories()).thenThrow(new RuntimeException(DATABASE_ERROR_MESSAGE));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            mealCaloriesService.getMealCalories();
        });

        assertEquals(DATABASE_ERROR_MESSAGE, exception.getMessage());
        verify(menuItemRepository, times(1)).getMealCalories();
    }
}
