// lib/Services/CalorieIntake/CalorieIntakeService.dart
import 'dart:convert';
import 'package:fitbite/Bloc/Models/CalorieIntakeResponse.dart';
import 'package:fitbite/Bloc/Models/CalorieIntakeRequest.dart';
import 'package:fitbite/Services/HealthService/ICalorieIntakeService.dart';
import 'package:fitbite/Bloc/Utils/SessionManger.dart';
import 'package:fitbite/Services/IService.dart';



class CalorieIntakeService extends ICalorieIntakeService {
  final SessionManager _sessionManager = SessionManager();

  @override
  Future<CalorieIntakeResponse> getCalorieIntake(CalorieIntakeRequest request) async {
    String? token = await _sessionManager.getToken();
    final response = await api.post(
      Uri.parse("${endpoint}api/calories"),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode(request.toJson()),
    );

    if (response.statusCode == 200) {
      return CalorieIntakeResponse.fromJson(jsonDecode(response.body));
    } else {
      print('Failed to load calorie intake: ${response.statusCode}');
      print('Response body: ${response.body}');
      throw Exception('Failed to load calorie intake. Status code: ${response.statusCode}');
    }
  }


  // Placeholders for other methods of IService
  @override
  Future<CalorieIntakeResponse> create(CalorieIntakeRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<CalorieIntakeResponse> delete(CalorieIntakeRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<CalorieIntakeResponse> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<CalorieIntakeResponse> getById(String id) {
    throw UnimplementedError();
  }
  @override
  Future<CalorieIntakeResponse> update(CalorieIntakeRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<List<CalorieIntakeResponse>> list() {
    throw UnimplementedError();
  }
}