package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.CalorieResponseDTO;
import com.applaud.fitbite.dto.UserCalorieRequestDTO;
import com.applaud.fitbite.services.UserCalorieDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/calories", produces="application/json")
public class UserCalorieDetailsController {
    private static final Logger logger = LoggerFactory.getLogger(UserCalorieDetailsController.class);
    private final UserCalorieDetailsService service;

    public UserCalorieDetailsController( UserCalorieDetailsService service1) {
        this.service = service1;
    }


    /** Handles POST request to calculate total calories for a user within a date range
     *
     * @param request
     * @return
     */

    @PostMapping
    public ResponseEntity<CalorieResponseDTO> getTotalCalories(@RequestBody(required = false) UserCalorieRequestDTO request) {
        if (isInvalidRequest(request)) {
            logger.error("Invalid request received.");
            return ResponseEntity.badRequest().build();
        }
        CalorieResponseDTO response = service.getTotalCalories(request.getUserId(), request.getStartDate(), request.getEndDate());
        return ResponseEntity.ok().body(response);
    }

    // Validate request
    private boolean isInvalidRequest(UserCalorieRequestDTO request) {
        return request == null
                || request.getUserId() == null
                || request.getStartDate() == null
                || request.getEndDate() == null;
    }

}