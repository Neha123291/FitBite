import 'dart:core';

class DiningHallResponse {
  final int locationId;

  final String locationName;

  final String locationUrl;

  final String locationImageUrl;

  final String streetAddress;

  final String fullAddress;

  final String operationHours;

  DiningHallResponse({required this.locationId,
      required this.locationName,
      required this.locationUrl,
      required this.locationImageUrl,
      required this.streetAddress,
      required this.fullAddress,
      required this.operationHours});

  DiningHallResponse.fromJson(Map<String,dynamic> json):
        locationId = json['locationId'],
        locationName = json['locationName'],
        locationUrl = json['locationUrl'],
        locationImageUrl = json['locationImageUrl'],
        streetAddress = json['streetAddress'],
        fullAddress = json['fullAddress'],
        operationHours = json['operationHours'];

}
