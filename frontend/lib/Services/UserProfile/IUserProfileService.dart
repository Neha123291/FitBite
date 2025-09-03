import '../../Bloc/Models/UserProfileResponse.dart';
import 'package:fitbite/Bloc/Models/UserProfileRequest.dart';
import 'package:fitbite/Services/IService.dart';

abstract class IUserProfileService
    extends IService<UserProfileResponse, UserProfileRequest> {
  Future<UserProfileResponse> getUserProfile(int userId);
  Future<UserProfileResponse> updateUserProfile(
      int userId, UserProfileRequest request);
}