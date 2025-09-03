
class MealEntryResponse {
  final bool success;
  final String message;
  final List<String> itemNames;

  MealEntryResponse({
    required this.success,
    required this.message,
    required this.itemNames,
  });

  factory MealEntryResponse.fromJson(Map<String, dynamic> json) {
    final dynamic data = json['data'];
    List<String> items = [];
    if (data != null && data is Map && data.containsKey('itemNames')) {

      final itemNamesList = data['itemNames'];
      if (itemNamesList is List) {
        items = itemNamesList.map((item) => item.toString()).toList();
      }

    }

    return MealEntryResponse(
      success: json['success'] as bool,
      message: json['message'] as String,
      itemNames: items, // Assign the list of names.
    );
  }

}

class MealCalorieResponse {
  final String meal;
  final String calories;

  MealCalorieResponse({required this.meal, required this.calories});

  factory MealCalorieResponse.fromJson(Map<String, dynamic> json) {
    return MealCalorieResponse(
      meal: json['meal'] as String,
      calories: json['calories'] as String,
    );
  }
  Map<String, dynamic> toJson() {
    return {
      'meal': meal,
      'calories': calories,
    };
  }
}