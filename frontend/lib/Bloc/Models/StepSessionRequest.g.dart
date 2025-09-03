// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'StepSessionRequest.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

StepSessionRequest _$StepSessionRequestFromJson(Map<String, dynamic> json) =>
    StepSessionRequest(
      userId: (json['userId'] as num).toInt(),
      sessionStart: json['sessionStart'] as String,
      sessionEnd: json['sessionEnd'] as String?,
      totalSteps: (json['totalSteps'] as num).toInt(),
      durationMinutes: (json['durationMinutes'] as num).toInt(),
      distanceMeters: (json['distanceMeters'] as num?)?.toDouble(),
      caloriesBurned: (json['caloriesBurned'] as num?)?.toDouble(),
    );

Map<String, dynamic> _$StepSessionRequestToJson(StepSessionRequest instance) =>
    <String, dynamic>{
      'userId': instance.userId,
      'sessionStart': instance.sessionStart,
      'sessionEnd': instance.sessionEnd,
      'totalSteps': instance.totalSteps,
      'durationMinutes': instance.durationMinutes,
      'distanceMeters': instance.distanceMeters,
      'caloriesBurned': instance.caloriesBurned,
    };
