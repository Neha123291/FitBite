package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.*;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.repository.StepSessionServiceRepository;
import com.applaud.fitbite.services.JwtService;
import com.applaud.fitbite.services.StepSessionMapper;
import com.applaud.fitbite.services.UserService; // Added import for UserService
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Integration test class for StepSessionController.
@ExtendWith({SpringExtension.class, MockitoExtension.class})
@WebMvcTest(StepSessionController.class)
@WithMockUser(username = "testuser", roles = {"USER"})
public class StepSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StepSessionServiceRepository stepSessionServiceRepository;

    @MockitoBean
    private StepSessionMapper mapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    private static final Long USER_ID = 1L;
    private static final LocalDateTime TEST_START_TIME = LocalDateTime.now();
    private static final LocalDateTime TEST_END_TIME = TEST_START_TIME.plusHours(1);
    private static final int TEST_TOTAL_STEPS = 1000;
    private static final int TEST_DURATION_MINUTES = 60;
    private static final Double TEST_DISTANCE_METERS = 500.0;
    private static final Double TEST_CALORIES_BURNED = 200.0;
    private static final Long TEST_SESSION_ID = 1L;
    private static final String TEST_DATE_STR = "2023-01-01";
    private static final int DAYS_TO_SUBTRACT = 3;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    //  Tests the GET /dsum endpoint for retrieving the daily summary.
    @Test
    void testGetDailySummary() throws Exception {
        StepSessionSummaryDto summary = createSummaryDto();
        when(stepSessionServiceRepository.getDailySummary(USER_ID)).thenReturn(summary);

        ResultActions result = mockMvc.perform(get("/api/steps/" + USER_ID + "/dsum"));
        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));
    }

    //  Tests the POST / endpoint for saving a step session.
    @Test
    void testSaveStepSession() throws Exception {
        StepSessionRequestDto requestDto = createRequestDto();
        StepSessionResponseDto responseDto = createResponseDto();

        when(stepSessionServiceRepository.saveStepSession(any(StepSessionRequestDto.class)))
                .thenReturn(responseDto);

        MockHttpServletRequestBuilder requestBuilder = post("/api/steps");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(requestDto));
        requestBuilder = requestBuilder.with(csrf());

        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.sessionId").value(TEST_SESSION_ID));
        result.andExpect(jsonPath("$.userId").value(USER_ID));

        verify(stepSessionServiceRepository).saveStepSession(any(StepSessionRequestDto.class));
    }

    //  Tests the GET /{userId} endpoint for retrieving all step sessions by user.
    @Test
    void testGetStepSessionsByUser() throws Exception {
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(stepSessionServiceRepository.getStepSessionsByUser(USER_ID))
                .thenReturn(dtos);

        MockHttpServletRequestBuilder requestBuilder = get("/api/steps/" + USER_ID);
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$[0].sessionId").value(TEST_SESSION_ID));
    }

    //  Tests the POST /date endpoint with a valid date.
    @Test
    void testGetSessionsByDateSuccess() throws Exception {
        // Arrange
        LocalDate date = LocalDate.parse(TEST_DATE_STR);
        DateDto dateDto = new DateDto();
        dateDto.setDate(TEST_DATE_STR);
        List<StepSession> sessions = List.of(createStepSession());
        List<StepSessionResponseDto> responseDtos = List.of(createResponseDto());

        when(stepSessionServiceRepository.getSessionsByDate(USER_ID, date))
                .thenReturn(sessions);
        when(mapper.toResponseDtoList(sessions))
                .thenReturn(responseDtos);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/date");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$[0].sessionId").value(TEST_SESSION_ID));
        result.andExpect(jsonPath("$[0].totalSteps").value(TEST_TOTAL_STEPS));

        verify(stepSessionServiceRepository).getSessionsByDate(USER_ID, date);
        verify(mapper).toResponseDtoList(sessions);
    }

    //  Tests the POST /date endpoint with an invalid date format.
    @Test
    void testGetSessionsByDateInvalidDateFormat() throws Exception {
        // Arrange
        DateDto dateDto = new DateDto();
        dateDto.setDate("invalid-date");

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/date");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);
        result.andExpect(status().isBadRequest());

        verify(stepSessionServiceRepository, never()).getSessionsByDate(anyLong(), any(LocalDate.class));
    }


    //  Tests the POST /wsumtd endpoint with a past date.
    @Test
    void testGetWeeklySumToDatePastDate() throws Exception {
        // Arrange
        LocalDate pastDate = LocalDate.now().minusDays(DAYS_TO_SUBTRACT);
        DateDto dateDto = new DateDto();
        dateDto.setDate(pastDate.toString());
        StepSessionSummaryDto summary = createSummaryDto();

        when(stepSessionServiceRepository.getSummaryFromMondayToDate(USER_ID, pastDate))
                .thenReturn(summary);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/wsumtd");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));

        verify(stepSessionServiceRepository).getSummaryFromMondayToDate(USER_ID, pastDate);
    }


    //  Tests the POST /wsumtd endpoint with a past Monday.
    @Test
    void testGetWeeklySumToDatePastMonday() throws Exception {
        // Arrange
        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (monday.equals(LocalDate.now())) {
            monday = monday.minusWeeks(1); // Ensure it's a past Monday
        }

        DateDto dateDto = new DateDto();
        dateDto.setDate(monday.toString());
        StepSessionSummaryDto summary = createSummaryDto();

        when(stepSessionServiceRepository.getSummaryFromMondayToDate(USER_ID, monday))
                .thenReturn(summary);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/wsumtd");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));

        verify(stepSessionServiceRepository).getSummaryFromMondayToDate(USER_ID, monday);
    }

    //  Tests the POST /wsumtd endpoint with today's date.
    @Test
    void testGetWeeklySumToDateToday() throws Exception {
        // Arrange
        LocalDate today = LocalDate.now();
        DateDto dateDto = new DateDto();
        dateDto.setDate(today.toString());
        StepSessionSummaryDto summary = createSummaryDto();

        when(stepSessionServiceRepository.getSummaryFromMondayToDate(USER_ID, today))
                .thenReturn(summary);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/wsumtd");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));

        verify(stepSessionServiceRepository).getSummaryFromMondayToDate(USER_ID, today);
    }

    //  Tests the POST /wsumtd endpoint with a future date.
    @Test
    void testGetWeeklySumToDateFutureDate() throws Exception {
        // Arrange
        LocalDate futureDate = LocalDate.now().plusDays(1);
        DateDto dateDto = new DateDto();
        dateDto.setDate(futureDate.toString());

        IllegalArgumentException exception =
                new IllegalArgumentException("Cannot provide summary for future dates");

        when(stepSessionServiceRepository.getSummaryFromMondayToDate(USER_ID, futureDate))
                .thenThrow(exception);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/wsumtd");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);
        result.andExpect(status().isBadRequest());

        verify(stepSessionServiceRepository).getSummaryFromMondayToDate(USER_ID, futureDate);
    }


    //  Tests the POST /wsumtd endpoint with an invalid date format.
    @Test
    void testGetWeeklySumToDateInvalidDateFormat() throws Exception {
        // Arrange
        DateDto dateDto = new DateDto();
        dateDto.setDate("invalid-date");

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/wsumtd");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);
        result.andExpect(status().isBadRequest());

        verify(stepSessionServiceRepository, never())
                .getSummaryFromMondayToDate(anyLong(), any(LocalDate.class));
    }

    // Test the GET /daily endpoint
    @Test
    void testGetDailyStepSessions() throws Exception {
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(stepSessionServiceRepository.getDailyStepSessions(USER_ID))
                .thenReturn(dtos);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = get("/api/steps/" + USER_ID + "/daily");

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$[0].sessionId").value(TEST_SESSION_ID));
        result.andExpect(jsonPath("$[0].totalSteps").value(TEST_TOTAL_STEPS));
    }

    // Test the GET /weekly endpoint
    @Test
    void testGetWeeklyStepSessions() throws Exception {
        List<StepSessionResponseDto> dtos = List.of(createResponseDto());

        when(stepSessionServiceRepository.getWeeklyStepSessions(USER_ID))
                .thenReturn(dtos);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = get("/api/steps/" + USER_ID + "/weekly");

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$[0].sessionId").value(TEST_SESSION_ID));
        result.andExpect(jsonPath("$[0].totalSteps").value(TEST_TOTAL_STEPS));
    }

    // Test the GET /wsum endpoint for retrieving the weekly sum.
    @Test
    void testGetWeeklySummary() throws Exception {
        StepSessionSummaryDto summary = createSummaryDto();

        when(stepSessionServiceRepository.getWeeklySummary(USER_ID))
                .thenReturn(summary);

        // Build request
        MockHttpServletRequestBuilder requestBuilder = get("/api/steps/" + USER_ID + "/wsum");

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));
        result.andExpect(jsonPath("$.totalDistanceMeters").value(TEST_DISTANCE_METERS));
    }

    // Test the POST /range endpoint for retrieving sessions by date range.
    @Test
    void testGetSessionsByDateRange() throws Exception {
        DateRangeDto dateRangeDto = createDateRangeDto();
        List<StepSession> sessions = List.of(createStepSession());
        List<StepSessionResponseDto> responseDtos = List.of(createResponseDto());

        Long userId = USER_ID;
        LocalDateTime startDate = dateRangeDto.getStartDate();
        LocalDateTime endDate = dateRangeDto.getEndDate();

        when(stepSessionServiceRepository.getSessionsByDateRange(eq(userId), eq(startDate), eq(endDate)))
                .thenReturn(sessions);

        when(mapper.toResponseDtoList(sessions))
                .thenReturn(responseDtos);

        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + userId + "/range");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateRangeDto));
        requestBuilder = requestBuilder.with(csrf());

        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$[0].sessionId").value(TEST_SESSION_ID));
        result.andExpect(jsonPath("$[0].totalSteps").value(TEST_TOTAL_STEPS));
    }

    // Test the POST /srange endpoint for retrieving sum by date range.
    @Test
    void testGetSummaryByDateRange() throws Exception {
        // Arrange
        DateRangeDto rangeDto = createDateRangeDto();
        StepSessionSummaryDto summary = createSummaryDto();
        LocalDateTime start = rangeDto.getStartDate();
        LocalDateTime end = rangeDto.getEndDate();
        String path = "/api/steps/" + USER_ID + "/srange";
        String jsonContent = asJsonString(rangeDto);

        // Mock setup
        when(stepSessionServiceRepository
                .getSummaryByDateRange(eq(USER_ID), eq(start), eq(end)))
                .thenReturn(summary);

        // Build request components
        MockHttpServletRequestBuilder request = post(path);
        request.contentType(MediaType.APPLICATION_JSON);
        request.content(jsonContent);
        request.with(csrf());

        // Execute and verify
        ResultActions result = mockMvc.perform(request);
        result.andExpect(status().isOk());

        result.andExpect(
                jsonPath("$.totalSteps")
                        .value(TEST_TOTAL_STEPS));

        result.andExpect(
                jsonPath("$.totalDistanceMeters")
                        .value(TEST_DISTANCE_METERS));
    }

    // Test the POST /pdsum endpoint with a valid date for retrieving sum by date.
    @Test
    void testGetSummaryByDateSuccess() throws Exception {
        DateDto dateDto = new DateDto();
        dateDto.setDate(TEST_DATE_STR);
        LocalDate date = LocalDate.parse(TEST_DATE_STR);
        StepSessionSummaryDto summary = createSummaryDto();

        when(stepSessionServiceRepository.getSummaryByDate(USER_ID, date))
                .thenReturn(summary);

        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/pdsum");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        ResultActions result = mockMvc.perform(requestBuilder);

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.totalSteps").value(TEST_TOTAL_STEPS));
        result.andExpect(jsonPath("$.totalDistanceMeters").value(TEST_DISTANCE_METERS));
    }

    // Test the POST /pdsum endpoint with an invalid date format.
    @Test
    void testGetSummaryByDateInvalidDateFormat() throws Exception {
        DateDto dateDto = new DateDto();
        dateDto.setDate("invalid-date");

        // Build request
        MockHttpServletRequestBuilder requestBuilder = post("/api/steps/" + USER_ID + "/pdsum");
        requestBuilder = requestBuilder.contentType(MediaType.APPLICATION_JSON);
        requestBuilder = requestBuilder.content(asJsonString(dateDto));
        requestBuilder = requestBuilder.with(csrf());

        // Perform and assert
        ResultActions result = mockMvc.perform(requestBuilder);
        result.andExpect(status().isBadRequest());

        verify(stepSessionServiceRepository, never())
                .getSummaryByDate(anyLong(), any(LocalDate.class));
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

    private StepSession createStepSession() {
        StepSession session = new StepSession();
        session.setSessionId(TEST_SESSION_ID);
        session.setSessionStart(TEST_START_TIME);
        session.setSessionEnd(TEST_END_TIME);
        session.setTotalSteps(TEST_TOTAL_STEPS);
        session.setDurationMinutes(TEST_DURATION_MINUTES);
        session.setDistanceMeters(TEST_DISTANCE_METERS);
        session.setCaloriesBurned(TEST_CALORIES_BURNED);
        return session;
    }

    private DateRangeDto createDateRangeDto() {
        DateRangeDto dto = new DateRangeDto();
        dto.setStartDate(TEST_START_TIME);
        dto.setEndDate(TEST_END_TIME);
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

    private String asJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}