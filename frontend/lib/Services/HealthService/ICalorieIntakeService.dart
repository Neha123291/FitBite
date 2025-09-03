import 'package:fitbite/Bloc/Models/CalorieIntakeResponse.dart';
import 'package:fitbite/Bloc/Models/CalorieIntakeRequest.dart';
import 'package:fitbite/Services/IService.dart';

abstract class ICalorieIntakeService extends IService<CalorieIntakeResponse, CalorieIntakeRequest> {
  Future<CalorieIntakeResponse> getCalorieIntake(CalorieIntakeRequest request);
}