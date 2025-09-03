package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.StepSessionRequestDto;
import com.applaud.fitbite.dto.StepSessionResponseDto;
import com.applaud.fitbite.dto.StepSessionSummaryDto;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.StepSessionRepository;
import com.applaud.fitbite.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

//Unit test class for StepSessionServiceRepositoryImpl.
public class StepSessionServiceRepositoryImplTest {

    @Mock
    private StepSessionRepository stepSessionRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private StepSessionMapper mapper;

    @Mock
    private StepSessionSummaryCalculator summaryCalculator;

    @InjectMocks
    private StepSessionServiceRepositoryImpl service;

    private static final Long USER_ID = 1L;
    private static final LocalDateTime TEST_START_TIME = LocalDateTime.now();
    private static final LocalDateTime TEST_END_TIME = TEST_START_TIME.plusHours(1);
    private static final int TEST_TOTAL_STEPS = 1000;
    private static final int TEST_DURATION_MINUTES = 60;
    private static final Double TEST_DISTANCE_METERS = 500.0;
    private static final Double TEST_CALORIES_BURNED = 200.0;
    private static final Long TEST_SESSION_ID = 1L;
    private static final int LAST_HOUR_OF_DAY = 23;
    private static final int LAST_MINUTE_OF_DAY = 59;
    private static final int LAST_SECOND_OF_DAY = 59;
    private static final int LAST_NANOSECOND_OF_DAY = 999999999;
    private static final int DAYS_6 = 6;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    //  Tests the saveStepSession method with valid input.
    @Test
    void testSaveStepSession() {
        // Arrange
        StepSessionRequestDto requestDto = createRequestDto();
        UserProfile userProfile = createUserProfile();
        StepSession session = createStepSession();
        StepSessionResponseDto responseDto = createResponseDto();

        when(userProfileRepository.findById(USER_ID)).thenReturn(Optional.of(userProfile));
        when(mapper.toEntity(requestDto, userProfile)).thenReturn(session);
        when(stepSessionRepository.save(session)).thenReturn(session);
        when(mapper.toResponseDto(session)).thenReturn(responseDto);

        // Act
        StepSessionResponseDto result = service.saveStepSession(requestDto);

        // Assert
        assertEquals(responseDto, result);
        verify(userProfileRepository).findById(USER_ID);
        verify(mapper).toEntity(requestDto, userProfile);
        verify(stepSessionRepository).save(session);
        verify(mapper).toResponseDto(session);
    }

    //  Tests the saveStepSession method with invalid dates (end before start).
    @Test
    void testSaveStepSessionInvalidDates() {
        // Arrange
        StepSessionRequestDto requestDto = createRequestDto();
        requestDto.setSessionEnd(TEST_START_TIME.minusHours(1));

        // Act & Assert
        Executable action = () -> service.saveStepSession(requestDto);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);

