import 'package:fitbite/Bloc/Models/FeedbackResponse.dart';
import 'package:fitbite/Bloc/Models/FeedbackRequest.dart';
import 'package:fitbite/Services/IService.dart';

abstract class IFeedbackService extends IService<FeedbackResponse, FeedbackRequest> {
  Future<List<FeedbackResponse>> getFeedbackForMenuItem(String menuItemId);
}
