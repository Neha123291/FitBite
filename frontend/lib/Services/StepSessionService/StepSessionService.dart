import 'dart:convert';
import 'package:fitbite/Bloc/Models/DateRange.dart';
import 'package:fitbite/Bloc/Models/StepSessionRequest.dart';
import 'package:fitbite/Bloc/Models/StepSessionResponse.dart';
import 'package:fitbite/Bloc/Models/StepSessionSummary.dart';
import 'IStepTrackingService.dart';

// Service class to handle step tracking data from API
class StepTrackingService extends IStepTrackingService {
  @override

  // Creates a new step session
  Future<StepSessionResponse> create(StepSessionRequest object) async {
    String path = "api/steps"; // API endpoint for creating a session
    var content = json.encode(object.toJson()); // Convert request to JSON

    final response = await api.post(
      Uri.parse("$endpoint$path"), // Full URL
      body: content,
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = json.decode(response.body); // Parse response
      return StepSessionResponse.fromJson(data); // Return session data
    } else {
      final Map<String, dynamic> data = json.decode(response.body);
      throw Exception(data['message'] ?? 'Failed to save step session'); // Error if failed
    }
  }

  // Gets sessions within a date range
  @override
  Future<List<StepSessionResponse>> getSessionsByDateRange(
      int userId, DateRangeDto dateRange) async {
    String path = "api/steps/$userId/range";
    var content = json.encode(dateRange.toJson());

    final response = await api.post(
      Uri.parse("$endpoint$path"),
      body: content,
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = json.decode(response.body);
      return data.map((json) => StepSessionResponse.fromJson(json)).toList();
    } else {
      final Map<String, dynamic> data = json.decode(response.body);
      throw Exception(data['message'] ?? 'Failed to fetch sessions');
    }
  }

  // Gets summary for a specific date
  @override
  Future<StepSessionSummary> getSummaryByDate(int userId, String date) async {
    String path = "api/steps/$userId/pdsum";
    var content = json.encode({"date": date});

    final response = await api.post(
      Uri.parse("$endpoint$path"),
      body: content,
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = json.decode(response.body);
      return StepSessionSummary.fromJson(data);
    } else {
      final Map<String, dynamic> data = json.decode(response.body);
      throw Exception(data['message'] ?? 'Failed to fetch summary');
    }
  }

  // Gets sessions for a specific date
  Future<List<StepSessionResponse>> getSessionsByDate(int userId, String date) async {
    String path = "api/steps/$userId/date";
    var content = json.encode({"date": date});

    final response = await api.post(
      Uri.parse("$endpoint$path"),
      body: content,
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = json.decode(response.body);
      return data.map((json) => StepSessionResponse.fromJson(json)).toList();
    } else {
      final Map<String, dynamic> data = json.decode(response.body);
      throw Exception(data['message'] ?? 'Failed to fetch sessions');
    }
  }

  @override
  Future<StepSessionResponse> delete(StepSessionRequest object) {
    throw UnimplementedError();
  }

  @override
  Future<StepSessionResponse> deleteById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<StepSessionResponse> getById(String id) {
    throw UnimplementedError();
  }

  @override
  Future<List<StepSessionResponse>> list() {
    throw UnimplementedError();
  }

  @override
  Future<StepSessionResponse> update(StepSessionRequest object) {
    throw UnimplementedError();
  }
}