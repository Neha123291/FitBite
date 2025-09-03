import 'package:fitbite/Bloc/Environment/prod.dart';

import 'dev.dart';

abstract class EnvironmentVariables {
  abstract String mode;
  abstract bool prod;

  abstract String endPoint;

  final String assetEndpoint = "https://dal.campusdish.com/LocationsAndMenus/";
}

class Environment {
  static EnvironmentVariables envVar = Prod();

  static checkDebugMode() {
    assert(() {
      // envVar = Dev();
      return true;
    }());
  }
}
