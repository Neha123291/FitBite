package com.applaud.fitbite.dto;

public class NutritionalInformationDTO {

    private String ingredients; // Moved to top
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

    // Constructor
    public NutritionalInformationDTO(String ingredients, Integer id, String itemId, String calories,
                                     String totalFat, String saturatedFat, String transFat, String cholesterol,
                                     String sodium, String totalCarbohydrates, String dietaryFiber, String sugars,
                                     String protein, String vitaminA, String vitaminC, String calcium, String iron) {
        this.ingredients = ingredients;
        this.id = id;
        this.itemId = itemId;
        this.calories = calories;
        this.totalFat = totalFat;
        this.saturatedFat = saturatedFat;
        this.transFat = transFat;
        this.cholesterol = cholesterol;
        this.sodium = sodium;
        this.totalCarbohydrates = totalCarbohydrates;
        this.dietaryFiber = dietaryFiber;
        this.sugars = sugars;
        this.protein = protein;
        this.vitaminA = vitaminA;
        this.vitaminC = vitaminC;
        this.calcium = calcium;
        this.iron = iron;
    }

    public NutritionalInformationDTO() {

    }

    // Getters and Setters
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getCalories() { return calories; }
    public void setCalories(String calories) { this.calories = calories; }

    public String getTotalFat() { return totalFat; }
    public void setTotalFat(String totalFat) { this.totalFat = totalFat; }

    public String getSaturatedFat() { return saturatedFat; }
    public void setSaturatedFat(String saturatedFat) { this.saturatedFat = saturatedFat; }

    public String getTransFat() { return transFat; }
    public void setTransFat(String transFat) { this.transFat = transFat; }

    public String getCholesterol() { return cholesterol; }
    public void setCholesterol(String cholesterol) { this.cholesterol = cholesterol; }

    public String getSodium() { return sodium; }
    public void setSodium(String sodium) { this.sodium = sodium; }

    public String getTotalCarbohydrates() { return totalCarbohydrates; }
    public void setTotalCarbohydrates(String totalCarbohydrates) { this.totalCarbohydrates = totalCarbohydrates; }

    public String getDietaryFiber() { return dietaryFiber; }
    public void setDietaryFiber(String dietaryFiber) { this.dietaryFiber = dietaryFiber; }

    public String getSugars() { return sugars; }
    public void setSugars(String sugars) { this.sugars = sugars; }

    public String getProtein() { return protein; }
    public void setProtein(String protein) { this.protein = protein; }

    public String getVitaminA() { return vitaminA; }
    public void setVitaminA(String vitaminA) { this.vitaminA = vitaminA; }

    public String getVitaminC() { return vitaminC; }
    public void setVitaminC(String vitaminC) { this.vitaminC = vitaminC; }

    public String getCalcium() { return calcium; }
    public void setCalcium(String calcium) { this.calcium = calcium; }

    public String getIron() { return iron; }
    public void setIron(String iron) { this.iron = iron; }
}
