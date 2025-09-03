package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.Feedback;
import com.applaud.fitbite.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for managing feedback.
 *
 * @apiNote Provides endpoints to create and retrieve feedback.
 */

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackRepository feedbackRepository;

    /**
     * Creates a new feedback.
     *
     * @param feedback The {@code Feedback} object to create.
     * @return The created {@code Feedback} object.
     */

    @PostMapping("/create")
    public Feedback createFeedback(@RequestBody Feedback feedback) {
        if (feedback.getTimestamp() == null) {
            feedback.setTimestamp(LocalDateTime.now());
        }
        return feedbackRepository.save(feedback);
    }

    /**
     * Retrieves feedback for a specific menu item.
     *
     * @param menuItemId The ID of the menu item to retrieve feedback for.
     * @return A list of {@code Feedback} objects.
     */

    @GetMapping("/getMenuItem/{menuItemId}")
    public List<Feedback> getFeedbackForMenuItem(@PathVariable String menuItemId) {
        return feedbackRepository.findByMenuItem_ItemId(menuItemId);
    }
}
