package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.NutritionalInformationDTO;
import com.applaud.fitbite.model.NutritionalInformation;
import com.applaud.fitbite.services.NutritionalInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NutritionalInformationControllerTest {

    @Mock
    private NutritionalInfoService nutritionalInfoService;

    @InjectMocks
    private NutritionalInformationController nutritionController;

    private NutritionalInformationDTO mockNutritionDTO;
    private NutritionalInformation mockNutrition;

    private static final int VALID_ID = 1;
    private static final int NOT_FOUND_ID = 99;
    private static final String VALID_ITEM_ID = "ITEM123";
    private static final String INVALID_ITEM_ID = "INVALID_ITEM";
    private static final String EMPTY_ITEM_ID = "";
    private static final String INGREDIENTS = "Chicken, Rice, Vegetables";

    @BeforeEach
    void setUp() {
        mockNutrition = createMockNutritionalInformation();
        mockNutritionDTO = buildMockNutritionDTO();
    }

    private NutritionalInformation createMockNutritionalInformation() {
        NutritionalInformation info = new NutritionalInformation();
        info.setId(VALID_ID);
        info.setCalories("200");
        info.setProtein("10.5");
        info.setTotalCarbohydrates("30.0");
        info.setTransFat("5.0");
        return info;
    }

    private NutritionalInformationDTO buildMockNutritionDTO() {
        String ingredients = INGREDIENTS;
        Integer id = VALID_ID;
        String itemId = VALID_ITEM_ID;
        String calories = "250";
        String totalFat = "10.0";
        String saturatedFat = "2.5";
        String transFat = "1.0";
        String cholesterol = "3.0";
        String sodium = "150";
        String totalCarbohydrates = "40.0";
        String dietaryFiber = "5.0";
        String sugars = "2.0";
        String protein = "15.5";
        String vitaminA = "300";
        String vitaminC = "200";
        String calcium = "100";
        String iron = "8";

        return new NutritionalInformationDTO(
                ingredients,
                id,
                itemId,
                calories,
                totalFat,
                saturatedFat,
                transFat,
                cholesterol,
                sodium,
                totalCarbohydrates,
                dietaryFiber,
                sugars,
                protein,
                vitaminA,
                vitaminC,
                calcium,
                iron

        );
    }

    @Test
    void getNutritionById_ValidId_ShouldReturnNutritionInfo() {
        when(nutritionalInfoService.getNutritionById(VALID_ID)).thenReturn(Optional.of(mockNutrition));

        ResponseEntity<NutritionalInformation> response = nutritionController.getNutritionById(VALID_ID);

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockNutrition.getId(), response.getBody().getId());

        verify(nutritionalInfoService, times(1)).getNutritionById(VALID_ID);
    }

    @Test
    void getNutritionById_InvalidId_ShouldReturnNotFound() {
        when(nutritionalInfoService.getNutritionById(NOT_FOUND_ID)).thenReturn(Optional.empty());

        ResponseEntity<NutritionalInformation> response = nutritionController.getNutritionById(NOT_FOUND_ID);

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCodeValue());
        assertNull(response.getBody());

        verify(nutritionalInfoService, times(1)).getNutritionById(NOT_FOUND_ID);
    }

    @Test
    void getNutritionById_NullId_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> nutritionController.getNutritionById(null));
        verify(nutritionalInfoService, never()).getNutritionById(any());
    }

    @Test
    void getNutritionByItemId_ValidItemId_ShouldReturnNutritionInfo() {
        when(nutritionalInfoService.getNutritionByItemId(VALID_ITEM_ID)).thenReturn(Optional.of(mockNutritionDTO));

        ResponseEntity<NutritionalInformationDTO> response = nutritionController.getNutritionByItemId(VALID_ITEM_ID);

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockNutritionDTO.getItemId(), response.getBody().getItemId());

        verify(nutritionalInfoService, times(1)).getNutritionByItemId(VALID_ITEM_ID);
    }

    @Test
    void getNutritionByItemId_InvalidItemId_ShouldReturnNotFound() {
        when(nutritionalInfoService.getNutritionByItemId(INVALID_ITEM_ID)).thenReturn(Optional.empty());

        ResponseEntity<NutritionalInformationDTO> response = nutritionController.getNutritionByItemId(INVALID_ITEM_ID);

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCodeValue());
        assertNull(response.getBody());

        verify(nutritionalInfoService, times(1)).getNutritionByItemId(INVALID_ITEM_ID);
    }

    @Test
    void getNutritionByItemId_NullItemId_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> nutritionController.getNutritionByItemId(null));
        verify(nutritionalInfoService, never()).getNutritionByItemId(any());
    }

    @Test
    void getNutritionByItemId_EmptyItemId_ShouldReturnBadRequest() {
        ResponseEntity<NutritionalInformationDTO> response = nutritionController.getNutritionByItemId(EMPTY_ITEM_ID);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCodeValue());
        assertNull(response.getBody());

        verify(nutritionalInfoService, never()).getNutritionByItemId(any());
    }
}
