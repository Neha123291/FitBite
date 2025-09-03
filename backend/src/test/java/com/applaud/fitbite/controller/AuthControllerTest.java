package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.LoginUserDto;
import com.applaud.fitbite.dto.RegisterUserDto;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.responses.LoginResponse;
import com.applaud.fitbite.services.AuthService;
import com.applaud.fitbite.services.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private JwtService jwtService;
    private AuthService authService;
    private AuthController authController;

    private static final long MOCK_USER_ID = 123L;
    private static final long MOCK_EXPIRY_TIME = 1704067199000L;
    private static final String MOCK_JWT_TOKEN = "mocked-jwt-token";

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        authService = mock(AuthService.class);
        authController = new AuthController(jwtService, authService);
    }

    @Test
    void testRegister_ShouldReturnSuccessResponse() {
        // Arrange
        RegisterUserDto registerUserDto = new RegisterUserDto();
        doNothing().when(authService).signup(registerUserDto);

        // Act
        ResponseEntity<GenericResponse> response = authController.register(registerUserDto);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals("Verification link sent to email. Please check your inbox.", response.getBody().getMessage());
        verify(authService, times(1)).signup(registerUserDto);
    }

    @Test
    void testVerifySignup_ShouldReturnSuccessResponse() {
        // Arrange
        String token = "validToken";
        doNothing().when(authService).verifySignup(token);

        // Act
        ResponseEntity<GenericResponse> response = authController.verifySignup(token);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals("Account verified successfully", response.getBody().getMessage());
        verify(authService, times(1)).verifySignup(token);
    }

    @Test
    void testAuthenticate_ShouldReturnLoginResponse() {
        // Arrange
        LoginUserDto loginUserDto = new LoginUserDto();
        User user = new User();
        user.setId(MOCK_USER_ID);

        when(authService.authenticate(loginUserDto)).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn(MOCK_JWT_TOKEN);
        when(jwtService.getExpirationTime()).thenReturn(MOCK_EXPIRY_TIME
        ); // return long

        // Act
        ResponseEntity<LoginResponse> response = authController.authenticate(loginUserDto);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(MOCK_JWT_TOKEN, response.getBody().getToken());
        assertEquals(MOCK_EXPIRY_TIME, response.getBody().getExpiresIn()); // assert long
        assertEquals(MOCK_USER_ID, response.getBody().getUserId());

        verify(authService, times(1)).authenticate(loginUserDto);
        verify(jwtService, times(1)).generateToken(user);
    }

}
