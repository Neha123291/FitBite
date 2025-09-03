package com.applaud.fitbite.services;

import com.applaud.fitbite.model.AllergenType;
import com.applaud.fitbite.repository.AllergenTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing allergen types.
 *
 * @service Provides methods for business logic related to allergen types.
 */
@Service
public class AllergenTypeService {

    @Autowired
    private AllergenTypeRepository allergenTypeRepository;

    /**
     * Retrieves all allergen types from the database.
     *
     * @return A list of {@code AllergenTypes} objects.
     */
    public List<AllergenType> getAllAllergens() {
        return allergenTypeRepository.findAll();
    }

    /**
     * Finds an allergen type by its ID.
     *
     * @param id The ID of the allergen type to retrieve.
     * @return An {@code Optional} containing the allergen type if found.
     */
    public Optional<AllergenType> getAllergenById(Integer id) {
        return allergenTypeRepository.findById(id);
    }

    /**
     * Saves a new or updated allergen type in the database.
     *
     * @param allergen The {@code AllergenTypes} object to save.
     * @return The saved {@code AllergenTypes} object.
     */
    public AllergenType saveAllergen(AllergenType allergen) {
        return allergenTypeRepository.save(allergen);
    }

    /**
     * Deletes an allergen type by its ID.
     *
     * @param id The ID of the allergen type to delete.
     */
    public void deleteAllergen(Integer id) {
        allergenTypeRepository.deleteById(id);
    }
}
