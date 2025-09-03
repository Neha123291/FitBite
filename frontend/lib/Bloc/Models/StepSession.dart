import 'package:fitbite/Bloc/Models/StepData.dart';

import 'StepTimestamp.dart';

class StepSession {
  final int durationInMinutes;
  final int userWeight; // Temp: user weight in kg
  final int userHeight; // Temp: user height in cm
  final DateTime sessionStart;
  DateTime? sessionEnd;
  List<StepTimestamp> stepPeriods;
  List<StepData> steps = [];

  double met;


  double get stride {
    return 0.413 * (userHeight / 100);
  }

  StepSession(
      {required this.durationInMinutes,
      required this.userWeight, // Temp
      required this.userHeight, // Temp
      this.sessionEnd,
      required this.stepPeriods,
      required this.met})
      : sessionStart = DateTime.now();
}
