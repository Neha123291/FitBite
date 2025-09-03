class FeedbackRequest {
  final String menuItemId;
  final int userId;
  final int rating;
  final String feedbackText;
  final String timestamp;

  FeedbackRequest({
    required this.menuItemId,
    required this.userId,
    required this.rating,
    required this.feedbackText,
    required this.timestamp,
  });

  Map<String, dynamic> toJson() {
    return {
      "menuItem": {"itemId": menuItemId},
      "user": {"id": userId},
      "rating": rating,
      "feedbackText": feedbackText,
      "timestamp": timestamp,
    };
  }
}
