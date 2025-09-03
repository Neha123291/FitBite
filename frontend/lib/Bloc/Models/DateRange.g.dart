// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'DateRange.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

DateRangeDto _$DateRangeDtoFromJson(Map<String, dynamic> json) => DateRangeDto(
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: DateTime.parse(json['endDate'] as String),
    );

Map<String, dynamic> _$DateRangeDtoToJson(DateRangeDto instance) =>
    <String, dynamic>{
      'startDate': instance.startDate.toIso8601String(),
      'endDate': instance.endDate.toIso8601String(),
    };