        assertEquals("Session end cannot be before session start", exception.getMessage());
    }

    //  Tests the getStepSessionsByUser method with a valid user.
    @Test
    void testGetStepSessionsByUser() {
        // Arrange
        List<StepSession> sessions = List.of(createStepSession());
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);
        when(stepSessionRepository.findByUserProfileUserId(USER_ID)).thenReturn(sessions);
        when(mapper.toResponseDtoList(sessions)).thenReturn(dtos);

        // Act
        List<StepSessionResponseDto> result = service.getStepSessionsByUser(USER_ID);

        // Assert
        assertEquals(dtos, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository).findByUserProfileUserId(USER_ID);
        verify(mapper).toResponseDtoList(sessions);
    }

    //  Tests the getStepSessionsByUser method with a non-existent user.
    @Test
    void testGetStepSessionsByUserNotFound() {
        // Arrange
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);

        // Act & Assert
        Executable action = () -> service.getStepSessionsByUser(USER_ID);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);

        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());
    }

    //  Tests the getDailyStepSessions method.
    @Test
    void testGetDailyStepSessions() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = now.withHour(LAST_HOUR_OF_DAY);
        endOfDay = endOfDay.withMinute(LAST_MINUTE_OF_DAY);
        endOfDay = endOfDay.withSecond(LAST_SECOND_OF_DAY);
        endOfDay = endOfDay.withNano(LAST_NANOSECOND_OF_DAY);
        List<StepSession> sessions = List.of(createStepSession());
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);
        var repoCall=stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startOfDay,endOfDay);
        when(repoCall).thenReturn(sessions);

        when(mapper.toResponseDtoList(sessions)).thenReturn(dtos);

        // Act
        List<StepSessionResponseDto> result = service.getDailyStepSessions(USER_ID);

        // Assert
        assertEquals(dtos, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository).findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startOfDay, endOfDay
        );
    }

    //  Tests the getSessionsByDateRange method with valid input.
    @Test
    void testGetSessionsByDateRange() {
        // Arrange
        LocalDateTime startDate = TEST_START_TIME;
        LocalDateTime endDate = TEST_END_TIME;
        List<StepSession> sessions = List.of(createStepSession());

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);
        var repoCall = stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startDate, endDate);
        when(repoCall).thenReturn(sessions);

        // Act
        List<StepSession> result = service.getSessionsByDateRange(USER_ID, startDate, endDate);

        // Assert
        assertEquals(sessions, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository).findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startDate, endDate
        );
    }

    //  Tests the getSessionsByDateRange method with invalid dates (end before start).
    @Test
    void testGetSessionsByDateRangeInvalidDates() {
        // Arrange
        LocalDateTime startDate = TEST_END_TIME;
        LocalDateTime endDate = TEST_START_TIME;

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);

        // Extracting the lambda expression into a variable
        Executable action = () -> service.getSessionsByDateRange(USER_ID, startDate, endDate);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("End date cannot be before start date", exception.getMessage());
    }

    //  Tests the getSummaryByDateRange method.
    @Test
    void testGetSummaryByDateRange() {
        // Arrange
        LocalDateTime startDate = TEST_START_TIME;
        LocalDateTime endDate = TEST_END_TIME;
        List<StepSession> sessions = List.of(createStepSession());
        StepSessionSummaryDto summary = createSummaryDto();

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);

        var repoCall = stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startDate, endDate);
        when(repoCall).thenReturn(sessions);

        when(summaryCalculator.calculateSummary(sessions)).thenReturn(summary);

        // Act
        StepSessionSummaryDto result = service.getSummaryByDateRange(USER_ID, startDate, endDate);

        // Assert
        assertEquals(summary, result);
        verify(summaryCalculator).calculateSummary(sessions);
    }

    //  Tests the getSessionsByDate method.
    @Test
    void testGetSessionsByDate() {
        // Arrange
        LocalDate date = LocalDate.now();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LAST_HOUR_OF_DAY, LAST_MINUTE_OF_DAY, LAST_SECOND_OF_DAY, LAST_NANOSECOND_OF_DAY);
        List<StepSession> sessions = List.of(createStepSession());

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);

        var repoCall=stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startOfDay,endOfDay);
        when(repoCall).thenReturn(sessions);

        // Act
        List<StepSession> result = service.getSessionsByDate(USER_ID, date);

        // Assert
        assertEquals(sessions, result);
        verify(stepSessionRepository).findByUserProfileUserIdAndSessionStartBetween(USER_ID, startOfDay, endOfDay);
    }

    @Test
    void testGetSummaryByDateUserNotFound() {
        // Arrange
        LocalDate date = LocalDate.now();
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);

        Executable action = () -> service.getSummaryByDate(USER_ID, date);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());

        verify(userProfileRepository).existsById(USER_ID);
    }

    // getWeeklyStepSessions method with a valid user
    @Test
    void testGetWeeklyStepSessions() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDateTime startOfWeek = now.with(weekFields.dayOfWeek(), 1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfWeek = startOfWeek.plusDays(DAYS_6);
        endOfWeek = endOfWeek.withHour(LAST_HOUR_OF_DAY);
        endOfWeek = endOfWeek.withMinute(LAST_MINUTE_OF_DAY);
        endOfWeek = endOfWeek.withSecond(LAST_SECOND_OF_DAY);
        endOfWeek = endOfWeek.withNano(LAST_NANOSECOND_OF_DAY);
        List<StepSession> sessions = List.of(createStepSession());
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);

        var repoCall = stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID, startOfWeek, endOfWeek);
        when(repoCall).thenReturn(sessions);

        when(mapper.toResponseDtoList(sessions)).thenReturn(dtos);

        // Act
        List<StepSessionResponseDto> result = service.getWeeklyStepSessions(USER_ID);

        // Assert
        assertEquals(dtos, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository).findByUserProfileUserIdAndSessionStartBetween(USER_ID, startOfWeek, endOfWeek);
        verify(mapper).toResponseDtoList(sessions);
    }

    // getWeeklyStepSessions method with a non-existent user
    @Test
    void testGetWeeklyStepSessionsUserNotFound() {
        // Arrange
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);

        Executable action = () -> service.getWeeklyStepSessions(USER_ID);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());

        verify(userProfileRepository).existsById(USER_ID);
    }

    // getDailySummary method with a valid user
    @Test
    void testGetDailySummary() {
        // Arrange
        List<StepSession> sessions = List.of(createStepSession());
        StepSessionSummaryDto summary = createSummaryDto();

        LocalDateTime minDate = LocalDateTime.MIN;
        LocalDateTime maxDate = LocalDateTime.MAX;

        when(userProfileRepository.existsById(USER_ID))
                .thenReturn(true);

        var query = stepSessionRepository
                .findByUserProfileUserIdAndSessionStartBetween(
                        USER_ID, minDate, maxDate);
        when(query).thenReturn(sessions);

        when(summaryCalculator.calculateSummary(sessions))
                .thenReturn(summary);

        // Act
        StepSessionSummaryDto result =
                service.getDailySummary(USER_ID);

        // Assert
        assertEquals(summary, result);

        verify(userProfileRepository)
                .existsById(USER_ID);
        verify(stepSessionRepository)
                .findByUserProfileUserIdAndSessionStartBetween(
                        USER_ID, minDate, maxDate);
        verify(summaryCalculator)
                .calculateSummary(sessions);
    }

    // getDailySummary method with a non-existent user
    @Test
    void testGetDailySummaryUserNotFound() {
        // Arrange
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);

        Executable action = () -> service.getDailySummary(USER_ID);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());

        verify(userProfileRepository).existsById(USER_ID);
    }

    // getWeeklySummary method with a valid user
    @Test
    void testGetWeeklySummary() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDateTime startOfWeek = now.with(weekFields.dayOfWeek(), 1)
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfWeek = startOfWeek.plusDays(DAYS_6);
        endOfWeek = endOfWeek.withHour(LAST_HOUR_OF_DAY);
        endOfWeek = endOfWeek.withMinute(LAST_MINUTE_OF_DAY);
        endOfWeek = endOfWeek.withSecond(LAST_SECOND_OF_DAY);
        endOfWeek = endOfWeek.withNano(LAST_NANOSECOND_OF_DAY);
        List<StepSession> sessions = List.of(createStepSession());
        StepSessionSummaryDto summary = createSummaryDto();

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);

        var repoCall=stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(
                USER_ID,startOfWeek,endOfWeek);
        when(repoCall).thenReturn(sessions);

        when(summaryCalculator.calculateSummary(sessions)).thenReturn(summary);

        // Act
        StepSessionSummaryDto result = service.getWeeklySummary(USER_ID);

        // Assert
        assertEquals(summary, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository)
                .findByUserProfileUserIdAndSessionStartBetween(USER_ID, startOfWeek, endOfWeek);
        verify(summaryCalculator).calculateSummary(sessions);
    }

    // getWeeklySummary method with a non-existent user
    @Test
    void testGetWeeklySummaryUserNotFound() {
        // Arrange
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);

        Executable action = () -> service.getWeeklySummary(USER_ID);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());

        verify(userProfileRepository).existsById(USER_ID);
    }


    // Tests the getSummaryFromMondayToDate method with a valid date
    @Test
    void testGetSummaryFromMondayToDate() {
        // Arrange
        LocalDate date = LocalDate.now();
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime startDateTime = monday.atStartOfDay();
        LocalDateTime endDateTime = date.atTime(LAST_HOUR_OF_DAY, LAST_MINUTE_OF_DAY, LAST_SECOND_OF_DAY, LAST_NANOSECOND_OF_DAY);
        List<StepSession> sessions = List.of(createStepSession());
        StepSessionSummaryDto summary = createSummaryDto();

        when(userProfileRepository.existsById(USER_ID)).thenReturn(true);
        var repoCall = stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(USER_ID,startDateTime,endDateTime);
        when(repoCall).thenReturn(sessions);

        when(summaryCalculator.calculateSummary(sessions)).thenReturn(summary);

        // Act
        StepSessionSummaryDto result = service.getSummaryFromMondayToDate(USER_ID, date);

        // Assert
        assertEquals(summary, result);
        verify(userProfileRepository).existsById(USER_ID);
        verify(stepSessionRepository)
                .findByUserProfileUserIdAndSessionStartBetween(USER_ID, startDateTime, endDateTime);
        verify(summaryCalculator).calculateSummary(sessions);
    }

    // Tests the getSummaryFromMondayToDate method with a future date
    @Test
    void testGetSummaryFromMondayToDateFutureDate() {
        // Arrange
        LocalDate futureDate = LocalDate.now().plusDays(1);

        Executable action = () -> service.getSummaryFromMondayToDate(USER_ID, futureDate);
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("Cannot provide summary for future dates", exception.getMessage());
    }

    // Tests the getSummaryFromMondayToDate method with a non-existent user
    @Test
    void testGetSummaryFromMondayToDateUserNotFound() {
        // Arrange
        LocalDate date = LocalDate.now();
        when(userProfileRepository.existsById(USER_ID)).thenReturn(false);
        Executable action = () -> service.getSummaryFromMondayToDate(USER_ID, date);
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals("User not found with ID: " + USER_ID, exception.getMessage());
        verify(userProfileRepository).existsById(USER_ID);
    }

    private StepSessionRequestDto createRequestDto() {
        StepSessionRequestDto dto = new StepSessionRequestDto();
        dto.setUserId(USER_ID);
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
        userProfile.setUserId(USER_ID);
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

    private StepSessionResponseDto createResponseDto() {
        StepSessionResponseDto dto = new StepSessionResponseDto();
        dto.setSessionId(TEST_SESSION_ID);
        dto.setUserId(USER_ID);
        dto.setSessionStart(TEST_START_TIME);
        dto.setSessionEnd(TEST_END_TIME);
        dto.setTotalSteps(TEST_TOTAL_STEPS);
        dto.setDurationMinutes(TEST_DURATION_MINUTES);
        dto.setDistanceMeters(TEST_DISTANCE_METERS);
        dto.setCaloriesBurned(TEST_CALORIES_BURNED);
        return dto;
    }

    private StepSessionSummaryDto createSummaryDto() {
        StepSessionSummaryDto summary = new StepSessionSummaryDto();
        summary.setTotalSteps(TEST_TOTAL_STEPS);
        summary.setTotalDurationMinutes(TEST_DURATION_MINUTES);
        summary.setTotalDistanceMeters(TEST_DISTANCE_METERS);
        summary.setTotalCaloriesBurned(TEST_CALORIES_BURNED);
        return summary;
    }
}