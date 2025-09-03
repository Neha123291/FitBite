package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.DietaryPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DietaryPreferenceRepository extends JpaRepository<DietaryPreference, Integer> {
}
