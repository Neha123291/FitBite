import 'package:json_annotation/json_annotation.dart';

part 'StepSessionSummary.g.dart';

// Data model for step session summary
@JsonSerializable()
class StepSessionSummary {
  final int totalSteps;
  final int totalDurationMinutes;
  final double totalDistanceMeters;
  final double totalCaloriesBurned;

  StepSessionSummary({
    required this.totalSteps,
    required this.totalDurationMinutes,
    required this.totalDistanceMeters,
    required this.totalCaloriesBurned,
  });

  factory StepSessionSummary.fromJson(Map<String, dynamic> json) =>
      _$StepSessionSummaryFromJson(json);
}