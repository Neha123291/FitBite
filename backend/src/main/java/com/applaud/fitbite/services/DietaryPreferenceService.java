package com.applaud.fitbite.services;

import com.applaud.fitbite.model.DietaryPreference;
import com.applaud.fitbite.repository.DietaryPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DietaryPreferenceService {

    @Autowired
    private DietaryPreferenceRepository dietaryPreferenceRepository;

    public List<DietaryPreference> getAllDiets() {
        return dietaryPreferenceRepository.findAll();
    }

    public Optional<DietaryPreference> getDietById(Integer id) {
        return dietaryPreferenceRepository.findById(id);
    }

    public DietaryPreference saveDiet(DietaryPreference diet) {
        return dietaryPreferenceRepository.save(diet);
    }

    public void deleteDiet(Integer id) {
        dietaryPreferenceRepository.deleteById(id);
    }
}
