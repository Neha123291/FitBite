class UserProfileResponse {
  final int userId;
  final String? bannerId;
  final String? dateOfBirth;
  final String fullName;
  final String? gender;
  final double? heightCm;
  final String? profileImage;
  final double? weightLbs;
  final String email;

  UserProfileResponse({
    required this.userId,
    this.bannerId,
    this.dateOfBirth,
    required this.fullName,
    this.gender,
    this.heightCm,
    this.profileImage,
    this.weightLbs,
    required this.email,
  });

  factory UserProfileResponse.fromJson(Map<String, dynamic> json) {
    return UserProfileResponse(
      userId: json['userId'] as int,  // Cast for safety
      bannerId: json['bannerId'] as String?, // Nullable, cast
      dateOfBirth: json['dateOfBirth'] as String?, // Nullable, cast
      fullName: json['fullName'] as String,  // Cast for safety
      gender: json['gender'] as String?, // Nullable, cast
      heightCm: (json['heightCm'] != null) ? (json['heightCm'] as num).toDouble() : null,
      profileImage: json['profileImage'] as String?, // Nullable, cast
      weightLbs: (json['weightLbs'] != null) ? (json['weightLbs'] as num).toDouble() : null,
      email: json['email'] as String,  // Cast for safety
    );
  }
}