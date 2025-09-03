import 'package:fitbite/Bloc/Models/SignUpRequest.dart';
import 'package:fitbite/Bloc/Models/SignUpResponse.dart';
import 'package:fitbite/Services/IService.dart';

abstract class ISignUpService extends IService<SignUpResponse, SignUpRequest> {}