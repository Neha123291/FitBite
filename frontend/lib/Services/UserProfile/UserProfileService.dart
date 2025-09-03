// UserProfileService.dart
import 'dart:convert';
import 'package:fitbite/Bloc/Models/UserProfileResponse.dart';
import 'package:fitbite/Services/UserProfile/IUserProfileService.dart';
import 'package:fitbite/Bloc/Models/UserProfileRequest.dart';


class UserProfileService extends IUserProfileService {
  String path = "user-profiles";

  @override
  Future<UserProfileResponse> create(UserProfileRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<UserProfileResponse> delete(UserProfileRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<UserProfileResponse> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<UserProfileResponse> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<UserProfileResponse>> list() {
    throw UnimplementedError();
  }

  @override
  Future<UserProfileResponse> update(UserProfileRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<UserProfileResponse> getUserProfile(int userId) async {
    final response = await api.get(
      Uri.parse("${endpoint}$path/$userId"), // Double-check this URL!
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      return UserProfileResponse.fromJson(json.decode(response.body));
    } else {
      throw Exception(
          "Failed to load user profile. Status: ${response.statusCode}, Body: ${response.body}"); // More detail!
    }
  }

  @override
  Future<UserProfileResponse> updateUserProfile(
      int userId, UserProfileRequest request) async {
    final response = await api.put(
      Uri.parse("${endpoint}$path/update/$userId"),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(request.toJson()),
    );

    if (response.statusCode == 200) {
      return UserProfileResponse.fromJson(json.decode(response.body));
    } else {
      throw Exception(
          "Failed to update user profile. Status code: ${response.statusCode}, Body: ${response.body}");
    }
  }
}