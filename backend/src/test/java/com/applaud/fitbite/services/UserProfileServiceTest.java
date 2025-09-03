package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.UserProfileRequestDto;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.UserProfileRepository;
import com.applaud.fitbite.responses.UserProfileResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    private static final Long VALID_USER_ID = 1L;
    private static final Long INVALID_USER_ID = 99L;
    private static final Long NON_EXISTENT_USER_ID = 100L;
    private static final String BANNER_ID = "B001";
    private static final String UPDATED_BANNER_ID = "B002";
    private static final String FULL_NAME = "Neha Karmakar";
    private static final String UPDATED_FULL_NAME = "Neha Updated";
    private static final String GENDER = "Female";
    private static final double HEIGHT_CM = 165.0;
    private static final double UPDATED_HEIGHT_CM = 168.0;
    private static final double WEIGHT_LBS = 130.0;
    private static final double UPDATED_WEIGHT_LBS = 135.0;
    private static final String PROFILE_IMAGE = "profile.jpg";
    private static final String UPDATED_PROFILE_IMAGE = "new-image.jpg";
    private static final String EMAIL = "neha@example.com";
    private static final String UPDATED_EMAIL = "updated@example.com";
    private static final LocalDateTime DOB = LocalDate.of(1995, 1, 1).atStartOfDay();

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileService userProfileService;

    private UserProfile mockProfile;

    @BeforeEach
    void setUp() {
        mockProfile = new UserProfile();
        mockProfile.setUserId(VALID_USER_ID);
        mockProfile.setBannerId(BANNER_ID);
        mockProfile.setDateOfBirth(DOB);
        mockProfile.setFullName(FULL_NAME);
        mockProfile.setGender(GENDER);
        mockProfile.setHeightCm(HEIGHT_CM);
        mockProfile.setWeightLbs(WEIGHT_LBS);
        mockProfile.setProfileImage(PROFILE_IMAGE);
        mockProfile.setEmail(EMAIL);
    }

    @Test
    void getUserProfileById_ValidId_ShouldReturnUserProfile() {
        when(userProfileRepository.findById(VALID_USER_ID)).thenReturn(Optional.of(mockProfile));

        UserProfileResponseDto response = userProfileService.getUserProfileById(VALID_USER_ID);

        assertNotNull(response);
        assertEquals(FULL_NAME, response.getFullName());
        assertEquals(BANNER_ID, response.getBannerId());

        verify(userProfileRepository, times(1)).findById(VALID_USER_ID);
    }

    @Test
    void getUserProfileById_InvalidId_ShouldThrowException() {
        when(userProfileRepository.findById(INVALID_USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                userProfileService.getUserProfileById(INVALID_USER_ID));

        verify(userProfileRepository, times(1)).findById(INVALID_USER_ID);
    }

    @Test
    void updateUserProfile_ValidRequest_ShouldUpdateProfile() {
        when(userProfileRepository.findById(VALID_USER_ID)).thenReturn(Optional.of(mockProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockProfile);

        UserProfileRequestDto requestDto = new UserProfileRequestDto();
        requestDto.setBannerId(UPDATED_BANNER_ID);
        requestDto.setDateOfBirth(DOB);
        requestDto.setFullName(UPDATED_FULL_NAME);
        requestDto.setGender(GENDER);
        requestDto.setHeightCm(UPDATED_HEIGHT_CM);
        requestDto.setWeightLbs(UPDATED_WEIGHT_LBS);
        requestDto.setProfileImage(UPDATED_PROFILE_IMAGE);
        requestDto.setEmail(UPDATED_EMAIL);

        UserProfileResponseDto updatedResponse = userProfileService.updateUserProfile(VALID_USER_ID, requestDto);

        assertNotNull(updatedResponse);
        assertEquals(UPDATED_FULL_NAME, updatedResponse.getFullName());
        assertEquals(UPDATED_EMAIL, updatedResponse.getEmail());

        verify(userProfileRepository, times(1)).findById(VALID_USER_ID);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_InvalidId_ShouldThrowException() {
        when(userProfileRepository.findById(NON_EXISTENT_USER_ID)).thenReturn(Optional.empty());
        UserProfileRequestDto requestDto = new UserProfileRequestDto();
        requestDto.setFullName("Someone");
        Executable updateAction = () -> userProfileService.updateUserProfile(NON_EXISTENT_USER_ID, requestDto);
        assertThrows(ResourceNotFoundException.class, updateAction);
        verify(userProfileRepository, times(1)).findById(NON_EXISTENT_USER_ID);
        verify(userProfileRepository, never()).save(any());
    }
}
