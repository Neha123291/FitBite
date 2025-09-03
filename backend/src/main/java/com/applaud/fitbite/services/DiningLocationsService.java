package com.applaud.fitbite.services;

import com.applaud.fitbite.model.DiningLocation;
import com.applaud.fitbite.repository.DiningLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing dining locations.
 *
 * @service Provides methods for business logic related to dining locations.
 */
@Service
public class DiningLocationsService {

    @Autowired
    private DiningLocationRepository diningLocationRepository;

    /**
     * Retrieves all dining locations from the database.
     *
     * @return A list of {@code DiningLocations} objects.
     */
    public List<DiningLocation> getAllLocations() {
        return diningLocationRepository.findAll();
    }

    /**
     * Finds a dining location by its ID.
     *
     * @param id The ID of the dining location to retrieve.
     * @return An {@code Optional} containing the dining location if found.
     */
    public Optional<DiningLocation> getLocationById(Integer id) {
        return diningLocationRepository.findById(id);
    }

    /**
     * Saves a new or updated dining location in the database.
     *
     * @param location The {@code DiningLocations} object to save.
     * @return The saved {@code DiningLocations} object.
     */
    public DiningLocation saveLocation(DiningLocation location) {
        return diningLocationRepository.save(location);
    }

    /**
     * Deletes a dining location by its ID.
     *
     * @param id The ID of the dining location to delete.
     */
    public void deleteLocation(Integer id) {
        diningLocationRepository.deleteById(id);
    }
}
