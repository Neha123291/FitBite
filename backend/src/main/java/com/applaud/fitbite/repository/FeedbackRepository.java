package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@code Feedback}.
 *
 * @interface Provides CRUD operations for feedback.
 */

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByMenuItem_ItemId(String itemId);
}

