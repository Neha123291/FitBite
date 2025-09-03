import 'package:fitbite/Bloc/Models/SignInRequest.dart';
import 'package:fitbite/Bloc/Models/SignInResult.dart';
import 'package:fitbite/Services/IService.dart';

abstract class ISignInService extends IService<SignInResult, SignInRequest> {
  Future<Map<String, dynamic>> authenticate(SignInRequest request);
}