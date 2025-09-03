package com.applaud.fitbite.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing feedback.
 *
 * Maps to the {@code feedback} table in the database.
 */

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private MenuItem menuItem;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String feedbackText;

    private LocalDateTime timestamp;

    public Feedback() {
    }

    public Feedback(MenuItem menuItem, User user, int rating, String feedbackText, LocalDateTime timestamp) {
        this.menuItem = menuItem;
        this.user = user;
        this.rating = rating;
        this.feedbackText = feedbackText;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}