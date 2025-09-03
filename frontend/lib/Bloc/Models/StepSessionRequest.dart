import 'package:json_annotation/json_annotation.dart';

part 'StepSessionRequest.g.dart';

// Data model for step session request
@JsonSerializable()
class StepSessionRequest {
  final int userId;
  final String sessionStart;
  final String? sessionEnd;
  final int totalSteps;
  final int durationMinutes;
  final double? distanceMeters;
  final double? caloriesBurned;

  StepSessionRequest({
    required this.userId,
    required this.sessionStart,
    this.sessionEnd,
    required this.totalSteps,
    required this.durationMinutes,
    this.distanceMeters,
    this.caloriesBurned,
  });

  factory StepSessionRequest.fromJson(Map<String, dynamic> json) =>
      _$StepSessionRequestFromJson(json);
  Map<String, dynamic> toJson() => _$StepSessionRequestToJson(this);
}