import 'dart:convert';

import 'package:fitbite/Bloc/Models/NutritionalInformationResponse.dart';

import 'INutritionalInformationService.dart';

class NutritionalInformationService extends INutritionalInformationService {
  @override
  Future<NutritionalInformationResponse> create(String object) {
    // TODO: implement create
    throw UnimplementedError();
  }

  @override
  Future<NutritionalInformationResponse> delete(String object) {
    // TODO: implement delete
    throw UnimplementedError();
  }

  @override
  Future<NutritionalInformationResponse> deleteById(String id) {
    // TODO: implement deleteById
    throw UnimplementedError();
  }

  @override
  Future<NutritionalInformationResponse> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<NutritionalInformationResponse>> list() {
    throw UnimplementedError();
  }

  Future<NutritionalInformationResponse> getByItemId(String id) {
    String path = "api/nutri/listBy/$id";
    return api.get(Uri.parse("$endpoint$path")).then((res) {
      return NutritionalInformationResponse.fromJson(json.decode(res.body));
    });
  }

  @override
  Future<NutritionalInformationResponse> update(String object) {
    // TODO: implement update
    throw UnimplementedError();
  }
}
