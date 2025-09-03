package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.Feedback;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.repository.FeedbackRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FeedbackControllerTest {

    private MockMvc mockMvc;

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private FeedbackController feedbackController;

    private Feedback mockFeedback;
    private MenuItem mockMenuItem;
    private User mockUser;

    private static final String TEST_ITEM_ID = "1";
    private static final long TEST_USER_ID = 1L;
    private static final int TEST_RATING = 5;
    private static final String TEST_FEEDBACK_TEXT = "Great food!";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(feedbackController).build();

        mockMenuItem = new MenuItem();
        mockMenuItem.setItemId(TEST_ITEM_ID);

        mockUser = new User();
        mockUser.setId(TEST_USER_ID);

        mockFeedback = new Feedback();
        mockFeedback.setMenuItem(mockMenuItem);
        mockFeedback.setUser(mockUser);
        mockFeedback.setRating(TEST_RATING);
        mockFeedback.setFeedbackText(TEST_FEEDBACK_TEXT);
        mockFeedback.setTimestamp(LocalDateTime.now());
    }

    /** Tests the POST /create endpoint for submitting feedback. */
    @Test
    void testCreateFeedback() throws Exception {
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(mockFeedback);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        String feedbackJson = objectMapper.writeValueAsString(mockFeedback);
        String endpoint = "/api/feedback/create";
        MediaType contentType = MediaType.APPLICATION_JSON;
        MockHttpServletRequestBuilder request = post(endpoint)
                .contentType(contentType)
                .content(feedbackJson);
        ResultActions result = mockMvc.perform(request);
        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.feedbackText").value(TEST_FEEDBACK_TEXT));
        result.andExpect(jsonPath("$.rating").value(TEST_RATING));

        verify(feedbackRepository, times(1)).save(any(Feedback.class));
    }

    /** Tests the GET /getMenuItem/{itemId} endpoint to fetch feedback for a menu item.*/
    @Test
    void testGetFeedbackForMenuItem() throws Exception {
        when(feedbackRepository.findByMenuItem_ItemId(TEST_ITEM_ID))
                .thenReturn(List.of(mockFeedback));

        MockHttpServletRequestBuilder request =
                get("/api/feedback/getMenuItem/" + TEST_ITEM_ID);
        ResultActions result = mockMvc.perform(request);
        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$", hasSize(1)));
        result.andExpect(jsonPath("$[0].feedbackText").value(TEST_FEEDBACK_TEXT));
        result.andExpect(jsonPath("$[0].rating").value(TEST_RATING));

        verify(feedbackRepository, times(1)).findByMenuItem_ItemId(TEST_ITEM_ID);
    }
}