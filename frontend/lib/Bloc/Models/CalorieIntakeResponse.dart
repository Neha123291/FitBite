class CalorieIntakeResponse {
  final int userId;
  final double totalCalories;

  CalorieIntakeResponse({required this.userId, required this.totalCalories});

  factory CalorieIntakeResponse.fromJson(Map<String, dynamic> json) {
    return CalorieIntakeResponse(
      userId: json['userId'] as int,
      totalCalories: (json['totalCalories'] as num).toDouble(),
    );
  }

}