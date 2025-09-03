package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.MealPeriod;
import com.applaud.fitbite.services.MealPeriodsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealPeriodControllerTest {

    @Mock
    private MealPeriodsService mealPeriodsService;

    @InjectMocks
    private MealPeriodController mealPeriodController;

    private MealPeriod testPeriod;

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 99;
    private static final int HTTP_OK = 200;
    private static final int HTTP_NOT_FOUND = 404;
    private static final int HTTP_NO_CONTENT = 204;

    @BeforeEach
    void setUp() {
        testPeriod = new MealPeriod();
        testPeriod.setPeriodId(VALID_ID);
        testPeriod.setMealPeriodName("Breakfast");
    }

    /** Test should return a list of meal periods */
    @Test
    void getAllMealPeriods_ShouldReturnList() {
        List<MealPeriod> mockList = Arrays.asList(testPeriod);
        when(mealPeriodsService.getAllMealPeriods()).thenReturn(mockList);

        List<MealPeriod> result = mealPeriodController.getAllMealPeriods();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Breakfast", result.get(0).getMealPeriodName());
        verify(mealPeriodsService, times(1)).getAllMealPeriods();
    }

    /** Test should return a meal period if ID is valid */
    @Test
    void getMealPeriodById_ValidId_ShouldReturnPeriod() {
        when(mealPeriodsService.getMealPeriodById(VALID_ID)).thenReturn(Optional.of(testPeriod));

        ResponseEntity<MealPeriod> response = mealPeriodController.getMealPeriodById(VALID_ID);

        assertEquals(HTTP_OK, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Breakfast", response.getBody().getMealPeriodName());
        verify(mealPeriodsService, times(1)).getMealPeriodById(VALID_ID);
    }

    /** Test should return 404 if meal period not found */
    @Test
    void getMealPeriodById_InvalidId_ShouldReturnNotFound() {
        when(mealPeriodsService.getMealPeriodById(INVALID_ID)).thenReturn(Optional.empty());

        ResponseEntity<MealPeriod> response = mealPeriodController.getMealPeriodById(INVALID_ID);

        assertEquals(HTTP_NOT_FOUND, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(mealPeriodsService, times(1)).getMealPeriodById(INVALID_ID);
    }

    /** Test should create and return new meal period */
    @Test
    void createMealPeriod_ValidInput_ShouldReturnSavedPeriod() {
        when(mealPeriodsService.saveMealPeriod(testPeriod)).thenReturn(testPeriod);

        MealPeriod result = mealPeriodController.createMealPeriod(testPeriod);

        assertNotNull(result);
        assertEquals("Breakfast", result.getMealPeriodName());
        verify(mealPeriodsService, times(1)).saveMealPeriod(testPeriod);
    }

    /** Test should delete a meal period */
    @Test
    void deleteMealPeriod_ValidId_ShouldReturnNoContent() {
        doNothing().when(mealPeriodsService).deleteMealPeriod(VALID_ID);

        ResponseEntity<Void> response = mealPeriodController.deleteMealPeriod(VALID_ID);

        assertEquals(HTTP_NO_CONTENT, response.getStatusCodeValue());
        verify(mealPeriodsService, times(1)).deleteMealPeriod(VALID_ID);
    }
}
