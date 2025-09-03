class MealEntryRequest {
  final int? userId;
  final String date;
  final String mealType;
  final double? totalCalorie;
  final List<String>? itemNames;

  MealEntryRequest({
    this.userId,
    required this.date,
    required this.mealType,
    this.totalCalorie,
    this.itemNames,
  });

  Map<String, dynamic> toJson() {
    return {
      'userId': userId,
      'date': date,
      'mealType': mealType,
      'totalCalorie': totalCalorie,
      'itemNames': itemNames,
    };
  }
}