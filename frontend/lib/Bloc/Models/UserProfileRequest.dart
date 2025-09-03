class UserProfileRequest {
  final int userId;
  final String? bannerId;
  final String? dateOfBirth;
  final String fullName;
  final String? gender;
  final double? heightCm;
  final String? profileImage;
  final double? weightLbs;
  final String email;

  UserProfileRequest({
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

  Map<String, dynamic> toJson() {
    return {
      "userId": userId,
      "bannerId": bannerId,
      "dateOfBirth": dateOfBirth,
      "fullName": fullName,
      "gender": gender,
      "heightCm": heightCm,
      "profileImage": profileImage,
      "weightLbs": weightLbs,
      "email": email,
    };
  }
}