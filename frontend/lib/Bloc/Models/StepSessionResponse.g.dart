// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'StepSessionResponse.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

StepSessionResponse _$StepSessionResponseFromJson(Map<String, dynamic> json) =>
    StepSessionResponse(
      sessionId: (json['sessionId'] as num).toInt(),
      userId: (json['userId'] as num).toInt(),
      sessionStart: json['sessionStart'] as String,
      sessionEnd: json['sessionEnd'] as String?,
      totalSteps: (json['totalSteps'] as num).toInt(),
      durationMinutes: (json['durationMinutes'] as num).toInt(),
      distanceMeters: (json['distanceMeters'] as num?)?.toDouble(),
      caloriesBurned: (json['caloriesBurned'] as num?)?.toDouble(),
    );

Map<String, dynamic> _$StepSessionResponseToJson(
        StepSessionResponse instance) =>
    <String, dynamic>{
      'sessionId': instance.sessionId,
      'userId': instance.userId,
      'sessionStart': instance.sessionStart,
      'sessionEnd': instance.sessionEnd,
      'totalSteps': instance.totalSteps,
      'durationMinutes': instance.durationMinutes,
      'distanceMeters': instance.distanceMeters,
      'caloriesBurned': instance.caloriesBurned,
    };
