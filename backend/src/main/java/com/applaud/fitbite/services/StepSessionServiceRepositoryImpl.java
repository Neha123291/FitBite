package com.applaud.fitbite.services;
import com.applaud.fitbite.dto.StepSessionRequestDto;
import com.applaud.fitbite.dto.StepSessionResponseDto;
import com.applaud.fitbite.dto.StepSessionSummaryDto;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.StepSessionRepository;
import com.applaud.fitbite.repository.StepSessionServiceRepository;
import com.applaud.fitbite.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.function.Supplier;

/**
 * Implementation of the StepSessionServiceRepository interface.
 */
@Service
public class StepSessionServiceRepositoryImpl implements StepSessionServiceRepository {
    private static final long DAYS_TO_END_OF_WEEK = 6;

    private final StepSessionRepository stepSessionRepository;
    private final UserProfileRepository userProfileRepository;
    private final StepSessionMapper mapper;
    private final StepSessionSummaryCalculator summaryCalculator;

    /**
     * Constructs a new StepSessionServiceRepositoryImpl with the required dependencies.
     *
     * @param stepSessionRepository the repository for StepSession entities
     * @param userProfileRepository the repository for UserProfile entities
     * @param mapper the mapper for converting between entities and DTOs
     * @param summaryCalculator the calculator for summarizing step session data
     */
    @Autowired
    public StepSessionServiceRepositoryImpl(StepSessionRepository stepSessionRepository,
                                            UserProfileRepository userProfileRepository,
                                            StepSessionMapper mapper,
                                            StepSessionSummaryCalculator summaryCalculator) {
        this.stepSessionRepository = stepSessionRepository;
        this.userProfileRepository = userProfileRepository;
        this.mapper = mapper;
        this.summaryCalculator = summaryCalculator;
    }

    /**
     * Saves a new step session based on the provided request data.
     *
     * @param requestDto the DTO containing the step session data to save
     * @return the saved step session as a response DTO
     * @throws IllegalArgumentException if the session end time is before the start time or if the user is not found
     */
    @Override
    @Transactional
    public StepSessionResponseDto saveStepSession(StepSessionRequestDto requestDto) {
        if (requestDto.getSessionEnd() != null && requestDto.getSessionEnd().isBefore(requestDto.getSessionStart())) {
            throw new IllegalArgumentException("Session end cannot be before session start");
        }

        Long userId = requestDto.getUserId();
        UserProfile userProfile = userProfileRepository
                .findById(userId)
                .orElseThrow(userNotFound(userId));

        StepSession session = mapper.toEntity(requestDto, userProfile);
        StepSession savedSession = stepSessionRepository.save(session);
        return mapper.toResponseDto(savedSession);
    }

