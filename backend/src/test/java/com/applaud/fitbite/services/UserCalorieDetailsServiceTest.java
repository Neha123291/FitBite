package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.CalorieResponseDTO;
import com.applaud.fitbite.repository.UserCalorieDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCalorieDetailsServiceTest {

    @Mock
    private UserCalorieDetailsRepository repository;

    @InjectMocks
    private UserCalorieDetailsService service;

    private Long userId;
    private LocalDate startDate;
    private LocalDate endDate;

    private static final int START_YEAR = 2024;
    private static final int START_MONTH = 3;
    private static final int START_DAY = 1;
    private static final int END_DAY = 10;
    private static final int MOCK_TOTAL_CALORIES = 1800;
    private static final int ZERO_CALORIES = 0;

    @BeforeEach
    void setUp() {
        userId = 1L;
        startDate = LocalDate.of(START_YEAR, START_MONTH, START_DAY);
        endDate = LocalDate.of(START_YEAR, START_MONTH, END_DAY);
    }

    /** Test should return total calories when valid data is present */
    @Test
    void getTotalCalories_ValidData_ShouldReturnCalorieResponse() {
        when(repository.getTotalCalories(userId, startDate, endDate)).thenReturn(MOCK_TOTAL_CALORIES);

        CalorieResponseDTO response = service.getTotalCalories(userId, startDate, endDate);

        assertEquals(userId, response.getUserId());
        assertEquals(MOCK_TOTAL_CALORIES, response.getTotalCalories());

        verify(repository, times(1)).getTotalCalories(userId, startDate, endDate);
    }

    /** Test should return zero calories when repository returns null */
    @Test
    void getTotalCalories_NoData_ShouldReturnZeroCalories() {
        when(repository.getTotalCalories(userId, startDate, endDate)).thenReturn(null);

        CalorieResponseDTO response = service.getTotalCalories(userId, startDate, endDate);

        assertEquals(userId, response.getUserId());
        assertEquals(ZERO_CALORIES, response.getTotalCalories());

        verify(repository, times(1)).getTotalCalories(userId, startDate, endDate);
    }
}
