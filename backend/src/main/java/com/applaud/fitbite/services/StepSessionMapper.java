package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.StepSessionRequestDto;
import com.applaud.fitbite.dto.StepSessionResponseDto;
import com.applaud.fitbite.model.StepSession;
import com.applaud.fitbite.model.UserProfile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between StepSession entities and DTOs.
 */
@Component
public class StepSessionMapper {

    /**
     * Converts a StepSessionRequestDto to a StepSession entity.
     *
     * @param dto the request DTO containing step session data
     * @param userProfile the UserProfile entity to associate with the step session
     * @return the corresponding StepSession entity
     */
    public StepSession toEntity(StepSessionRequestDto dto, UserProfile userProfile) {
        StepSession session = new StepSession();
        session.setUserProfile(userProfile);
        session.setSessionStart(dto.getSessionStart());
        session.setSessionEnd(dto.getSessionEnd());
        session.setTotalSteps(dto.getTotalSteps());
        session.setDurationMinutes(dto.getDurationMinutes());
        session.setDistanceMeters(dto.getDistanceMeters() != null ? dto.getDistanceMeters() : 0.0);
        session.setCaloriesBurned(dto.getCaloriesBurned() != null ? dto.getCaloriesBurned() : 0.0);
        return session;
    }

    /**
     * Converts a StepSession entity to a StepSessionResponseDto.
     *
     * @param session the StepSession entity to convert
     * @return the corresponding response DTO
     */
    public StepSessionResponseDto toResponseDto(StepSession session) {
        StepSessionResponseDto dto = new StepSessionResponseDto();
        dto.setSessionId(session.getSessionId());
        dto.setUserId(session.getUserProfile().getUserId());
        dto.setSessionStart(session.getSessionStart());
        dto.setSessionEnd(session.getSessionEnd());
        dto.setTotalSteps(session.getTotalSteps());
        dto.setDurationMinutes(session.getDurationMinutes());
        dto.setDistanceMeters(session.getDistanceMeters());
        dto.setCaloriesBurned(session.getCaloriesBurned());
        return dto;
    }

    /**
     * Converts a list of StepSession entities to a list of StepSessionResponseDto objects.
     *
     * @param sessions the list of StepSession entities to convert
     * @return a list of corresponding response DTOs
     */
    public List<StepSessionResponseDto> toResponseDtoList(List<StepSession> sessions) {
        return sessions.stream().map(this::toResponseDto).collect(Collectors.toList());
    }
}