package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.AllergenType;
import com.applaud.fitbite.services.AllergenTypeService;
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
class AllergenTypeControllerTest {

    @Mock
    private AllergenTypeService allergenTypeService;

    @InjectMocks
    private AllergenTypeController allergenTypeController;

    private AllergenType allergen1;
    private AllergenType allergen2;

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 999;
    private static final int EXPECTED_LIST_SIZE = 2;
    private static final int HTTP_OK = 200;
    private static final int HTTP_NOT_FOUND = 404;
    private static final int HTTP_NO_CONTENT = 204;

    @BeforeEach
    void setUp() {
        allergen1 = new AllergenType();
        allergen1.setAllergenId(String.valueOf(VALID_ID));
        allergen1.setAllergenName("Peanuts");

        allergen2 = new AllergenType();
        allergen2.setAllergenId("2");
        allergen2.setAllergenName("Dairy");
    }

    /** Test should return list of all allergens */
    @Test
    void getAllAllergens_ShouldReturnList() {
        when(allergenTypeService.getAllAllergens()).thenReturn(Arrays.asList(allergen1, allergen2));

        List<AllergenType> result = allergenTypeController.getAllAllergens();

        assertNotNull(result);
        assertEquals(EXPECTED_LIST_SIZE, result.size());
        verify(allergenTypeService, times(1)).getAllAllergens();
    }

    /** Test should return allergen by ID if found */
    @Test
    void getAllergenById_ValidId_ShouldReturnAllergen() {
        when(allergenTypeService.getAllergenById(VALID_ID)).thenReturn(Optional.of(allergen1));

        ResponseEntity<AllergenType> response = allergenTypeController.getAllergenById(VALID_ID);

        assertEquals(HTTP_OK, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Peanuts", response.getBody().getAllergenName());
        verify(allergenTypeService, times(1)).getAllergenById(VALID_ID);
    }

    /** Test should return 404 when allergen not found */
    @Test
    void getAllergenById_InvalidId_ShouldReturnNotFound() {
        when(allergenTypeService.getAllergenById(INVALID_ID)).thenReturn(Optional.empty());

        ResponseEntity<AllergenType> response = allergenTypeController.getAllergenById(INVALID_ID);

        assertEquals(HTTP_NOT_FOUND, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(allergenTypeService, times(1)).getAllergenById(INVALID_ID);
    }

    /** Test should create and return allergen */
    @Test
    void createAllergen_ShouldReturnCreatedAllergen() {
        when(allergenTypeService.saveAllergen(allergen1)).thenReturn(allergen1);

        AllergenType result = allergenTypeController.createAllergen(allergen1);

        assertNotNull(result);
        assertEquals("Peanuts", result.getAllergenName());
        verify(allergenTypeService, times(1)).saveAllergen(allergen1);
    }

    /** Test should delete allergen and return 204 */
    @Test
    void deleteAllergen_ShouldReturnNoContent() {
        doNothing().when(allergenTypeService).deleteAllergen(VALID_ID);

        ResponseEntity<Void> response = allergenTypeController.deleteAllergen(VALID_ID);

        assertEquals(HTTP_NO_CONTENT, response.getStatusCodeValue());
        verify(allergenTypeService, times(1)).deleteAllergen(VALID_ID);
    }
}
