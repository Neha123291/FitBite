import 'package:json_annotation/json_annotation.dart';

part 'DateRange.g.dart';

// Data object for date range
@JsonSerializable()
class DateRangeDto {
  final DateTime startDate;
  final DateTime endDate;

  DateRangeDto({
    required this.startDate,
    required this.endDate,
  });

  factory DateRangeDto.fromJson(Map<String, dynamic> json) =>
      _$DateRangeDtoFromJson(json);
  Map<String, dynamic> toJson() => _$DateRangeDtoToJson(this);
}