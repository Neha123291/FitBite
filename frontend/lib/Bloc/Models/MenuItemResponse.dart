class MenuItemResponse {
  final String itemId;
  final int mealPeriodId;
  final String itemName;
  final String itemDescription;
  final String itemShortDesc;
  final String itemImageUrl;
  final int? price; // Make price nullable
  final bool vegan; // Add vegan
  final bool vegetarian; // Add vegetarian
  final bool glutenFree; // Add glutenFree

  MenuItemResponse({
    required this.itemId,
    required this.mealPeriodId,
    required this.itemName,
    required this.itemDescription,
    required this.itemShortDesc,
    required this.itemImageUrl,
    this.price,
    required this.vegan,
    required this.vegetarian,
    required this.glutenFree,
  });

  factory MenuItemResponse.fromJson(Map<String, dynamic> json) {
    return MenuItemResponse(
      itemId: json['itemId'],
      mealPeriodId: json['mealPeriodId'] ?? 0,
      itemName: json['itemName'] ?? '',
      itemDescription: json['itemDescription'] ?? "", // Handle null
      itemShortDesc: json['itemShortDesc'] ?? "", // Handle null
      itemImageUrl: json['itemImageUrl'] ?? "", // Handle null
      price: json['price'], // Keep as nullable int
      vegan: json['vegan'] ?? false, // Default to false if null
      vegetarian: json['vegetarian'] ?? false, // Default to false if null
      glutenFree: json['glutenFree'] ?? false, // Default to false if null
    );
  }
}