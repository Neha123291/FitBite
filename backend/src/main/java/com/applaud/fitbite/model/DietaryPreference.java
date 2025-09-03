package com.applaud.fitbite.model;

import jakarta.persistence.*;

@Entity
@Table(name = "dietary_preference")
public class DietaryPreference {

    @Id
    @Column(nullable = false, length = 200)
    private String dietId;

    @Column(nullable = false, length = 100)
    private String dietName;

    /**Getter and Setter for dietId
     *
     * @return
     */
    public String getDietId() {
        return dietId;
    }

    public void setDietId(String dietId) {
        this.dietId = dietId;
    }

    // Getter and Setter for dietName
    public String getDietName() {
        return dietName;
    }

    public void setDietName(String dietName) {
        this.dietName = dietName;
    }

}
