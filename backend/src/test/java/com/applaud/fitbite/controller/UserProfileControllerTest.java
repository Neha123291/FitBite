package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.UserProfileRequestDto;
import com.applaud.fitbite.responses.UserProfileResponseDto;
import com.applaud.fitbite.services.UserProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileControllerTest {

    private static final int HTTP_OK = 200;
    private static final long VALID_USER_ID = 1L;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private UserProfileController userProfileController;

    private UserProfileRequestDto requestDto;
    private UserProfileResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = new UserProfileRequestDto();
        requestDto.setFullName("Neha Karmakar");
        requestDto.setEmail("neha@example.com");
        requestDto.setGender("Female");

        responseDto = new UserProfileResponseDto();
        responseDto.setUserId(VALID_USER_ID);
        responseDto.setFullName("Neha Karmakar");
        responseDto.setEmail("neha@example.com");
        responseDto.setGender("Female");
    }

    /** Test: Should return user profile by ID */
    @Test
    void getUserProfileById_ValidId_ShouldReturnProfile() {
        when(userProfileService.getUserProfileById(VALID_USER_ID)).thenReturn(responseDto);

        ResponseEntity<UserProfileResponseDto> response = userProfileController.getUserProfileById(VALID_USER_ID);

        assertEquals(HTTP_OK, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Neha Karmakar", response.getBody().getFullName());
        verify(userProfileService, times(1)).getUserProfileById(VALID_USER_ID);
    }

    /** Test: Should update user profile by ID */
    @Test
    void updateUserProfile_ValidInput_ShouldReturnUpdatedProfile() {
        when(userProfileService.updateUserProfile(VALID_USER_ID, requestDto)).thenReturn(responseDto);

        ResponseEntity<UserProfileResponseDto> response =
                userProfileController.updateUserProfile(VALID_USER_ID, requestDto);

        assertEquals(HTTP_OK, response.getStatusCodeValue());
        assertEquals("Neha Karmakar", response.getBody().getFullName());
        verify(userProfileService, times(1)).updateUserProfile(VALID_USER_ID, requestDto);
    }

    /** Test: Should throw exception when update service fails */
    @Test
    void updateUserProfile_ServiceThrowsException_ShouldPropagate() {
        RuntimeException expectedException = new RuntimeException("Update failed");

        var userIdMatcher = eq(VALID_USER_ID);
        var requestDtoMatcher = any(UserProfileRequestDto.class);

        when(userProfileService.updateUserProfile(userIdMatcher, requestDtoMatcher))
                .thenThrow(expectedException);
        Executable updateAction = () ->
                userProfileController.updateUserProfile(VALID_USER_ID, requestDto);
        Exception exception = assertThrows(RuntimeException.class, updateAction);
        assertEquals("Update failed", exception.getMessage());
        verify(userProfileService, times(1)).updateUserProfile(VALID_USER_ID, requestDto);
    }
}
