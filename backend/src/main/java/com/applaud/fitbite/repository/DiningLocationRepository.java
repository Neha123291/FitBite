package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.DiningLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@code DiningLocations}.
 *
 * @interface Provides CRUD operations for dining locations.
 */
@Repository
public interface DiningLocationRepository extends JpaRepository<DiningLocation, Integer> {

    DiningLocation getByLocationId(int locationId);
}
