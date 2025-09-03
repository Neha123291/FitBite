package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.*;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.repository.StepSessionServiceRepository;
import com.applaud.fitbite.services.StepSessionMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * REST controller for managing step sessions.
 */
@RestController
@RequestMapping("/api/steps")
public class StepSessionController {

    private final StepSessionServiceRepository stepSessionServiceRepository;
    private final StepSessionMapper mapper;

    /**
     * Constructs a new StepSessionController with the required dependencies.
     *
     * @param stepSessionServiceRepository the service repository for step session operations
     * @param mapper the mapper for converting between entities and DTOs
     */
    @Autowired
    public StepSessionController(StepSessionServiceRepository stepSessionServiceRepository, StepSessionMapper mapper) {
        this.stepSessionServiceRepository = stepSessionServiceRepository;
        this.mapper = mapper;
    }

    /**
     * Creates a new step session.
     *
     * @param requestDto the request DTO containing the step session data
     * @return a ResponseEntity containing the saved step session as a response DTO
     */
    @PostMapping
    public ResponseEntity<StepSessionResponseDto> saveStepSession(@Valid @RequestBody StepSessionRequestDto requestDto) {
        StepSessionResponseDto responseDto = stepSessionServiceRepository.saveStepSession(requestDto);
        return ResponseEntity.ok(responseDto);
    }

    /**
     * Retrieves all step sessions for a specific user.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @return a ResponseEntity containing a list of step session response DTOs
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<StepSessionResponseDto>> getStepSessionsByUser(@PathVariable Long userId) {
        List<StepSessionResponseDto> sessions = stepSessionServiceRepository.getStepSessionsByUser(userId);
        return ResponseEntity.ok(sessions);
    }

    /**
     * Retrieves today's step sessions for a specific user.
     *
     * @param userId the ID of the user whose daily step sessions are to be retrieved
     * @return a ResponseEntity containing a list of step session response DTOs for today
     */
    @GetMapping("/{userId}/daily")
    public ResponseEntity<List<StepSessionResponseDto>> getDailyStepSessions(@PathVariable Long userId) {
        List<StepSessionResponseDto> sessions = stepSessionServiceRepository.getDailyStepSessions(userId);
        return ResponseEntity.ok(sessions);
    }

    /**
     * Retrieves this week's step sessions for a specific user.
     *
     * @param userId the ID of the user whose weekly step sessions are to be retrieved
     * @return a ResponseEntity containing a list of step session response DTOs for the current week
     */
    @GetMapping("/{userId}/weekly")
    public ResponseEntity<List<StepSessionResponseDto>> getWeeklyStepSessions(@PathVariable Long userId) {
        List<StepSessionResponseDto> sessions = stepSessionServiceRepository.getWeeklyStepSessions(userId);
        return ResponseEntity.ok(sessions);
    }

    /**
     * Retrieves a summary of this week's step sessions for a specific user.
     *
     * @param userId the ID of the user whose weekly summary is to be retrieved
     * @return a ResponseEntity containing a summary DTO for the current week
     */
    @GetMapping("/{userId}/wsum")
    public ResponseEntity<StepSessionSummaryDto> getWeeklySummary(@PathVariable Long userId) {
        StepSessionSummaryDto summary = stepSessionServiceRepository.getWeeklySummary(userId);
        return ResponseEntity.ok(summary);
    }

    /**
     * Retrieves a summary of today's step sessions for a specific user.
     *
     * @param userId the ID of the user whose daily summary is to be retrieved
     * @return a ResponseEntity containing a summary DTO for today
     */
    @GetMapping("/{userId}/dsum")
    public ResponseEntity<StepSessionSummaryDto> getDailySummary(@PathVariable Long userId) {
        StepSessionSummaryDto summary = stepSessionServiceRepository.getDailySummary(userId);
        return ResponseEntity.ok(summary);
    }

    /**
     * Retrieves step sessions within a specified date range for a specific user.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param dateRange the DTO containing the start and end dates of the range
     * @return a ResponseEntity containing a list of step session response DTOs within the date range
     */
    @PostMapping("/{userId}/range")
    public ResponseEntity<List<StepSessionResponseDto>> getSessionsByDateRange(
            @PathVariable Long userId,
            @Valid @RequestBody DateRangeDto dateRange) {
        LocalDateTime startDate = dateRange.getStartDate();
        LocalDateTime endDate = dateRange.getEndDate();
        List<StepSession> sessions = stepSessionServiceRepository.getSessionsByDateRange(userId, startDate, endDate);
        List<StepSessionResponseDto> responseDtos = mapper.toResponseDtoList(sessions);
        return ResponseEntity.ok(responseDtos);
    }

    /**
     * Retrieves a summary of step sessions within a specified date range for a specific user.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param dateRange the DTO containing the start and end dates of the range
     * @return a ResponseEntity containing a summary DTO for the date range
     */
    @PostMapping("/{userId}/srange")
    public ResponseEntity<StepSessionSummaryDto> getSummaryByDateRange(
            @PathVariable Long userId,
            @Valid @RequestBody DateRangeDto dateRange) {
        LocalDateTime startDate = dateRange.getStartDate();
        LocalDateTime endDate = dateRange.getEndDate();
        StepSessionSummaryDto summary = stepSessionServiceRepository.getSummaryByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(summary);
    }

    /**
     * Retrieves step sessions for a specific date for a given user.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param dateDto the DTO containing the date in string format
     * @return a ResponseEntity containing a list of step session response DTOs for the specified date
     * @throws IllegalArgumentException if the date format is invalid
     */
    @PostMapping("/{userId}/date")
    public ResponseEntity<List<StepSessionResponseDto>> getSessionsByDate(
            @PathVariable Long userId,
            @Valid @RequestBody DateDto dateDto) {
        try {
            LocalDate parsedDate = LocalDate.parse(dateDto.getDate());
            List<StepSession> sessions = stepSessionServiceRepository.getSessionsByDate(userId, parsedDate);
            List<StepSessionResponseDto> responseDtos = mapper.toResponseDtoList(sessions);
            return ResponseEntity.ok(responseDtos);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + dateDto.getDate());
        }
    }



    /**
     * Retrieves a summary of step sessions from the start of the week (Monday) to a specified date.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param dateDto the DTO containing the date in string format
     * @return a ResponseEntity containing a summary DTO from Monday to the specified date
     * @throws IllegalArgumentException if the date format is invalid or the date is in the future
     */
    @PostMapping("/{userId}/wsumtd")
    public ResponseEntity<StepSessionSummaryDto> getWeeklySumToDate(
            @PathVariable Long userId,
            @Valid @RequestBody DateDto dateDto) {
        try {
            LocalDate parsedDate = LocalDate.parse(dateDto.getDate());
            StepSessionSummaryDto summary = stepSessionServiceRepository.getSummaryFromMondayToDate(userId, parsedDate);
            return ResponseEntity.ok(summary);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + dateDto.getDate());
        }
    }

    // summary of the particular date
    @PostMapping("/{userId}/pdsum")
    public ResponseEntity<StepSessionSummaryDto> getSummaryByDate(
            @PathVariable Long userId,
            @Valid @RequestBody DateDto dateDto) {
        try {
            LocalDate date = LocalDate.parse(dateDto.getDate());
            StepSessionSummaryDto summary = stepSessionServiceRepository.getSummaryByDate(userId, date);
            return ResponseEntity.ok(summary);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + dateDto.getDate());
        }
    }

}