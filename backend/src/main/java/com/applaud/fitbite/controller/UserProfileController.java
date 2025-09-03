package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.UserProfileRequestDto;
import com.applaud.fitbite.responses.UserProfileResponseDto;
import com.applaud.fitbite.services.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user-profiles")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /**
     * Retrieves a user profile by its ID.
     *
     * @param id The ID of the user profile to retrieve.
     * @return ResponseEntity containing the UserProfileResponseDto if found, or a 404 if not.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponseDto> getUserProfileById(@PathVariable Long id) {
        UserProfileResponseDto userProfile = userProfileService.getUserProfileById(id);
        return ResponseEntity.ok(userProfile);
    }


    /**
     * Updates a user profile by its ID.
     *
     * @param id The ID of the user profile to update.
     * @param requestDto The UserProfileRequestDto containing the updated user profile information.
     * @return ResponseEntity containing the updated UserProfileResponseDto, or a 404 if not found.
     */
    @PutMapping("update/{id}")
    public ResponseEntity<UserProfileResponseDto> updateUserProfile(
            @PathVariable Long id,
            @RequestBody UserProfileRequestDto requestDto
    ) {
        UserProfileResponseDto updatedProfile = userProfileService.updateUserProfile(id, requestDto);
        return new ResponseEntity<>(updatedProfile, HttpStatus.OK);
    }
}