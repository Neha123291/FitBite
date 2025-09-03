package com.applaud.fitbite.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "menu_item")
@Getter
@Setter
@NoArgsConstructor
public class MenuItem {

    @Id
    @Column(nullable = false, length = 100)
    private String itemId;

    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    @JsonIgnore
    private DiningLocation diningLocation;

    @Column(nullable = true)
    private Integer mealPeriodId;

    @Column(nullable = false, length = 255)
    private String itemName;

    @Column(columnDefinition = "TEXT")
    private String itemDescription;

    @Column(columnDefinition = "TEXT")
    private String itemShortDesc;

    @Column(length = 500)
    private String itemImageUrl;

    @Column(precision = 6, scale = 2)
    private BigDecimal price;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "nutritional_information_id")
    @JsonIgnore
    private NutritionalInformation nutritionalInformation;

    @ManyToMany
    @JoinTable(
            name = "item_allergens",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id")
    )
    @JsonIgnore
    private List<AllergenType> allergens;

    @ManyToMany
    @JoinTable(
            name = "item_dietary_preferences",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "diet_id")
    )
    @JsonIgnore
    private List<DietaryPreference> dietaryPreferences;

    @Column(nullable = false, columnDefinition = "TINYINT(1)")
    private boolean isGlutenFree = false;

    @Column(nullable = false, columnDefinition = "TINYINT(1)")
    private boolean isVegan = false;

    @Column(nullable = false, columnDefinition = "TINYINT(1)")
    private boolean isVegetarian = false;

    @Column(nullable = true)
    private LocalDate assignedDate;

    // Custom setters to handle default behavior
    public void setGlutenFree(boolean glutenFree) {
        isGlutenFree = glutenFree ? Boolean.TRUE : Boolean.FALSE;
    }

    public void setVegan(boolean vegan) {
        isVegan = vegan ? Boolean.TRUE : Boolean.FALSE;
    }

    public void setVegetarian(boolean vegetarian) {
        isVegetarian = vegetarian ? Boolean.TRUE : Boolean.FALSE;
    }
}
