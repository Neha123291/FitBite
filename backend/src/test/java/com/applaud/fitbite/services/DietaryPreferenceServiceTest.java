package com.applaud.fitbite.services;

import com.applaud.fitbite.model.DietaryPreference;
import com.applaud.fitbite.repository.DietaryPreferenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DietaryPreferenceServiceTest {

    @Mock
    private DietaryPreferenceRepository dietaryPreferenceRepository;

    @InjectMocks
    private DietaryPreferenceService dietaryPreferenceService;

    private DietaryPreference mockDiet1;
    private DietaryPreference mockDiet2;

    // Constants for IDs and assertions
    private static final Integer VALID_ID = 1;
    private static final Integer SECOND_ID = 2;
    private static final Integer INVALID_ID = 99;
    private static final int EXPECTED_DIET_COUNT = 2;

    @BeforeEach
    void setUp() {
        mockDiet1 = new DietaryPreference();
        mockDiet1.setDietId(VALID_ID.toString());
        mockDiet1.setDietName("Vegan");

        mockDiet2 = new DietaryPreference();
        mockDiet2.setDietId(SECOND_ID.toString());
        mockDiet2.setDietName("Keto");
    }

    /** Test should return all dietary preferences */
    @Test
    void getAllDiets_ShouldReturnAllDiets() {
        when(dietaryPreferenceRepository.findAll()).thenReturn(Arrays.asList(mockDiet1, mockDiet2));

        List<DietaryPreference> result = dietaryPreferenceService.getAllDiets();

        assertNotNull(result);
        assertEquals(EXPECTED_DIET_COUNT, result.size());
        verify(dietaryPreferenceRepository, times(1)).findAll();
    }

    /** Test should return dietary preference by valid ID */
    @Test
    void getDietById_ValidId_ShouldReturnDiet() {
        when(dietaryPreferenceRepository.findById(VALID_ID)).thenReturn(Optional.of(mockDiet1));

        Optional<DietaryPreference> result = dietaryPreferenceService.getDietById(VALID_ID);

        assertTrue(result.isPresent());
        assertEquals("Vegan", result.get().getDietName());
        verify(dietaryPreferenceRepository, times(1)).findById(VALID_ID);
    }

    /** Test should return empty optional for invalid ID */
    @Test
    void getDietById_InvalidId_ShouldReturnEmpty() {
        when(dietaryPreferenceRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Optional<DietaryPreference> result = dietaryPreferenceService.getDietById(INVALID_ID);

        assertFalse(result.isPresent());
        verify(dietaryPreferenceRepository, times(1)).findById(INVALID_ID);
    }

    /** Test should save and return the dietary preference */
    @Test
    void saveDiet_ShouldSaveAndReturnDiet() {
        when(dietaryPreferenceRepository.save(mockDiet1)).thenReturn(mockDiet1);

        DietaryPreference saved = dietaryPreferenceService.saveDiet(mockDiet1);

        assertNotNull(saved);
        assertEquals("Vegan", saved.getDietName());
        verify(dietaryPreferenceRepository, times(1)).save(mockDiet1);
    }

    /** Test should delete dietary preference by ID */
    @Test
    void deleteDiet_ShouldInvokeRepositoryDelete() {
        dietaryPreferenceService.deleteDiet(VALID_ID);

        verify(dietaryPreferenceRepository, times(1)).deleteById(VALID_ID);
    }
}
