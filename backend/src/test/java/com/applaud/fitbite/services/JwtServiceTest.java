package com.applaud.fitbite.services;

import com.applaud.fitbite.model.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User mockUser;
    private static final long ONE_HOUR_IN_MILLISECONDS = 1000 * 60 * 60;
    private static final int MIN_TOKEN_LENGTH = 20;



    private final String secretKey = "my-secret-jwt-key-for-testing-purpose-1234567890abcd"; // Must be base64-encoded length >= 32

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", java.util.Base64.getEncoder().encodeToString(secretKey.getBytes()));
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", ONE_HOUR_IN_MILLISECONDS); // 1 hour

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");
    }

    @Test
    void generateToken_ShouldReturnValidJwtToken() {
        String token = jwtService.generateToken(mockUser);

        assertNotNull(token);
        assertTrue(token.length() > MIN_TOKEN_LENGTH);
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        String token = jwtService.generateToken(mockUser);
        String username = jwtService.extractUsername(token);

        assertEquals("testuser", username);
    }

    @Test
    void isTokenValid_ShouldReturnTrueForValidToken() {
        String token = jwtService.generateToken(mockUser);

        boolean isValid = jwtService.isTokenValid(token, mockUser);

        assertTrue(isValid);
    }

    @Test
    void isTokenValid_ShouldReturnFalseForInvalidUsername() {
        String token = jwtService.generateToken(mockUser);

        User anotherUser = new User();
        anotherUser.setUsername("otheruser");

        boolean isValid = jwtService.isTokenValid(token, anotherUser);

        assertFalse(isValid);
    }

    @Test
    void extractExpiration_ShouldReturnFutureDate() {
        String token = jwtService.generateToken(mockUser);
        Date expiration = ReflectionTestUtils.invokeMethod(jwtService, "extractExpiration", token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void getExpirationTime_ShouldReturnConfiguredExpiration() {
        long expiration = jwtService.getExpirationTime();
        assertEquals(ONE_HOUR_IN_MILLISECONDS, expiration); // 1 hour
    }

    @Test
    void extractClaim_ShouldReturnUserIdFromToken() {
        String token = jwtService.generateToken(mockUser);

        Claims claims = ReflectionTestUtils.invokeMethod(jwtService, "extractAllClaims", token);
        Object userId = claims.get("userId");

        assertEquals(1, userId);
    }
}