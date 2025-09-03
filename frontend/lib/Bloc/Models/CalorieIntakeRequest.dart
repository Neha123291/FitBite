class CalorieIntakeRequest {
  final int userId;
  final String startDate;
  final String endDate;

  CalorieIntakeRequest({
    required this.userId,
    required this.startDate,
    required this.endDate,
  });

  Map<String, dynamic> toJson() {
    return {
      'userId': userId,
      'startDate': startDate,
      'endDate': endDate,
    };
  }
}