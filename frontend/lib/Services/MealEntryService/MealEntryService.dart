import 'dart:convert';
import 'package:fitbite/Bloc/Models/MealEntryResponse.dart';
import 'package:fitbite/Bloc/Models/MealEntryRequest.dart';
import 'package:fitbite/Services/MealEntryService/IMealEntryService.dart';
import 'package:fitbite/Bloc/Utils/SessionManger.dart';
import 'package:fitbite/Services/IService.dart';

class MealEntryService extends IMealEntryService {
  final SessionManager _sessionManager = SessionManager();

  @override
  Future<List<MealCalorieResponse>> getMealCalories() async {
    String? token = await _sessionManager.getToken();
    final response = await api.get(
      Uri.parse("${endpoint}api/meals/calories"),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((item) => MealCalorieResponse.fromJson(item)).toList();
    } else {
      print('Failed to load food options: ${response.statusCode}');
      print('Response body: ${response.body}');
      throw Exception(
          "Failed to load meal calories. Status: ${response.statusCode}, Body: ${response.body}");
    }
  }

  @override
  Future<MealEntryResponse> getSelectedMealItems(
      MealEntryRequest request) async {
    String? token = await _sessionManager.getToken();
    final response = await api.post(
      Uri.parse("${endpoint}api/meals/items"),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode(request.toJson()),
    );

    print("Response status code: ${response.statusCode}");
    print("Raw response body: ${response.body}");

    if (response.statusCode == 200) {
      final decodedResponse = jsonDecode(response.body);
      print("Decoded response: $decodedResponse");
      final mealEntryResponse = MealEntryResponse.fromJson(decodedResponse);
      print(
          "Parsed MealEntryResponse: ${mealEntryResponse}"); // Use .toString()
      return mealEntryResponse;
    } else {
      print('Failed to load selected meal items: ${response.statusCode}');
      print('Response body: ${response.body}');
      return MealEntryResponse(
          success: false,
          message: "Failed to load: ${response.statusCode}",
          itemNames: []);
    }
  }

  // *** ADDED update METHOD ***
  @override
  Future<MealEntryResponse> update(MealEntryRequest request) async {
    String? token = await _sessionManager.getToken();
    final response = await api.put(  // Use http.put for PUT requests
      Uri.parse("${endpoint}api/meals/update"),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode(request.toJson()),
    );

    if (response.statusCode == 200) {
      final decodedResponse = jsonDecode(response.body);
      return MealEntryResponse.fromJson(decodedResponse); // Return the response
    } else {
      print('Failed to update meal entry: ${response.statusCode}');
      print('Response body: ${response.body}');
      // Return a MealEntryResponse indicating failure
      return MealEntryResponse(success: false, message: "Failed to update: ${response.statusCode}", itemNames: []);
    }
  }


  // Placeholder implementations (required by the abstract class)
  @override
  Future<MealEntryResponse> create(MealEntryRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<MealEntryResponse> delete(MealEntryRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<MealEntryResponse> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<MealEntryResponse> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<MealEntryResponse>> list() {
    throw UnimplementedError();
  }
}