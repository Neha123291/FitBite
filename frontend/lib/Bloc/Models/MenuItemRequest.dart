class MenuItemRequest {
  final int locationId;
  final int mealPeriodId;
  final String date; // Add date field

  MenuItemRequest({
    required this.locationId,
    required this.mealPeriodId,
    required this.date,
  });

  Map<String, String> toJson() => {
    "locationId": locationId.toString(),
    "mealPeriodId": mealPeriodId.toString(),
    "date": date, // No need to convert, already a String
  };
}