    private Supplier<IllegalArgumentException> userNotFound(Long userId) {
        return () -> new IllegalArgumentException("User not found with ID: " + userId);
    }
    /**
     * Retrieves all step sessions for a given user.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @return a list of step session response DTOs for the user
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public List<StepSessionResponseDto> getStepSessionsByUser(Long userId) {
        validateUserExists(userId);
        List<StepSession> sessions = stepSessionRepository.findByUserProfileUserId(userId);
        return mapper.toResponseDtoList(sessions);
    }

    /**
     * Retrieves step sessions for a given user that occurred today.
     *
     * @param userId the ID of the user whose daily step sessions are to be retrieved
     * @return a list of step session response DTOs for today
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public List<StepSessionResponseDto> getDailyStepSessions(Long userId) {
        validateUserExists(userId);
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        List<StepSession> sessions = findSessionsBetween(userId, startOfDay, endOfDay);
        return mapper.toResponseDtoList(sessions);
    }

    private List<StepSession> findSessionsBetween(Long userId, LocalDateTime start, LocalDateTime end) {
        return stepSessionRepository.findByUserProfileUserIdAndSessionStartBetween(userId, start, end);
    }

    /**
     * Retrieves step sessions for a given user that occurred within the current week.
     *
     * @param userId the ID of the user whose weekly step sessions are to be retrieved
     * @return a list of step session response DTOs for the current week
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public List<StepSessionResponseDto> getWeeklyStepSessions(Long userId) {
        validateUserExists(userId);
        LocalDate currentDate = LocalDate.now();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDate startOfWeekDate = currentDate.with(weekFields.dayOfWeek(), 1);
        LocalDate endOfWeekDate = startOfWeekDate.plusDays(DAYS_TO_END_OF_WEEK);
        LocalDateTime startOfWeek = startOfWeekDate.atStartOfDay();
        LocalDateTime endOfWeek = endOfWeekDate.atTime(LocalTime.MAX);
        List<StepSession> sessions = findSessionsBetween(userId, startOfWeek, endOfWeek);
        return mapper.toResponseDtoList(sessions);
    }

    /**
     * Retrieves a summary of step sessions for a given user for today.
     *
     * @param userId the ID of the user whose daily summary is to be retrieved
     * @return a summary DTO containing aggregated data for today
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public StepSessionSummaryDto getDailySummary(Long userId) {
        validateUserExists(userId);
        LocalDateTime startOfDay = LocalDateTime.MIN;
        LocalDateTime endOfDay = LocalDateTime.MAX;
        List<StepSession> sessions = findSessionsBetween(userId, startOfDay, endOfDay);
        return summaryCalculator.calculateSummary(sessions);
    }

    /**
     * Retrieves a summary of step sessions for a given user for the current week.
     *
     * @param userId the ID of the user whose weekly summary is to be retrieved
     * @return a summary DTO containing aggregated data for the current week
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public StepSessionSummaryDto getWeeklySummary(Long userId) {
        validateUserExists(userId);
        LocalDate currentDate = LocalDate.now();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDate startOfWeekDate = currentDate.with(weekFields.dayOfWeek(), 1);
        LocalDate endOfWeekDate = startOfWeekDate.plusDays(DAYS_TO_END_OF_WEEK);
        LocalDateTime startOfWeek = startOfWeekDate.atStartOfDay();
        LocalDateTime endOfWeek = endOfWeekDate.atTime(LocalTime.MAX);
        List<StepSession> sessions = findSessionsBetween(userId, startOfWeek, endOfWeek);
        return summaryCalculator.calculateSummary(sessions);
    }

    /**
     * Retrieves step sessions for a given user within a specified date range.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of StepSession entities within the specified date range
     * @throws IllegalArgumentException if the user does not exist or if the end date is before the start date
     */
    @Override
    public List<StepSession> getSessionsByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        validateUserExists(userId);
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        return findSessionsBetween(userId, startDate, endDate);
    }

    /**
     * Retrieves a summary of step sessions for a given user within a specified date range.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a summary DTO containing aggregated data for the specified date range
     * @throws IllegalArgumentException if the user does not exist or if the end date is before the start date
     */
    @Override
    public StepSessionSummaryDto getSummaryByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<StepSession> sessions = getSessionsByDateRange(userId, startDate, endDate);
        return summaryCalculator.calculateSummary(sessions);
    }

    /**
     * Retrieves step sessions for a given user on a specific date.
     *
     * @param userId the ID of the user whose step sessions are to be retrieved
     * @param date the date for which step sessions are to be retrieved
     * @return a list of StepSession entities for the specified date
     * @throws IllegalArgumentException if the user does not exist
     */
    @Override
    public List<StepSession> getSessionsByDate(Long userId, LocalDate date) {
        validateUserExists(userId);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return findSessionsBetween(userId, startOfDay, endOfDay);
    }

    /**
     * Validates the existence of a user with the given ID.
     *
     * @param userId the ID of the user to validate
     * @throws IllegalArgumentException if the user does not exist
     */
    private void validateUserExists(Long userId) {
        if (!userProfileRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
    }

    /**
     * Retrieves a summary of step sessions from the start of the week (Monday) to a specified date.
     *
     * @param userId the ID of the user whose summary is to be retrieved
     * @param date the end date up to which the summary is calculated
     * @return a summary DTO containing aggregated data from Monday to the specified date
     * @throws IllegalArgumentException if the user does not exist or if the specified date is in the future
     */
    @Override
    public StepSessionSummaryDto getSummaryFromMondayToDate(Long userId, LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isAfter(today)) {
            throw new IllegalArgumentException("Cannot provide summary for future dates");
        }

        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime startDateTime = monday.atStartOfDay();
        LocalDateTime endDateTime = date.atTime(LocalTime.MAX);

        // Get the summary for this date range
        return getSummaryByDateRange(userId, startDateTime, endDateTime);
    }


    // summary of the particular date
    @Override
    public StepSessionSummaryDto getSummaryByDate(Long userId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return getSummaryByDateRange(userId, startOfDay, endOfDay);
    }

}