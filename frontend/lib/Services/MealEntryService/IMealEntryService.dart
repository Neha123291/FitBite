import 'package:fitbite/Bloc/Models/MealEntryResponse.dart';
import 'package:fitbite/Bloc/Models/MealEntryRequest.dart';
import 'package:fitbite/Services/IService.dart';

abstract class IMealEntryService
    extends IService<MealEntryResponse, MealEntryRequest> { // Note: This is now using MealEntryResponse
  Future<List<MealCalorieResponse>> getMealCalories();

  Future<MealEntryResponse> getSelectedMealItems(MealEntryRequest request);

  Future<MealEntryResponse> create(MealEntryRequest object);

  Future<MealEntryResponse> update(MealEntryRequest object); // Add update method

  Future<MealEntryResponse> delete(MealEntryRequest object);

  Future<MealEntryResponse> deleteById(String id);

  Future<MealEntryResponse> getById(String id);

  Future<List<MealEntryResponse>> list();
}