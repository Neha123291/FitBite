package com.applaud.fitbite.model;

import jakarta.persistence.*;

/**
 * Entity representing allergen types.
 *
 * @entity Maps to the {@code allergen_types} table in the database.
 */
@Entity
@Table(name = "allergen_type")
public class AllergenType {

    @Id
//    private Integer allergenId;
    @Column(nullable = false, length = 200)
    private String allergenId;


    @Column(nullable = false, length = 100)
    private String allergenName;

    /**Getters and Setters
     *
     */
    public String getAllergenId() {
        return allergenId;
    }

    public void setAllergenId(String allergenId) {
        this.allergenId = allergenId;
    }

    public String getAllergenName() {
        return allergenName;
    }

    public void setAllergenName(String allergenName) {
        this.allergenName = allergenName;
    }


}
