import 'dart:convert';
import 'package:fitbite/Bloc/Models/SignUpRequest.dart';
import 'package:fitbite/Bloc/Models/SignUpResponse.dart';
import 'package:fitbite/Services/IService.dart';

class SignUpService extends IService<SignUpResponse, SignUpRequest> {
  @override
  Future<SignUpResponse> create(SignUpRequest object) async {
    String path = "auth/signup";
    var content = json.encode(object.toJson());

    final response = await api.post(
      Uri.parse("$endpoint$path"),
      body: content,
      headers: {
        'Content-Type': 'application/json',
      },
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = json.decode(response.body);
      return SignUpResponse.fromJson(data);
    } else {
      final Map<String, dynamic> data = json.decode(response.body);
      throw Exception(data['message']?? 'Failed to create account');
    }
  }

  @override
  Future<SignUpResponse> delete(SignUpRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<SignUpResponse> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<SignUpResponse> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<SignUpResponse>> list() {
    throw UnimplementedError();
  }

  @override
  Future<SignUpResponse> update(SignUpRequest object) {
    throw UnimplementedError();
  }
}