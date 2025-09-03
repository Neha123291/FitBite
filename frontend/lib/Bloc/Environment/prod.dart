

import 'environment.dart';

class Prod extends EnvironmentVariables{
  @override
  String mode = "release" ;

  @override
  bool prod = false;

  @override
  String endPoint = "http://ec2-52-60-148-100.ca-central-1.compute.amazonaws.com:8099/";


}
