package com.applaud.fitbite.services;

import com.applaud.fitbite.model.MealPeriod;
import com.applaud.fitbite.repository.MealPeriodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealPeriodsServiceTest {

    @Mock
    private MealPeriodRepository mealPeriodRepository;

    @InjectMocks
    private MealPeriodsService mealPeriodsService;

    private MealPeriod mockMealPeriod;

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 999;

    @BeforeEach
    void setUp() {
        mockMealPeriod = new MealPeriod();
        mockMealPeriod.setPeriodId(VALID_ID);
        mockMealPeriod.setMealPeriodName("Lunch");
    }

    @Test
    void getAllMealPeriods_ShouldReturnList() {
        when(mealPeriodRepository.findAll()).thenReturn(Arrays.asList(mockMealPeriod));

        List<MealPeriod> result = mealPeriodsService.getAllMealPeriods();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Lunch", result.get(0).getMealPeriodName());

        verify(mealPeriodRepository, times(1)).findAll();
    }

    @Test
    void getMealPeriodById_ValidId_ShouldReturnMealPeriod() {
        when(mealPeriodRepository.findById(VALID_ID)).thenReturn(Optional.of(mockMealPeriod));

        Optional<MealPeriod> result = mealPeriodsService.getMealPeriodById(VALID_ID);

        assertTrue(result.isPresent());
        assertEquals("Lunch", result.get().getMealPeriodName());

        verify(mealPeriodRepository, times(1)).findById(VALID_ID);
    }

    @Test
    void getMealPeriodById_InvalidId_ShouldReturnEmpty() {
        when(mealPeriodRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Optional<MealPeriod> result = mealPeriodsService.getMealPeriodById(INVALID_ID);

        assertTrue(result.isEmpty());
        verify(mealPeriodRepository, times(1)).findById(INVALID_ID);
    }

    @Test
    void saveMealPeriod_ShouldReturnSavedMealPeriod() {
        when(mealPeriodRepository.save(mockMealPeriod)).thenReturn(mockMealPeriod);

        MealPeriod result = mealPeriodsService.saveMealPeriod(mockMealPeriod);

        assertNotNull(result);
        assertEquals("Lunch", result.getMealPeriodName());

        verify(mealPeriodRepository, times(1)).save(mockMealPeriod);
    }

    @Test
    void deleteMealPeriod_ShouldCallRepositoryDelete() {
        doNothing().when(mealPeriodRepository).deleteById(VALID_ID);

        mealPeriodsService.deleteMealPeriod(VALID_ID);

        verify(mealPeriodRepository, times(1)).deleteById(VALID_ID);
    }
}
