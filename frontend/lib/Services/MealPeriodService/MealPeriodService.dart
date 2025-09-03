import 'dart:convert';

import 'package:fitbite/Bloc/Models/MealPeriodRequest.dart';
import 'package:fitbite/Bloc/Models/MealPeriodResponse.dart';
import 'package:fitbite/Services/MealPeriodService/IMealPeriodService.dart';

class MealPeriodService extends IMealPeriodService {
  @override
  Future<MealPeriodResponse> create(MealPeriodRequest object) {
    // TODO: implement create
    throw UnimplementedError();
  }

  @override
  Future<MealPeriodResponse> delete(MealPeriodRequest object) {
    // TODO: implement delete
    throw UnimplementedError();
  }

  @override
  Future<MealPeriodResponse> deleteById(String id) {
    // TODO: implement deleteById
    throw UnimplementedError();
  }

  @override
  Future<MealPeriodResponse> getById(String id) {
    String path = "api/item/$id";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return MealPeriodResponse.fromJson(json.decode(res.body));
    });
  }

  Future<List<MealPeriodResponse>> getByLocationId(int locationId) {
    String path = "api/item/getByLocationId/$locationId";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return (json.decode(res.body) as List)
          .map((value) => MealPeriodResponse.fromJson(value))
          .toList();
    });
  }

  @override
  Future<List<MealPeriodResponse>> list() {
    String path = "api/period";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return (json.decode(res.body) as List)
          .map((value) => MealPeriodResponse.fromJson(value))
          .toList();
    });
  }

  @override
  Future<MealPeriodResponse> update(MealPeriodRequest object) {
    // TODO: implement update
    throw UnimplementedError();
  }
}
