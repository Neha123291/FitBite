package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.CalorieResponseDTO;
import com.applaud.fitbite.dto.UserCalorieRequestDTO;
import com.applaud.fitbite.services.JwtService;
import com.applaud.fitbite.services.UserCalorieDetailsService;
import com.applaud.fitbite.services.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({SpringExtension.class, MockitoExtension.class})
@WebMvcTest(UserCalorieDetailsController.class)
@WithMockUser(username = "testuser", roles = {"USER"})
class UserCalorieDetailsControllerTest {

    private static final int STATUS_OK = 200;
    private static final int STATUS_BAD_REQUEST = 400;
    private static final long TEST_USER_ID = 1L;
    private static final int START_YEAR = 2024;
    private static final int START_MONTH = 3;
    private static final int START_DAY = 1;
    private static final int END_DAY = 10;
    private static final int MOCK_TOTAL_CALORIES = 2000;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserCalorieDetailsService service;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @InjectMocks
    private UserCalorieDetailsController controller;

    private UserCalorieRequestDTO validRequest;
    private CalorieResponseDTO mockResponse;

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        validRequest = new UserCalorieRequestDTO();
        validRequest.setUserId(TEST_USER_ID);
        validRequest.setStartDate(LocalDate.of(START_YEAR, START_MONTH, START_DAY));
        validRequest.setEndDate(LocalDate.of(START_YEAR, START_MONTH, END_DAY));

        mockResponse = new CalorieResponseDTO();
        mockResponse.setTotalCalories(MOCK_TOTAL_CALORIES);
    }

    /** Unit Test: Should return 200 OK with total calories when given a valid request */
    @Test
    void getTotalCalories_ValidRequest_ShouldReturnOkResponse() throws Exception {
        Long userId = TEST_USER_ID;
        LocalDate startDate = validRequest.getStartDate();
        LocalDate endDate = validRequest.getEndDate();

        when(service.getTotalCalories(userId, startDate, endDate))
                .thenReturn(mockResponse);

        String requestJson = mapper.writeValueAsString(validRequest);

        var requestBuilder = post("/api/calories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        var resultActions = mockMvc.perform(requestBuilder);

        resultActions.andExpect(status().isOk());
        resultActions.andExpect(jsonPath("$.totalCalories").value(MOCK_TOTAL_CALORIES));

        verify(service).getTotalCalories(userId, startDate, endDate);
    }
    /** Unit Test: Should return 400 Bad Request when the request is null */
    @Test
    void getTotalCalories_NullRequest_ShouldReturnBadRequest() {
        ResponseEntity<CalorieResponseDTO> response = controller.getTotalCalories(null);

        assertEquals(STATUS_BAD_REQUEST, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(service, never()).getTotalCalories(any(), any(), any());
    }


    /** Unit Test: Should return 400 Bad Request when start date is missing */
    @Test
    void getTotalCalories_MissingStartDate_ShouldReturnBadRequest() {
        validRequest.setStartDate(null);
        ResponseEntity<CalorieResponseDTO> response = controller.getTotalCalories(validRequest);

        assertEquals(STATUS_BAD_REQUEST, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(service, never()).getTotalCalories(any(), any(), any());
    }

    /** Unit Test: Should return 400 Bad Request when end date is missing */
    @Test
    void getTotalCalories_MissingEndDate_ShouldReturnBadRequest() {
        validRequest.setEndDate(null);
        ResponseEntity<CalorieResponseDTO> response = controller.getTotalCalories(validRequest);

        assertEquals(STATUS_BAD_REQUEST, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(service, never()).getTotalCalories(any(), any(), any());
    }

    /** Integration Test: Should return 200 OK and correct response for valid request */
    @Test
    void getTotalCalories_ValidRequest_API_ShouldReturnOk() throws Exception {
        Long userId = TEST_USER_ID;
        LocalDate startDate = validRequest.getStartDate();
        LocalDate endDate = validRequest.getEndDate();

        when(service.getTotalCalories(userId, startDate, endDate))
                .thenReturn(mockResponse);

        String requestJson = mapper.writeValueAsString(validRequest);

        var request = post("/api/calories")
                .with(csrf())
                .contentType("application/json")
                .content(requestJson);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCalories").value(MOCK_TOTAL_CALORIES));
    }

    /** Integration Test: Should return 400 Bad Request when request body is empty */
    @Test
    void getTotalCalories_EmptyRequest_API_ShouldReturnBadRequest() throws Exception {
        String emptyJson = "{}";

        var request = post("/api/calories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(emptyJson);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());

        verify(service, never()).getTotalCalories(any(), any(), any());
    }

    /** Integration Test: Should return 400 Bad Request when request is null */
    @Test
    void getTotalCalories_NullRequest_API_ShouldReturnBadRequest() throws Exception {
        var request = post("/api/calories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());

        verify(service, never()).getTotalCalories(any(), any(), any());
    }
}