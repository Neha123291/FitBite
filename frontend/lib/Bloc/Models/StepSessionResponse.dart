import 'package:json_annotation/json_annotation.dart';

part 'StepSessionResponse.g.dart';

// Data model for step session response
@JsonSerializable()
class StepSessionResponse {
  final int sessionId;
  final int userId;
  final String sessionStart;
  final String? sessionEnd;
  final int totalSteps;
  final int durationMinutes;
  final double? distanceMeters;
  final double? caloriesBurned;

  StepSessionResponse({
    required this.sessionId,
    required this.userId,
    required this.sessionStart,
    this.sessionEnd,
    required this.totalSteps,
    required this.durationMinutes,
    this.distanceMeters,
    this.caloriesBurned,
  });

  factory StepSessionResponse.fromJson(Map<String, dynamic> json) =>
      _$StepSessionResponseFromJson(json);
  Map<String, dynamic> toJson() => _$StepSessionResponseToJson(this);
}