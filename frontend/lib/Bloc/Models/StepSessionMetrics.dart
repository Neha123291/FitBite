import 'dart:math';

import 'package:fitbite/Bloc/Models/StepData.dart';

class StepSessionMetrics {
  List<StepData> stepPeriods;

  int total = 0;
  int minStep = 0;
  int maxStep = 0;
  int avgStep = 0;

  double stride;


  String get distanceString {
    if(distance >= 1000){
      return "${distance / 1000} KM";
    }
    return "$distance M";
  }

  double get distance {
    return double.parse(
        ((total.toDouble() * stride)).toStringAsFixed(2));
  }

  StepSessionMetrics({required this.stepPeriods, required this.stride}) {
    compute();
  }

  void compute() {
    _computeTotalSteps();

  }

  void _computeTotalSteps() {
    List<int> steps = stepPeriods.map((item) => item.steps).toList();
    if (steps.isEmpty) {
      return;
    }
    total = steps.reduce((s1, s2) => s1 + s2);
    minStep = steps.reduce(min);
    maxStep = steps.reduce(max);
    avgStep = total ~/ steps.length;
  }
}
