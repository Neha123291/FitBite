import 'dart:math';

import 'package:fitbite/Bloc/Models/CaloricBurnData.dart';
import 'package:fitbite/Bloc/Models/StepData.dart';

import '../Models/StepTimestamp.dart';

List<StepData> accumulateStepsWithRelativeMinutes(
    List<StepData> stepsData, int startTime) {
  Map<int, StepData> stepsPerMinute = {};
  int startMinute = startTime ~/ 60000; // Convert start time to minute

  for (var entry in stepsData) {
    int minute = entry.timeStamp ~/ 60000; // Convert timestamp to minute
    int relativeMinute =
        minute - startMinute; // Compute minute offset from start

    DateTime dateTime = DateTime.fromMillisecondsSinceEpoch(startMinute * 60000).toUtc().add(Duration(minutes: relativeMinute));
    stepsPerMinute[relativeMinute] = StepData((stepsPerMinute[relativeMinute]?.steps ?? 0) + entry.steps, dateTime.millisecondsSinceEpoch);
        // (stepsPerMinute[relativeMinute] ?? 0) + entry.steps;
  }
  return stepsPerMinute.entries
      .map((entry) => StepData(entry.value.steps, entry.value.timeStamp))
      .toList();
}

List<StepData> sampleStepData() {
  int startTime = DateTime.now().millisecondsSinceEpoch - (5 * 60000);
  int now = DateTime.now().millisecondsSinceEpoch;

  List<StepData> stepsData = [
    StepData(10, now - (4 * 60000) + 30000),
    StepData(5, now - (4 * 60000) + 50000),
    StepData(7, now - (3 * 60000) + 10000),
    StepData(8, now - (3 * 60000) + 40000),
    StepData(12, now - (1 * 60000)),
  ];

  return accumulateStepsWithRelativeMinutes(stepsData, startTime);
}

List<StepData> generateStepData(int count, int minutes) {
  int startTime = DateTime.now().millisecondsSinceEpoch - (5 * 60000);
  Random random = Random();
  List<StepData> stepsData = [];


  for (int i = 0; i < count; i++) {
    int minuteOffset = random.nextInt(minutes); // Random minute within range
    int secondOffset =
        random.nextInt(60000); // Random millisecond within the minute
    int timestamp = startTime + (minuteOffset * 60000) + secondOffset;

    int steps = random.nextInt(20) + 1; // Random steps between 1 and 20
    stepsData.add(StepData(steps, timestamp));
  }

  return stepsData;
}

List<CaloricData> computeCaloriesPerMinute({
  required List<StepData> stepsPerMinute,
  required double MET,
  required int weight,
  required int avgStepsPerMinute
}) {

  List<CaloricData> caloriesBurned = [];


  for (var entry in stepsPerMinute) {
    double calorieBurn =
        (MET * weight / 60) * (entry.steps * 0.05);
    caloriesBurned.add(CaloricData(
        double.parse(calorieBurn.toStringAsFixed(2)), entry.timeStamp));
  }

  return caloriesBurned;
}

List<StepTimestamp> generateStepTimestamps(int count) {
  List<StepTimestamp> stepTimestamps = [];
  Random random = Random();
  DateTime now = DateTime.now()
      .subtract(Duration(hours: count * 2)); // Start from an earlier time

  for (int i = 0; i < count; i++) {
    int stepCount =
        random.nextInt(1000) + 100; // Random steps between 100 and 1100
    DateTime start =
        now.add(Duration(hours: i * 2)); // Increasing time intervals
    DateTime end = start.add(Duration(
        minutes: random.nextInt(60) + 10)); // Duration between 10-70 min

    stepTimestamps.add(StepTimestamp(
      steps: stepCount,
      startTime: start,
      endTime: end,
    ));
  }
  return stepTimestamps;
}

void main() {
  List<StepTimestamp> data = generateStepTimestamps(20);

  print(data);

  // int startTime = DateTime.now().millisecondsSinceEpoch - (10 * 60000);
  // List<StepData> stepsData = generateStepData(200, 10);
  //
  // stepsData = accumulateStepsWithRelativeMinutes(stepsData, startTime);
  //
  // List<CaloricData> caloriesPerMinute = computeCaloriesPerMinute(
  //     stepsPerMinute: stepsData, MET: 4.3, weight: 82.2);
  //
  // print(caloriesPerMinute);
}
