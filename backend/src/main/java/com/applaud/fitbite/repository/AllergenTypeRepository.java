package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.AllergenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@code AllergenTypes}.
 *
 * @interface Provides CRUD operations for allergen types.
 */
@Repository
public interface AllergenTypeRepository extends JpaRepository<AllergenType, Integer> {
}
