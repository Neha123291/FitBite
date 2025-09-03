package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.DietaryPreference;
import com.applaud.fitbite.services.DietaryPreferenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DietaryPreferenceControllerTest {

    @Mock
    private DietaryPreferenceService dietaryPreferenceService;

    @InjectMocks
    private DietaryPreferenceController dietaryPreferenceController;

    private DietaryPreference mockDiet1;
    private DietaryPreference mockDiet2;

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 99;
    private static final int EXPECTED_LIST_SIZE = 2;
    private static final int HTTP_OK = 200;
    private static final int HTTP_NOT_FOUND = 404;
    private static final int HTTP_NO_CONTENT = 204;

    @BeforeEach
    void setUp() {
        mockDiet1 = new DietaryPreference();
        mockDiet1.setDietId(String.valueOf(VALID_ID));
        mockDiet1.setDietName("Vegan");

        mockDiet2 = new DietaryPreference();
        mockDiet2.setDietId("2");
        mockDiet2.setDietName("Gluten-Free");
    }

    /** Test should return list of all dietary preferences */
    @Test
    void getAllDiets_ShouldReturnAllPreferences() {
        when(dietaryPreferenceService.getAllDiets()).thenReturn(Arrays.asList(mockDiet1, mockDiet2));

        List<DietaryPreference> result = dietaryPreferenceController.getAllDiets();

        assertNotNull(result);
        assertEquals(EXPECTED_LIST_SIZE, result.size());
        assertEquals("Vegan", result.get(0).getDietName());

        verify(dietaryPreferenceService, times(1)).getAllDiets();
    }

    /** Test should return dietary preference by valid ID */
    @Test
    void getDietById_ValidId_ShouldReturnDiet() {
        when(dietaryPreferenceService.getDietById(VALID_ID)).thenReturn(Optional.of(mockDiet1));

        ResponseEntity<DietaryPreference> response = dietaryPreferenceController.getDietById(VALID_ID);

        assertEquals(HTTP_OK, response.getStatusCodeValue());
        assertEquals("Vegan", response.getBody().getDietName());

        verify(dietaryPreferenceService, times(1)).getDietById(VALID_ID);
    }

    /** Test should return 404 when dietary preference not found */
    @Test
    void getDietById_InvalidId_ShouldReturnNotFound() {
        when(dietaryPreferenceService.getDietById(INVALID_ID)).thenReturn(Optional.empty());

        ResponseEntity<DietaryPreference> response = dietaryPreferenceController.getDietById(INVALID_ID);

        assertEquals(HTTP_NOT_FOUND, response.getStatusCodeValue());
        assertNull(response.getBody());

        verify(dietaryPreferenceService, times(1)).getDietById(INVALID_ID);
    }

    /** Test should create a new dietary preference */
    @Test
    void createDiet_ShouldReturnSavedDiet() {
        when(dietaryPreferenceService.saveDiet(mockDiet1)).thenReturn(mockDiet1);

        DietaryPreference result = dietaryPreferenceController.createDiet(mockDiet1);

        assertNotNull(result);
        assertEquals("Vegan", result.getDietName());

        verify(dietaryPreferenceService, times(1)).saveDiet(mockDiet1);
    }

    /** Test should delete dietary preference by ID */
    @Test
    void deleteDiet_ShouldReturnNoContent() {
        doNothing().when(dietaryPreferenceService).deleteDiet(VALID_ID);

        ResponseEntity<Void> response = dietaryPreferenceController.deleteDiet(VALID_ID);

        assertEquals(HTTP_NO_CONTENT, response.getStatusCodeValue());
        verify(dietaryPreferenceService, times(1)).deleteDiet(VALID_ID);
    }
}
