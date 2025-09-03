package com.applaud.fitbite.repository;

import com.applaud.fitbite.dto.StepSessionRequestDto;
import com.applaud.fitbite.dto.StepSessionResponseDto;
import com.applaud.fitbite.dto.StepSessionSummaryDto;
import com.applaud.fitbite.model.StepSession;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service repository interface for managing step session operations.
 * related to step sessions.
 */
public interface StepSessionServiceRepository {
    /**
     * Saves a new step session based on the provided request data.
     *
     * @param requestDto the DTO containing the step session data to save
     * @return the saved step session as a response DTO
     */
    StepSessionResponseDto saveStepSession(StepSessionRequestDto requestDto);

    /**
     * Retrieves all step sessions for a given user.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @return a list of step session response DTOs for the user
     */
    List<StepSessionResponseDto> getStepSessionsByUser(Long userId);

    /**
     * Retrieves step sessions for a given user that occurred today.
     *
     * @param userId the ID of the user whose daily step sessions are to be retrieved
     * @return a list of step session response DTOs for today
     */
    List<StepSessionResponseDto> getDailyStepSessions(Long userId);

    /**
     * Retrieves step sessions for a given user that occurred within the current week.
     *
     * @param userId the ID of the user whose weekly step sessions are to be retrieved
     * @return a list of step session response DTOs for the current week
     */
    List<StepSessionResponseDto> getWeeklyStepSessions(Long userId);

    /**
     * Retrieves a summary of step sessions for a given user for today.
     *
     * @param userId the ID of the user whose daily summary is to be retrieved
     * @return a summary DTO containing aggregated data for today
     */
    StepSessionSummaryDto getDailySummary(Long userId);

    /**
     * Retrieves a summary of step sessions for a given user for the current week.
     *
     * @param userId the ID of the user whose weekly summary is to be retrieved
     * @return a summary DTO containing aggregated data for the current week
     */
    StepSessionSummaryDto getWeeklySummary(Long userId);

    /**
     * Retrieves step sessions for a given user within a specified date range.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of StepSession entities within the specified date range
     */
    List<StepSession> getSessionsByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Retrieves a summary of step sessions for a given user within a specified date range.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a summary DTO containing aggregated data for the specified date range
     */
    StepSessionSummaryDto getSummaryByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Retrieves step sessions for a given user on a specific date.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param date the date for which step sessions are to be retrieved
     * @return a list of StepSession entities for the specified date
     */
    List<StepSession> getSessionsByDate(Long userId, LocalDate date);

    /**
     * Retrieves a summary of step sessions from the start of the week (Monday) to a specified date.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param date the end date up to which the summary is calculated
     * @return a summary DTO containing aggregated data from Monday to the specified date
     * @throws IllegalArgumentException if the specified date is in the future
     */
    StepSessionSummaryDto getSummaryFromMondayToDate(Long userId, LocalDate date);

    // summary of the particular date
    StepSessionSummaryDto getSummaryByDate(Long userId, LocalDate date);
}