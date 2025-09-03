package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.StepSessionSummaryDto;
import com.applaud.fitbite.model.StepSession;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Utility class for calculating summaries of step sessions.
 */
@Component
public class StepSessionSummaryCalculator {

    /**
     * Calculates a summary of the provided step sessions.
     *
     * @param sessions the list of StepSession entities to summarize
     * @return a summary DTO containing aggregated data (total steps, duration, distance, and calories)
     */
    public StepSessionSummaryDto calculateSummary(List<StepSession> sessions) {
        StepSessionSummaryDto summary = new StepSessionSummaryDto();
        int totalSteps = 0;
        int totalDurationMinutes = 0;
        double totalDistanceMeters = 0.0;
        double totalCaloriesBurned = 0.0;

        for (StepSession session : sessions) {
            totalSteps += session.getTotalSteps();
            totalDurationMinutes += session.getDurationMinutes();
            totalDistanceMeters += session.getDistanceMeters() != null ? session.getDistanceMeters() : 0.0;
            totalCaloriesBurned += session.getCaloriesBurned() != null ? session.getCaloriesBurned() : 0.0;
        }

        summary.setTotalSteps(totalSteps);
        summary.setTotalDurationMinutes(totalDurationMinutes);
        summary.setTotalDistanceMeters(totalDistanceMeters);
        summary.setTotalCaloriesBurned(totalCaloriesBurned);
        return summary;
    }
}