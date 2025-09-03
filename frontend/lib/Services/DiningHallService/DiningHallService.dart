import 'dart:convert';

import 'package:fitbite/Bloc/Models/DiningHallRequest.dart';
import 'package:fitbite/Bloc/Models/DiningHallResponse.dart';
import 'package:fitbite/Services/DiningHallService/IDiningHallService.dart';

class DiningHallService extends IDiningService {
  @override
  Future<DiningHallResponse> create(DiningHallRequest object) {
    // TODO: implement create
    throw UnimplementedError();
  }

  @override
  Future<DiningHallResponse> delete(DiningHallRequest object) {
    // TODO: implement delete
    throw UnimplementedError();
  }

  @override
  Future<DiningHallResponse> deleteById(String id) {
    // TODO: implement deleteById
    throw UnimplementedError();
  }

  @override
  Future<DiningHallResponse> getById(String id) {
    String path = "api/locations/$id";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return DiningHallResponse.fromJson(json.decode(res.body));
    });
  }

  @override
  Future<List<DiningHallResponse>> list() {
    String path = "api/locations";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return (json.decode(res.body) as List)
          .map((value) => DiningHallResponse.fromJson(value))
          .toList();
    });
  }

  @override
  Future<DiningHallResponse> update(DiningHallRequest object) {
    // TODO: implement update
    throw UnimplementedError();
  }
}
