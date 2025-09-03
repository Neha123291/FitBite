package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.UserProfileRequestDto;
import com.applaud.fitbite.responses.UserProfileResponseDto;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    private UserProfile findUserProfileById(Long id) {
        return userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile", "id", id));
    }
    public UserProfileResponseDto getUserProfileById(Long id) {
        UserProfile userProfile = findUserProfileById(id);
        return mapToResponseDto(userProfile);
    }

    private UserProfileResponseDto mapToResponseDto(UserProfile userProfile) {
        UserProfileResponseDto responseDto = new UserProfileResponseDto();
        responseDto.setUserId(userProfile.getUserId());
        responseDto.setBannerId(userProfile.getBannerId());
        responseDto.setDateOfBirth(userProfile.getDateOfBirth());
        responseDto.setFullName(userProfile.getFullName());
        responseDto.setGender(userProfile.getGender());
        responseDto.setHeightCm(userProfile.getHeightCm());
        responseDto.setProfileImage(userProfile.getProfileImage());
        responseDto.setWeightLbs(userProfile.getWeightLbs());
        responseDto.setEmail(userProfile.getEmail()); // Added email to response DTO
        return responseDto;
    }


    public UserProfileResponseDto updateUserProfile(Long id, UserProfileRequestDto requestDto) {
         UserProfile userProfile = findUserProfileById(id);

        userProfile.setBannerId(requestDto.getBannerId());
        userProfile.setDateOfBirth(requestDto.getDateOfBirth());
        userProfile.setFullName(requestDto.getFullName());
        userProfile.setGender(requestDto.getGender());
        userProfile.setHeightCm(requestDto.getHeightCm());
        userProfile.setProfileImage(requestDto.getProfileImage());
        userProfile.setWeightLbs(requestDto.getWeightLbs());
        userProfile.setEmail(requestDto.getEmail());

        UserProfile updatedProfile = userProfileRepository.save(userProfile);
        return mapToResponseDto(updatedProfile);
    }

}