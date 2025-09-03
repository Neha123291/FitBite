package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.MealPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@code MealPeriods}.
 *
 * @interface Provides CRUD operations for meal periods.
 */
@Repository
public interface MealPeriodRepository extends JpaRepository<MealPeriod, Integer> {
}
