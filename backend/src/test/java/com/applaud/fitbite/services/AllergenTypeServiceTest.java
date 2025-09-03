package com.applaud.fitbite.services;

import com.applaud.fitbite.model.AllergenType;
import com.applaud.fitbite.repository.AllergenTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AllergenTypeServiceTest {

    @Mock
    private AllergenTypeRepository allergenTypeRepository;

    @InjectMocks
    private AllergenTypeService allergenTypeService;

    private AllergenType mockAllergen1;
    private AllergenType mockAllergen2;

    private static final int VALID_ALLERGEN_ID = 1;
    private static final int NON_EXISTENT_ALLERGEN_ID = 99;

    @BeforeEach
    void setUp() {
        mockAllergen1 = new AllergenType();
        mockAllergen1.setAllergenId(String.valueOf(VALID_ALLERGEN_ID));
        mockAllergen1.setAllergenName("Peanuts");

        mockAllergen2 = new AllergenType();
        mockAllergen2.setAllergenId("2");
        mockAllergen2.setAllergenName("Dairy");
    }

    /** Test should return allergen type for valid ID */
    @Test
    void getAllergenById_ValidId_ShouldReturnAllergen() {
        when(allergenTypeRepository.findById(VALID_ALLERGEN_ID)).thenReturn(Optional.of(mockAllergen1));

        Optional<AllergenType> result = allergenTypeService.getAllergenById(VALID_ALLERGEN_ID);

        assertTrue(result.isPresent());
        assertEquals("Peanuts", result.get().getAllergenName());
        verify(allergenTypeRepository, times(1)).findById(VALID_ALLERGEN_ID);
    }

    /** Test should return empty when allergen type ID is not found */
    @Test
    void getAllergenById_InvalidId_ShouldReturnEmpty() {
        when(allergenTypeRepository.findById(NON_EXISTENT_ALLERGEN_ID)).thenReturn(Optional.empty());

        Optional<AllergenType> result = allergenTypeService.getAllergenById(NON_EXISTENT_ALLERGEN_ID);

        assertFalse(result.isPresent());
        verify(allergenTypeRepository, times(1)).findById(NON_EXISTENT_ALLERGEN_ID);
    }

    /** Test should save an allergen type successfully */
    @Test
    void saveAllergen_ShouldReturnSavedAllergen() {
        when(allergenTypeRepository.save(mockAllergen1)).thenReturn(mockAllergen1);

        AllergenType result = allergenTypeService.saveAllergen(mockAllergen1);

        assertNotNull(result);
        assertEquals("Peanuts", result.getAllergenName());

        verify(allergenTypeRepository, times(1)).save(mockAllergen1);
    }

    /** Test should delete an allergen type successfully */
    @Test
    void deleteAllergen_ShouldDeleteAllergenSuccessfully() {
        doNothing().when(allergenTypeRepository).deleteById(VALID_ALLERGEN_ID);

        allergenTypeService.deleteAllergen(VALID_ALLERGEN_ID);

        verify(allergenTypeRepository, times(1)).deleteById(VALID_ALLERGEN_ID);
    }

    /** Test should handle deletion when allergen ID is not found */
    @Test
    void deleteAllergen_NonExistentId_ShouldNotThrowError() {
        doNothing().when(allergenTypeRepository).deleteById(NON_EXISTENT_ALLERGEN_ID);

        assertDoesNotThrow(() -> allergenTypeService.deleteAllergen(NON_EXISTENT_ALLERGEN_ID));
        verify(allergenTypeRepository, times(1)).deleteById(NON_EXISTENT_ALLERGEN_ID);
    }
}
