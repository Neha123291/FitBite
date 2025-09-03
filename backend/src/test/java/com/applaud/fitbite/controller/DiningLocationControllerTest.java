package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.services.DiningLocationsService;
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
class DiningLocationControllerTest {

    private static final int VALID_ID = 1;
    private static final int INVALID_ID = 999;
    private static final int NOT_FOUND_STATUS = 404;
    private static final int OK_STATUS = 200;
    private static final int NO_CONTENT_STATUS = 204;

    @Mock
    private DiningLocationsService diningLocationsService;

    @InjectMocks
    private DiningLocationController diningLocationController;

    private DiningLocation testLocation;

    @BeforeEach
    void setUp() {
        testLocation = new DiningLocation();
        testLocation.setLocationId(VALID_ID);
        testLocation.setLocationName("Campus Cafe");
    }

    @Test
    void getAllLocations_ShouldReturnList() {
        List<DiningLocation> mockList = Arrays.asList(testLocation);
        when(diningLocationsService.getAllLocations()).thenReturn(mockList);

        List<DiningLocation> result = diningLocationController.getAllLocations();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Campus Cafe", result.get(0).getLocationName());
        verify(diningLocationsService, times(1)).getAllLocations();
    }

    @Test
    void getLocationById_ValidId_ShouldReturnDiningLocation() {
        when(diningLocationsService.getLocationById(VALID_ID)).thenReturn(Optional.of(testLocation));

        ResponseEntity<DiningLocation> response = diningLocationController.getLocationById(VALID_ID);

        assertEquals(OK_STATUS, response.getStatusCodeValue());
        assertEquals("Campus Cafe", response.getBody().getLocationName());
        verify(diningLocationsService, times(1)).getLocationById(VALID_ID);
    }

    @Test
    void getLocationById_InvalidId_ShouldReturnNotFound() {
        when(diningLocationsService.getLocationById(INVALID_ID)).thenReturn(Optional.empty());

        ResponseEntity<DiningLocation> response = diningLocationController.getLocationById(INVALID_ID);

        assertEquals(NOT_FOUND_STATUS, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(diningLocationsService, times(1)).getLocationById(INVALID_ID);
    }

    @Test
    void createLocation_ValidLocation_ShouldReturnSavedLocation() {
        when(diningLocationsService.saveLocation(testLocation)).thenReturn(testLocation);

        DiningLocation saved = diningLocationController.createLocation(testLocation);

        assertNotNull(saved);
        assertEquals("Campus Cafe", saved.getLocationName());
        verify(diningLocationsService, times(1)).saveLocation(testLocation);
    }

    @Test
    void deleteLocation_ValidId_ShouldReturnNoContent() {
        doNothing().when(diningLocationsService).deleteLocation(VALID_ID);

        ResponseEntity<Void> response = diningLocationController.deleteLocation(VALID_ID);

        assertEquals(NO_CONTENT_STATUS, response.getStatusCodeValue());
        verify(diningLocationsService, times(1)).deleteLocation(VALID_ID);
    }
}
