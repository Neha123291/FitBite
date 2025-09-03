import 'package:fitbite/Bloc/Environment/environment.dart';

class Dev extends EnvironmentVariables{
  @override
  String mode = "dev";

  @override
  bool prod = false;

  // Change to Localhost if you wish to work on localhost
  @override
  String endPoint = "http://192.168.5.45:8073/";


}
