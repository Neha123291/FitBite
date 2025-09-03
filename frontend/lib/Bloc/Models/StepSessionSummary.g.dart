// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'StepSessionSummary.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

StepSessionSummary _$StepSessionSummaryFromJson(Map<String, dynamic> json) =>
    StepSessionSummary(
      totalSteps: (json['totalSteps'] as num).toInt(),
      totalDurationMinutes: (json['totalDurationMinutes'] as num).toInt(),
      totalDistanceMeters: (json['totalDistanceMeters'] as num).toDouble(),
      totalCaloriesBurned: (json['totalCaloriesBurned'] as num).toDouble(),
    );

Map<String, dynamic> _$StepSessionSummaryToJson(StepSessionSummary instance) =>
    <String, dynamic>{
      'totalSteps': instance.totalSteps,
      'totalDurationMinutes': instance.totalDurationMinutes,
      'totalDistanceMeters': instance.totalDistanceMeters,
      'totalCaloriesBurned': instance.totalCaloriesBurned,
    };
