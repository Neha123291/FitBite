package com.applaud.fitbite.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "user_calorie_details")
public class UserCalorieDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false)
    private UserProfile userProfile;

    @Column(name = "date", nullable = true)
    private LocalDate date;

    @Column(name = "total_calorie", nullable = true)
    private Double totalCalorie;

    @Column(name = "meal_type", nullable = true)
    private String mealType;

    @ManyToMany
    @JoinTable(
            name = "user_calorie_menu",
            joinColumns = @JoinColumn(name = "user_calorie_id"),
            inverseJoinColumns = @JoinColumn(name = "item_id")
    )
    private Set<MenuItem> menuItems;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getTotalCalorie() {
        return totalCalorie;
    }

    public void setTotalCalorie(Double totalCalorie) {
        this.totalCalorie = totalCalorie;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public Set<MenuItem> getMenuItems() {
        return menuItems;
    }

    public void setMenuItems(Set<MenuItem> menuItems) {
        this.menuItems = menuItems;
    }
}