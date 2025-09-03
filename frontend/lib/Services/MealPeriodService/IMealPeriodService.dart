import 'package:fitbite/Bloc/Models/MealPeriodRequest.dart';
import 'package:fitbite/Bloc/Models/MealPeriodResponse.dart';
import 'package:fitbite/Services/IService.dart';

abstract class IMealPeriodService
    extends IService<MealPeriodResponse, MealPeriodRequest> {}
