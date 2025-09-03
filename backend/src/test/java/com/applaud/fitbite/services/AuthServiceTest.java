package com.applaud.fitbite.services;

import com.applaud.fitbite.builder.EmailBuilder;
import com.applaud.fitbite.dto.LoginUserDto;
import com.applaud.fitbite.dto.RegisterUserDto;
import com.applaud.fitbite.exceptions.AuthenticationException;
import com.applaud.fitbite.exceptions.DuplicateResourceException;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.exceptions.VerificationException;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private EmailService emailService;

    @Mock
    private EmailBuilder emailBuilder;

    @InjectMocks
    private AuthService authService;

    private static final String PWD_RULES_MSG = "Password must include uppercase, lowercase, digit, special character, and be at least 8 characters long";
    private static final int MINUTES_5 = 5;
    private static final int MINUTES_10 = 10;
    private static final int WANTED_NUMBER_OF_INVOICES = 2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void signup_NewUser_ShouldSendVerificationEmail() throws MessagingException {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setEmail("newuser@example.com");
        registerUserDto.setPassword("Password@123");
        registerUserDto.setUsername("newuser");
        when(userRepository.findByEmail(registerUserDto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerUserDto.getPassword())).thenReturn("encodedPassword");

        authService.signup(registerUserDto);

        verify(userRepository, times(WANTED_NUMBER_OF_INVOICES)).save(any(User.class));
        verify(emailService, times(1)).sendHtmlEmail(any());
    }

    @Test
    void signup_ExistingVerifiedUser_ShouldThrowException() {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setPassword("Password@123");
        registerUserDto.setUsername("existinguser");
        registerUserDto.setEmail("existinguser@example.com");
        User existingUser = new User();
        existingUser.setEnabled(true);
        when(userRepository.findByEmail(registerUserDto.getEmail())).thenReturn(Optional.of(existingUser));

        assertThrows(DuplicateResourceException.class, () -> authService.signup(registerUserDto));
    }

    @Test
    void authenticate_ValidCredentials_ShouldReturnUser() {
        LoginUserDto loginUserDto = new LoginUserDto();
        loginUserDto.setPassword("Password@123");
        loginUserDto.setEmail("user@example.com");
        User user = new User();
        user.setEmail(loginUserDto.getEmail());
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        when(userRepository.findByEmail(loginUserDto.getEmail())).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);

        User result = authService.authenticate(loginUserDto);

        assertEquals(user, result);
    }

    @Test
    void authenticate_InvalidPassword_ShouldThrowException() {
        LoginUserDto loginUserDto = new LoginUserDto();
        loginUserDto.setEmail("user@example.com");
        loginUserDto.setPassword("WrongPassword");

        User user = new User();
        user.setEmail(loginUserDto.getEmail());
        user.setPassword("encodedPassword");
        user.setEnabled(true);

        when(userRepository.findByEmail(loginUserDto.getEmail())).thenReturn(Optional.of(user));
        var authToken = any(UsernamePasswordAuthenticationToken.class);
        when(authenticationManager.authenticate(authToken))
                .thenThrow(new BadCredentialsException("Invalid password"));

        assertThrows(AuthenticationException.class, () -> authService.authenticate(loginUserDto));
    }

    @Test
    void initiatePasswordReset_ExistingUser_ShouldSendResetEmail() throws MessagingException {
        String email = "user@example.com";
        User user = new User();
        user.setEmail(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(emailBuilder.buildPasswordResetEmail(anyString(), anyLong())).thenReturn("reset email content");

        authService.initiatePasswordReset(email);

        verify(userRepository, times(1)).save(user);
        verify(emailService, times(1)).sendHtmlEmail(any());
    }

    // Invalid Token - Token does not match any user.
    @Test
    void verifySignup_InvalidToken_ShouldThrowException() {
        String token = "invalid-token";
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.empty());

        VerificationException exception = assertThrows(VerificationException.class, () -> authService.verifySignup(token));
        assertEquals("Invalid or expired verification token", exception.getMessage());
    }

    // Expired Token - Token is valid but expired.
    @Test
    void verifySignup_ExpiredToken_ShouldThrowException() {
        String token = "expired-token";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().minusMinutes(MINUTES_5));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));

        VerificationException exception = assertThrows(VerificationException.class, () -> authService.verifySignup(token));
        assertEquals("Verification link has expired", exception.getMessage());
    }

    // Successful Password Reset
    @Test
    void resetPassword_ValidToken_ShouldResetPassword() {
        String token = "valid-token";
        String newPassword = "NewPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(MINUTES_5));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedNewPassword");

        authService.resetPassword(token, newPassword);

        assertEquals("encodedNewPassword", user.getPassword());
        assertNull(user.getVerificationLink());
        assertNull(user.getVerificationLinkExpiresAt());
        verify(userRepository, times(1)).save(user);
    }

    // Invalid Token - Token does not match any user.
    @Test
    void resetPassword_InvalidToken_ShouldThrowException() {
        String token = "invalid-token";
        String newPassword = "NewPass@123";
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.empty());

        Executable action = () -> authService.resetPassword(token, newPassword);
        // Act & Assert
        VerificationException exception = assertThrows(VerificationException.class, action);
        assertEquals("Invalid or expired reset token", exception.getMessage());
    }

    // Expired Token - Token is valid but expired.
    @Test
    void resetPassword_ExpiredToken_ShouldThrowException() {
        String token = "expired-token";
        String newPassword = "NewPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().minusMinutes(MINUTES_5));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));

        Executable action = () -> authService.resetPassword(token, newPassword);
        // Act & Assert
        VerificationException exception = assertThrows(VerificationException.class, action);
        assertEquals("Reset token has expired", exception.getMessage());
    }


    // Successful Password Reset with Valid Password
    @Test
    void resetPasswordWithValidation_ValidTokenAndPassword_ShouldResetPassword() {
        String token = "valid-token";
        String newPassword = "NewPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(MINUTES_5));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedNewPassword");

        authService.resetPasswordWithValidation(token, newPassword);

        assertEquals("encodedNewPassword", user.getPassword());
        assertNull(user.getVerificationLink());
        assertNull(user.getVerificationLinkExpiresAt());
        verify(userRepository, times(1)).save(user);
    }

    // Invalid Password Format
    @Test
    void resetPasswordWithValidation_InvalidPassword_ShouldThrowException() {
        String token = "valid-token";
        String newPassword = "invalid";

        Executable action = () -> authService.resetPasswordWithValidation(token, newPassword);
        // Act & Assert
        AuthenticationException exception = assertThrows(AuthenticationException.class, action);
        assertEquals(PWD_RULES_MSG, exception.getMessage());

        verify(userRepository, never()).findByVerificationLink(anyString());
    }

    // Invalid Token - Token does not match any user.
    @Test
    void resetPasswordWithValidation_InvalidToken_ShouldThrowException() {
        String token = "invalid-token";
        String newPassword = "NewPass@123";
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.empty());

        Executable action = () -> authService.resetPasswordWithValidation(token, newPassword);
        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, action);
        assertEquals("User not found with verification token: " + token, exception.getMessage());
    }

    // Expired Token - Token is valid but expired.
    @Test
    void resetPasswordWithValidation_ExpiredToken_ShouldThrowException() {
        String token = "expired-token";
        String newPassword = "NewPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().minusMinutes(MINUTES_5));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));

        // Extracting the lambda expression into a variable for clarity
        Executable action = () -> authService.resetPasswordWithValidation(token, newPassword);

        // Act & Assert
        VerificationException exception = assertThrows(VerificationException.class, action);
        assertEquals("Reset token has expired. Please request a new reset link.", exception.getMessage());
    }

    @Test
    void resetPassword_ValidToken_ShouldUpdatePassword() {
        String token = "valid-reset-token";
        String newPassword = "NewPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(MINUTES_10));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedNewPass");

        authService.resetPassword(token, newPassword);

        assertEquals("encodedNewPass", user.getPassword());
        assertNull(user.getVerificationLink());
        assertNull(user.getVerificationLinkExpiresAt());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void resetPasswordWithValidation_ValidTokenAndPassword_ShouldUpdatePassword() {
        String token = "valid-token";
        String newPassword = "ValidPass@123";
        User user = new User();
        user.setVerificationLink(token);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(MINUTES_10));
        when(userRepository.findByVerificationLink(token)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedValidPass");

        authService.resetPasswordWithValidation(token, newPassword);

        assertEquals("encodedValidPass", user.getPassword());
        assertNull(user.getVerificationLink());
        assertNull(user.getVerificationLinkExpiresAt());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void signup_InvalidEmail_ShouldThrowException() {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setEmail("invalidemail");
        registerUserDto.setPassword("Password@123");
        registerUserDto.setUsername("user");

        assertThrows(AuthenticationException.class, () -> authService.signup(registerUserDto));
    }

    @Test
    void signup_InvalidPassword_ShouldThrowException() {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setEmail("user@example.com");
        registerUserDto.setPassword("weak");
        registerUserDto.setUsername("user");

        assertThrows(AuthenticationException.class, () -> authService.signup(registerUserDto));
    }

    @Test
    void signup_ExistingUnverifiedUser_ShouldResendVerificationEmail() throws MessagingException {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setEmail("unverified@example.com");
        registerUserDto.setPassword("Password@123");
        registerUserDto.setUsername("unverifieduser");
        User existingUser = new User();
        existingUser.setEmail(registerUserDto.getEmail());
        existingUser.setEnabled(false);
        when(userRepository.findByEmail(registerUserDto.getEmail())).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode(registerUserDto.getPassword())).thenReturn("encodedPassword");

        assertThrows(DuplicateResourceException.class, () -> authService.signup(registerUserDto));

        verify(userRepository, times(WANTED_NUMBER_OF_INVOICES)).save(existingUser);
        verify(emailService, times(1)).sendHtmlEmail(any());
    }

    @Test
    void authenticate_UnverifiedUser_ShouldThrowException() {
        LoginUserDto loginUserDto = new LoginUserDto();
        loginUserDto.setEmail("unverified@example.com");
        loginUserDto.setPassword("Password@123");
        User user = new User();
        user.setEmail(loginUserDto.getEmail());
        user.setEnabled(false);
        when(userRepository.findByEmail(loginUserDto.getEmail())).thenReturn(Optional.of(user));

        assertThrows(VerificationException.class, () -> authService.authenticate(loginUserDto));
    }

    @Test
    void initiatePasswordReset_NonExistingUser_ShouldThrowException() {
        String email = "nonexisting@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.initiatePasswordReset(email));
    }

}