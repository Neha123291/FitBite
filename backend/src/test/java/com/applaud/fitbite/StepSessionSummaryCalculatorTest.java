package com.applaud.fitbite;

import com.applaud.fitbite.dto.StepSessionSummaryDto;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.services.StepSessionSummaryCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Unit test class for StepSessionSummaryCalculator.
public class StepSessionSummaryCalculatorTest {

    private StepSessionSummaryCalculator calculator;

    // Constants for session 1
    private static final int TEST_STEPS_1 = 1000;
    private static final int TEST_DURATION_1 = 30;
    private static final Double TEST_DISTANCE_1 = 500.0;
    private static final Double TEST_CALORIES_1 = 100.0;

    // Constants for session 2
    private static final int TEST_STEPS_2 = 2000;
    private static final int TEST_DURATION_2 = 60;
    private static final Double TEST_DISTANCE_2 = 1000.0;
    private static final Double TEST_CALORIES_2 = 200.0;

    // General constants
    private static final int ZERO_INT = 0;
    private static final double ZERO_DOUBLE = 0.0;
    private static final double DELTA = 0.001;

    @BeforeEach
    void setUp() {
        calculator = new StepSessionSummaryCalculator();
    }

    // Tests the calculateSummary method with multiple sessions.
    @Test
    void testCalculateSummaryWithMultipleSessions() {
        // Arrange
        List<StepSession> sessions = List.of(createSession1(), createSession2());

        // Act
        StepSessionSummaryDto summary = calculator.calculateSummary(sessions);

        // Assert
        assertEquals(TEST_STEPS_1 + TEST_STEPS_2, summary.getTotalSteps());
        assertEquals(TEST_DURATION_1 + TEST_DURATION_2, summary.getTotalDurationMinutes());
        assertEquals(TEST_DISTANCE_1 + TEST_DISTANCE_2, summary.getTotalDistanceMeters(), DELTA);
        assertEquals(TEST_CALORIES_1 + TEST_CALORIES_2, summary.getTotalCaloriesBurned(), DELTA);
    }

    // Tests the calculateSummary method with null values in optional fields.
    @Test
    void testCalculateSummaryWithNullValues() {
        // Arrange
        StepSession session = createSession1();
        session.setDistanceMeters(null);
        session.setCaloriesBurned(null);
        List<StepSession> sessions = List.of(session);

        // Act
        StepSessionSummaryDto summary = calculator.calculateSummary(sessions);

        // Assert
        assertEquals(TEST_STEPS_1, summary.getTotalSteps());
        assertEquals(TEST_DURATION_1, summary.getTotalDurationMinutes());
        assertEquals(ZERO_DOUBLE, summary.getTotalDistanceMeters(), DELTA);
        assertEquals(ZERO_DOUBLE, summary.getTotalCaloriesBurned(), DELTA);
    }

    // Tests the calculateSummary method with an empty session list.
    @Test
    void testCalculateSummaryWithEmptyList() {
        // Arrange
        List<StepSession> sessions = Collections.emptyList();

        // Act
        StepSessionSummaryDto summary = calculator.calculateSummary(sessions);

        // Assert
        assertEquals(ZERO_INT, summary.getTotalSteps());
        assertEquals(ZERO_INT, summary.getTotalDurationMinutes());
        assertEquals(ZERO_DOUBLE, summary.getTotalDistanceMeters(), DELTA);
        assertEquals(ZERO_DOUBLE, summary.getTotalCaloriesBurned(), DELTA);
    }

    private StepSession createSession1() {
        StepSession session = new StepSession();
        session.setTotalSteps(TEST_STEPS_1);
        session.setDurationMinutes(TEST_DURATION_1);
        session.setDistanceMeters(TEST_DISTANCE_1);
        session.setCaloriesBurned(TEST_CALORIES_1);
        return session;
    }

    private StepSession createSession2() {
        StepSession session = new StepSession();
        session.setTotalSteps(TEST_STEPS_2);
        session.setDurationMinutes(TEST_DURATION_2);
        session.setDistanceMeters(TEST_DISTANCE_2);
        session.setCaloriesBurned(TEST_CALORIES_2);
        return session;
    }
}
