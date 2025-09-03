package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.NutritionalInformationDTO;
import com.applaud.fitbite.model.NutritionalInformation;
import com.applaud.fitbite.repository.NutritionalInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NutritionalInfoServiceTest {

    @Mock
    private NutritionalInfoRepository nutritionalInfoRepository;

    @InjectMocks
    private NutritionalInfoService nutritionalInfoService;

    private NutritionalInformation mockNutrition;
    private NutritionalInformationDTO mockNutritionDTO;
    private Object[] mockResultRow;

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 99;
    private static final String VALID_ITEM_ID = "item123";
    private static final String INVALID_ITEM_ID = "unknownItem";
    private static final String INGREDIENTS = "Wheat, Sugar, Salt";
    private static final String CALORIES = "250";

    @BeforeEach
    void setUp() {
        mockNutrition = new NutritionalInformation();
        mockNutrition.setId(VALID_ID);
        mockNutrition.setItemId(VALID_ITEM_ID);
        mockNutrition.setCalories(CALORIES);
        mockNutrition.setTotalFat("10.0");
        mockNutrition.setSaturatedFat("2.0");
        mockNutrition.setTransFat("0.5");
        mockNutrition.setCholesterol("30");
        mockNutrition.setSodium("200");
        mockNutrition.setTotalCarbohydrates("30.0");
        mockNutrition.setDietaryFiber("5.0");
        mockNutrition.setSugars("10.0");
        mockNutrition.setProtein("15.0");
        mockNutrition.setVitaminA("10.0");
        mockNutrition.setVitaminC("5.0");
        mockNutrition.setCalcium("20.0");
        mockNutrition.setIron("8.0");

        mockNutritionDTO = createMockNutritionDTO();
        mockResultRow = new Object[]{mockNutrition, INGREDIENTS};
    }

    private NutritionalInformationDTO createMockNutritionDTO() {
        // Local variables to avoid long parameter list
        String totalFat = "10.0";
        String saturatedFat = "2.0";
        String transFat = "0.5";
        String cholesterol = "30";
        String sodium = "200";
        String totalCarbs = "30.0";
        String fiber = "5.0";
        String sugars = "10.0";
        String protein = "15.0";
        String vitaminA = "10.0";
        String vitaminC = "5.0";
        String calcium = "20.0";
        String iron = "8.0";

        return new NutritionalInformationDTO(
                INGREDIENTS,
                VALID_ID,
                VALID_ITEM_ID,
                CALORIES,
                totalFat, saturatedFat, transFat,
                cholesterol, sodium,
                totalCarbs, fiber, sugars, protein,
                vitaminA, vitaminC, calcium, iron
        );
    }


    /** Test should return nutrition information when a valid ID is provided */
    @Test
    void getNutritionById_ValidId_ShouldReturnNutrition() {
        when(nutritionalInfoRepository.getById(VALID_ID)).thenReturn(mockNutrition);

        Optional<NutritionalInformation> result = nutritionalInfoService.getNutritionById(VALID_ID);

        assertTrue(result.isPresent());
        assertEquals(VALID_ID, result.get().getId());
        assertEquals(VALID_ITEM_ID, result.get().getItemId());
        assertEquals(CALORIES, result.get().getCalories());

        verify(nutritionalInfoRepository, times(1)).getById(VALID_ID);
    }

    /** Test should return empty when no nutrition information is found */
    @Test
    void getNutritionById_InvalidId_ShouldReturnEmpty() {
        when(nutritionalInfoRepository.getById(INVALID_ID)).thenReturn(null);

        Optional<NutritionalInformation> result = nutritionalInfoService.getNutritionById(INVALID_ID);

        assertFalse(result.isPresent());

        verify(nutritionalInfoRepository, times(1)).getById(INVALID_ID);
    }

    /** Test should return nutrition DTO when a valid item ID is provided */
    @Test
    void getNutritionByItemId_ValidItemId_ShouldReturnNutritionDTO() {
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(mockResultRow);

        when(nutritionalInfoRepository.findNutritionWithDescriptionByItemId(VALID_ITEM_ID))
                .thenReturn(resultList);

        Optional<NutritionalInformationDTO> result = nutritionalInfoService.getNutritionByItemId(VALID_ITEM_ID);

        assertTrue(result.isPresent());
        assertEquals(VALID_ITEM_ID, result.get().getItemId());
        assertEquals(CALORIES, result.get().getCalories());
        assertEquals(INGREDIENTS, result.get().getIngredients());

        verify(nutritionalInfoRepository, times(1)).findNutritionWithDescriptionByItemId(VALID_ITEM_ID);
    }

    /** Test should return empty when no data is found for the given item ID */
    @Test
    void getNutritionByItemId_InvalidItemId_ShouldReturnEmpty() {
        when(nutritionalInfoRepository.findNutritionWithDescriptionByItemId(INVALID_ITEM_ID))
                .thenReturn(List.of());

        Optional<NutritionalInformationDTO> result = nutritionalInfoService.getNutritionByItemId(INVALID_ITEM_ID);

        assertFalse(result.isPresent());

        verify(nutritionalInfoRepository, times(1)).findNutritionWithDescriptionByItemId(INVALID_ITEM_ID);
    }

    /** Test should return empty when the item ID is null */
    @Test
    void getNutritionByItemId_NullItemId_ShouldReturnEmpty() {
        Optional<NutritionalInformationDTO> result = nutritionalInfoService.getNutritionByItemId(null);

        assertFalse(result.isPresent());

        verify(nutritionalInfoRepository, never()).findNutritionWithDescriptionByItemId(any());
    }
}
