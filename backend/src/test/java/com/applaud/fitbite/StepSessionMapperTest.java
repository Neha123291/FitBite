package com.applaud.fitbite;

import com.applaud.fitbite.dto.StepSessionRequestDto;
import com.applaud.fitbite.dto.StepSessionResponseDto;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.services.StepSessionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test class for StepSessionMapper.
 */
public class StepSessionMapperTest {

    private StepSessionMapper mapper;
    private static final Long TEST_USER_ID = 1L;
    private static final LocalDateTime TEST_START_TIME = LocalDateTime.now();
    private static final LocalDateTime TEST_END_TIME = TEST_START_TIME.plusHours(1);
    private static final int TEST_TOTAL_STEPS = 1000;
    private static final int TEST_DURATION_MINUTES = 60;
    private static final Double TEST_DISTANCE_METERS = 500.0;
    private static final Double TEST_CALORIES_BURNED = 200.0;
    private static final Long TEST_SESSION_ID = 1L;

    @BeforeEach
    void setUp() {
        mapper = new StepSessionMapper();
    }

//  Tests the conversion from StepSessionRequestDto to StepSession entity.
    @Test
    void testToEntity() {
        // Arrange
        StepSessionRequestDto requestDto = createRequestDto();
        UserProfile userProfile = createUserProfile();

        // Act
        StepSession session = mapper.toEntity(requestDto, userProfile);

        // Assert
        assertEquals(userProfile, session.getUserProfile());
        assertEquals(TEST_START_TIME, session.getSessionStart());
        assertEquals(TEST_END_TIME, session.getSessionEnd());
        assertEquals(TEST_TOTAL_STEPS, session.getTotalSteps());
        assertEquals(TEST_DURATION_MINUTES, session.getDurationMinutes());
        assertEquals(TEST_DISTANCE_METERS, session.getDistanceMeters());
        assertEquals(TEST_CALORIES_BURNED, session.getCaloriesBurned());
    }

//   Tests the conversion from StepSessionRequestDto to StepSession entity.
    @Test
    void testToEntityWithNullOptionalFields() {
        // Arrange
        StepSessionRequestDto requestDto = createRequestDto();
        requestDto.setDistanceMeters(null);
        requestDto.setCaloriesBurned(null);
        UserProfile userProfile = createUserProfile();

        // Act
        StepSession session = mapper.toEntity(requestDto, userProfile);

        // Assert
        assertEquals(0.0, session.getDistanceMeters());
        assertEquals(0.0, session.getCaloriesBurned());
    }

//   Tests the conversion from StepSession entity to StepSessionResponseDto.
    @Test
    void testToResponseDto() {
        // Arrange
        StepSession session = createStepSession();

        // Act
        StepSessionResponseDto responseDto = mapper.toResponseDto(session);

        // Assert
        assertEquals(TEST_SESSION_ID, responseDto.getSessionId());
        assertEquals(TEST_USER_ID, responseDto.getUserId());
        assertEquals(TEST_START_TIME, responseDto.getSessionStart());
        assertEquals(TEST_END_TIME, responseDto.getSessionEnd());
        assertEquals(TEST_TOTAL_STEPS, responseDto.getTotalSteps());
        assertEquals(TEST_DURATION_MINUTES, responseDto.getDurationMinutes());
        assertEquals(TEST_DISTANCE_METERS, responseDto.getDistanceMeters());
        assertEquals(TEST_CALORIES_BURNED, responseDto.getCaloriesBurned());
    }

//  Tests the conversion from a list of StepSession entities to a list of StepSessionResponseDto.
    @Test
    void testToResponseDtoList() {
        // Arrange
        List<StepSession> sessions = List.of(createStepSession());

        // Act
        List<StepSessionResponseDto> dtos = mapper.toResponseDtoList(sessions);

        // Assert
        assertEquals(1, dtos.size());
        StepSessionResponseDto dto = dtos.get(0);
        assertEquals(TEST_SESSION_ID, dto.getSessionId());
        assertEquals(TEST_USER_ID, dto.getUserId());
    }

    private StepSessionRequestDto createRequestDto() {
        StepSessionRequestDto dto = new StepSessionRequestDto();
        dto.setUserId(TEST_USER_ID);
        dto.setSessionStart(TEST_START_TIME);
        dto.setSessionEnd(TEST_END_TIME);
        dto.setTotalSteps(TEST_TOTAL_STEPS);
        dto.setDurationMinutes(TEST_DURATION_MINUTES);
        dto.setDistanceMeters(TEST_DISTANCE_METERS);
        dto.setCaloriesBurned(TEST_CALORIES_BURNED);
        return dto;
    }

    private UserProfile createUserProfile() {
        UserProfile userProfile = new UserProfile();
        userProfile.setUserId(TEST_USER_ID);
        return userProfile;
    }

    private StepSession createStepSession() {
        StepSession session = new StepSession();
        session.setSessionId(TEST_SESSION_ID);
        session.setUserProfile(createUserProfile());
        session.setSessionStart(TEST_START_TIME);
        session.setSessionEnd(TEST_END_TIME);
        session.setTotalSteps(TEST_TOTAL_STEPS);
        session.setDurationMinutes(TEST_DURATION_MINUTES);
        session.setDistanceMeters(TEST_DISTANCE_METERS);
        session.setCaloriesBurned(TEST_CALORIES_BURNED);
        return session;
    }
}