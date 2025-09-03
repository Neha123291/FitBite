package com.applaud.fitbite.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nutritional_information")
@Data
public class NutritionalInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String itemId;

    private String calories;
    private String totalFat;
    private String saturatedFat;
    private String transFat;
    private String cholesterol;
    private String sodium;
    private String totalCarbohydrates;
    private String dietaryFiber;
    private String sugars;
    private String protein;
    private String vitaminA;
    private String vitaminC;
    private String calcium;
    private String iron;
}
