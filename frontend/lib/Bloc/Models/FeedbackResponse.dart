import 'package:fitbite/Bloc/Models/MenuItemResponse.dart';
import 'package:fitbite/Bloc/Models/UserProfileResponse.dart';

class FeedbackResponse {
  final int id;
  final MenuItemResponse menuItem;
  final UserProfileResponse user;
  final int rating;
  final String feedbackText;
  final String timestamp;

  FeedbackResponse({
    required this.id,
    required this.menuItem,
    required this.user,
    required this.rating,
    required this.feedbackText,
    required this.timestamp,
  });

  factory FeedbackResponse.fromJson(Map<String, dynamic> json) {
    Map<String, dynamic> userData = json['user'] as Map<String, dynamic>;

    return FeedbackResponse(
      id: json['id'] as int,
      menuItem: MenuItemResponse.fromJson(json['menuItem']),
      user: UserProfileResponse(
        userId: userData['id'] as int,
        fullName: userData['username']?.toString() ?? "Unknown",
        email: userData['email']?.toString() ?? "N/A",
      ),
      rating: json['rating'] as int,
      feedbackText: json['feedbackText']?.toString() ?? "",
      timestamp: json['timestamp']?.toString() ?? "",
    );
  }

  Map<String, dynamic> toJson() {
    final Map<String, dynamic> userData = {
      'id': user.userId,
      'username': user.fullName,
      'email': user.email,
    };
    return {
      'id': id,
      'menuItem': menuItem,
      'user': userData,
      'rating': rating,
      'feedbackText': feedbackText,
      'timestamp': timestamp,
    };
  }
}
