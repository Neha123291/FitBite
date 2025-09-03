package com.applaud.fitbite.services;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.repository.DiningLocationRepository;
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
class DiningLocationsServiceTest {

    @Mock
    private DiningLocationRepository diningLocationRepository;

    @InjectMocks
    private DiningLocationsService diningLocationsService;

    private DiningLocation mockLocation;

    private static final int VALID_LOCATION_ID = 1;
    private static final int INVALID_LOCATION_ID = 999;

    @BeforeEach
    void setUp() {
        mockLocation = new DiningLocation();
        mockLocation.setLocationId(VALID_LOCATION_ID);
        mockLocation.setLocationName("Main Cafeteria");
    }

    /** Test should return all dining locations */
    @Test
    void getAllLocations_ShouldReturnAllDiningLocations() {
        List<DiningLocation> mockList = Arrays.asList(mockLocation);
        when(diningLocationRepository.findAll()).thenReturn(mockList);

        List<DiningLocation> result = diningLocationsService.getAllLocations();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Main Cafeteria", result.get(0).getLocationName());

        verify(diningLocationRepository, times(1)).findAll();
    }

    /** Test should return location by ID if found */
    @Test
    void getLocationById_ValidId_ShouldReturnLocation() {
        when(diningLocationRepository.findById(VALID_LOCATION_ID)).thenReturn(Optional.of(mockLocation));

        Optional<DiningLocation> result = diningLocationsService.getLocationById(VALID_LOCATION_ID);

        assertTrue(result.isPresent());
        assertEquals("Main Cafeteria", result.get().getLocationName());

        verify(diningLocationRepository, times(1)).findById(VALID_LOCATION_ID);
    }

    /** Test should return empty when ID is not found */
    @Test
    void getLocationById_InvalidId_ShouldReturnEmpty() {
        when(diningLocationRepository.findById(INVALID_LOCATION_ID)).thenReturn(Optional.empty());

        Optional<DiningLocation> result = diningLocationsService.getLocationById(INVALID_LOCATION_ID);

        assertFalse(result.isPresent());
        verify(diningLocationRepository, times(1)).findById(INVALID_LOCATION_ID);
    }

    /** Test should save and return the dining location */
    @Test
    void saveLocation_ShouldReturnSavedLocation() {
        when(diningLocationRepository.save(mockLocation)).thenReturn(mockLocation);

        DiningLocation saved = diningLocationsService.saveLocation(mockLocation);

        assertNotNull(saved);
        assertEquals("Main Cafeteria", saved.getLocationName());

        verify(diningLocationRepository, times(1)).save(mockLocation);
    }

    /** Test should delete the location by ID */
    @Test
    void deleteLocation_ShouldInvokeDeleteMethod() {
        diningLocationsService.deleteLocation(VALID_LOCATION_ID);
        verify(diningLocationRepository, times(1)).deleteById(VALID_LOCATION_ID);
    }
}
