import 'dart:convert';
import 'package:fitbite/Bloc/Models/FeedbackResponse.dart';
import 'package:fitbite/Bloc/Models/FeedbackRequest.dart';
import 'package:fitbite/Services/Feedback/IFeedbackService.dart';
import 'package:http/http.dart' as http;

class FeedbackService extends IFeedbackService{

  Future<FeedbackResponse> createFeedback(FeedbackRequest request) async {
    String path = "api/feedback/create";
    final response = await api.post(
      Uri.parse("$endpoint$path"),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(request.toJson()),
    );

    if (response.statusCode == 200) {
      return FeedbackResponse.fromJson(jsonDecode(response.body));
    } else {
      throw Exception(
          "Failed to create feedback: ${response.statusCode}, ${response.body}"
      );
    }
  }

  Future<List<FeedbackResponse>> getFeedbackForMenuItem(String menuItemId) async {
    String path = "api/feedback/getMenuItem/$menuItemId";
    final response = await api.get(
      Uri.parse("$endpoint$path"),
      headers: {'Content-Type': 'application/json'},
    );

    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList
          .map((item) => FeedbackResponse.fromJson(item))
          .toList();
    } else {
      throw Exception(
          "Failed to fetch feedback: ${response.statusCode}, ${response.body}"
      );
    }
  }

  @override
  Future<FeedbackResponse> create(FeedbackRequest object) {
    // TODO: implement create
    throw UnimplementedError();
  }

  @override
  Future<FeedbackResponse> delete(FeedbackRequest object) {
    // TODO: implement delete
    throw UnimplementedError();
  }

  @override
  Future<FeedbackResponse> deleteById(String id) {
    // TODO: implement deleteById
    throw UnimplementedError();
  }

  @override
  Future<FeedbackResponse> getById(String id) {
    // TODO: implement getById
    throw UnimplementedError();
  }

  @override
  Future<List<FeedbackResponse>> list() {
    // TODO: implement list
    throw UnimplementedError();
  }

  @override
  Future<FeedbackResponse> update(FeedbackRequest object) {
    // TODO: implement update
    throw UnimplementedError();
  }
}
