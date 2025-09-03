package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.StepSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

import java.util.List;

/**
 * Repository interface for managing StepSession entities.
 */
public interface StepSessionRepository extends JpaRepository<StepSession, Long> {
    /**
     * Retrieves all step sessions associated with a specific user ID.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @return a list of StepSession entities for the specified user
     */
    List<StepSession> findByUserProfileUserId(Long userId);

    /**
     * Retrieves all step sessions for a user within a specified time range.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param start the start time of the range (inclusive)
     * @param end the end time of the range (inclusive)
     * @return a list of StepSession entities that fall within the specified time range for the user
     */
    List<StepSession> findByUserProfileUserIdAndSessionStartBetween(Long userId, LocalDateTime start, LocalDateTime end);
}