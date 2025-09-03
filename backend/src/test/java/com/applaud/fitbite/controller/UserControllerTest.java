package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.User;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.services.AuthService;
import com.applaud.fitbite.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    private User mockUser;
    private static final int HTTP_Response_Ok = 200;

    @BeforeEach
    void setUp() {
        mockUser = createMockUser();
    }

    private User createMockUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("neha");
        user.setEmail("neha@example.com");
        return user;
    }

    /** Test: Should return authenticated user from security context */
    @Test
    void authenticatedUser_ShouldReturnCurrentUser() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        ResponseEntity<User> response = userController.authenticatedUser();

        assertEquals(HTTP_Response_Ok, response.getStatusCodeValue());
        assertEquals("neha", response.getBody().getUsername());
        verify(authentication, times(1)).getPrincipal();
    }

    /** Test: Should return all users */
    @Test
    void allUsers_ShouldReturnListOfUsers() {
        List<User> mockUsers = List.of(mockUser);
        when(userService.allUsers()).thenReturn(mockUsers);

        ResponseEntity<GenericResponse> response = userController.allUsers();

        assertEquals(HTTP_Response_Ok, response.getStatusCodeValue());
        assertTrue(response.getBody().isSuccess());
        assertEquals("All users retrieved", response.getBody().getMessage());
        assertEquals(1, ((List<?>) response.getBody().getData()).size());
        verify(userService, times(1)).allUsers();
    }

    /** Test: Should return health status */
    @Test
    void apiHealth_ShouldReturnHealthyStatus() {
        ResponseEntity<String> response = userController.apiHealth();

        assertEquals(HTTP_Response_Ok, response.getStatusCodeValue());
        assertEquals("I'm Healthy!", response.getBody());
    }
}
