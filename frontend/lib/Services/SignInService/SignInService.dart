import 'dart:convert';

import 'package:fitbite/Bloc/Models/SignInRequest.dart';
import 'package:fitbite/Bloc/Models/SignInResult.dart';
import 'package:fitbite/Services/SignInService/ISignService.dart';
import 'package:fitbite/Bloc/Utils/SessionManger.dart'; // Import SessionManager



class SignInService extends ISignInService {
  @override
  Future<SignInResult> create(SignInRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<SignInResult> delete(SignInRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<SignInResult> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<SignInResult> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<SignInResult>> list() {
    throw UnimplementedError();
  }

  @override
  Future<SignInResult> update(SignInRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<Map<String, dynamic>> authenticate(SignInRequest request) async {
    String path = "auth/login";
    final response = await api.post(
      Uri.parse("${endpoint}$path"),
      body: jsonEncode(request.toJson()),
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = json.decode(response.body);

      // Use SessionManager to save the token and user ID.
      await SessionManager().saveToken(data['token']);
      await SessionManager().saveUserId(data['userId']);

      return {
        'success': true,
        'token': data['token'],
        'userId': data['userId'],
        'expiresIn': data['expiresIn'],
      };
    } else {
      final Map<String, dynamic> errorData = json.decode(response.body);
      return {
        'success': false,
        'message': errorData['message'] ?? 'An error occurred',
      };
    }
  }
}