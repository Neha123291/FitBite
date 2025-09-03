package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.CalorieResponseDTO;
import com.applaud.fitbite.repository.UserCalorieDetailsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
@Service
public class UserCalorieDetailsService {
    private final UserCalorieDetailsRepository userCalorieDetailsRepository;

    public UserCalorieDetailsService(UserCalorieDetailsRepository userCalorieDetailsRepository) {
        this.userCalorieDetailsRepository = userCalorieDetailsRepository;
    }

    // Retrieves total calories for a user within a date range and returns response DTO
    public CalorieResponseDTO getTotalCalories(Long userId, LocalDate startDate, LocalDate endDate) {
        Integer totalCalories = userCalorieDetailsRepository.getTotalCalories(userId, startDate, endDate);

        return new CalorieResponseDTO(userId, totalCalories != null ? totalCalories : 0);
    }

}
