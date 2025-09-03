class NutritionalInformationResponse {
  final int id;
  final String itemId;
  final String ingredients;
  final String calories;
  final String totalFat;
  final String saturatedFat;
  final String transFat;
  final String cholesterol;
  final String sodium;
  final String totalCarbohydrates;
  final String dietaryFiber;
  final String sugars;
  final String? protein;
  final String vitaminA;
  final String vitaminC;
  final String calcium;
  final String iron;

  // Constructor
  NutritionalInformationResponse(
      this.id,
      this.itemId,
      String? ingredients, // Nullable input for validation
      this.calories,
      this.totalFat,
      this.saturatedFat,
      this.transFat,
      this.cholesterol,
      this.sodium,
      this.totalCarbohydrates,
      this.dietaryFiber,
      this.sugars,
      this.protein,
      this.vitaminA,
      this.vitaminC,
      this.calcium,
      this.iron)
      : ingredients = (ingredients == null || ingredients.trim().isEmpty) ? "Not Available" : ingredients;

  // JSON Deserialization (From API Response)
  NutritionalInformationResponse.fromJson(Map<String, dynamic> json)
      : id = json['id'],
        itemId = json['itemId'],
        ingredients = (json['ingredients'] == null || json['ingredients'].trim().isEmpty)
            ? "Not Available"
            : json['ingredients'],
        calories = json['calories'],
        totalFat = json['totalFat'],
        saturatedFat = json['saturatedFat'],
        transFat = json['transFat'],
        cholesterol = json['cholesterol'],
        sodium = json['sodium'],
        totalCarbohydrates = json['totalCarbohydrates'],
        dietaryFiber = json['dietaryFiber'],
        sugars = json['sugars'],
        protein = json['protein'],
        vitaminA = json['vitaminA'],
        vitaminC = json['vitaminC'],
        calcium = json['calcium'],
        iron = json['iron'];

  // JSON Serialization (To API Request)
  Map<String, dynamic> toJson() => {
    'id': id,
    'itemId': itemId,
    'ingredients': ingredients,
    'calories': calories,
    'totalFat': totalFat,
    'saturatedFat': saturatedFat,
    'transFat': transFat,
    'cholesterol': cholesterol,
    'sodium': sodium,
    'totalCarbohydrates': totalCarbohydrates,
    'dietaryFiber': dietaryFiber,
    'sugars': sugars,
    'protein': protein,
    'vitaminA': vitaminA,
    'vitaminC': vitaminC,
    'calcium': calcium,
    'iron': iron,
  };

  // Pretty JSON for UI Display
  Map<String, String> toPrettyJson() {
    return {
      'Ingredients': ingredients,
      'Calories': '$calories kcal',
      'Total Fat': '$totalFat g',
      'Saturated Fat': '$saturatedFat g',
      'Trans Fat': '$transFat g',
      'Cholesterol': '$cholesterol mg',
      'Sodium': '$sodium mg',
      'Total Carbohydrates': '$totalCarbohydrates g',
      'Dietary Fiber': '$dietaryFiber g',
      'Sugars': '$sugars g',
      'Protein': '${protein ?? '0'} g',
      'Vitamin A': '$vitaminA % DV',
      'Vitamin C': '$vitaminC % DV',
      'Calcium': '$calcium % DV',
      'Iron': '$iron % DV'
    };
  }
}