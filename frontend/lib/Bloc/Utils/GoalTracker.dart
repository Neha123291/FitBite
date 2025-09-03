import 'package:shared_preferences/shared_preferences.dart';

class GoalTracker {
  SharedPreferences? sharedPreferences;

  static final GoalTracker _instance = GoalTracker._();

  int _stepTaken = 0;

  int _stepGoal = 90000;

  int _calorieBurnt = 0;

  int _calorieGoal = 3500;

  int stepFactor = 10000;
  int calorieFactor = 100;

  final double maxFitScore = 7;

  final String _stepGoalKey = "step_goal";
  final String _calorieGoalKey = "calorie_goal";

  final String _stepTakenKey = "step_taken";
  final String _calorieBurntKey = "calorie_taken";

  int get stepTaken => _stepTaken;

  set stepTaken(int value) {
    _stepTaken = value;
  }

  factory GoalTracker() {
    return _instance;
  }

  GoalTracker._();

  void init() {
    SharedPreferences.getInstance().then((pref) {
      sharedPreferences = pref;
      updateStepGoal(pref.getInt(_stepGoalKey) ?? _stepGoal);
      updateCalorieGoal(pref.getInt(_calorieGoalKey) ?? _calorieGoal);

      updateStepTaken(pref.getInt(_stepTakenKey) ?? 0);
      updateCalorieBurnt(pref.getInt(_calorieBurntKey) ?? 0);
    });
  }

  int get stepGoal => _stepGoal;

  set stepGoal(int value) {
    _stepGoal = value;
  }

  updateStepGoal(int value) {
    stepGoal = value;
    sharedPreferences!.setInt(_stepGoalKey, value);
  }

  updateCalorieGoal(int value) {
    calorieGoal = value;
    sharedPreferences!.setInt(_calorieGoalKey, value);
  }

  updateStepTaken(int value) {
    if (stepTaken + value <= stepGoal) {
      stepTaken += value;
    }else{
      stepTaken = stepGoal;
    }
    sharedPreferences!.setInt(_stepTakenKey, stepTaken);
  }

  updateCalorieBurnt(int value) {
    if (calorieBurnt + value <= calorieGoal) {
      calorieBurnt += value;
    }else{
      calorieBurnt = calorieGoal;
    }
    sharedPreferences!.setInt(_calorieBurntKey, calorieBurnt);
  }

  int get calorieGoal => _calorieGoal;

  set calorieGoal(int value) {
    _calorieGoal = value;
  }

  int get calorieBurnt => _calorieBurnt;

  set calorieBurnt(int value) {
    _calorieBurnt = value;
  }

  double get fitScore {
    return maxFitScore *
        ((0.7 * (stepTaken / stepGoal)) + (0.3 * (calorieBurnt / calorieGoal)));
  }

  double get maxFitScoreKey {
    return maxFitScore * ((0.7 * (stepGoal)) + (0.3 * (calorieGoal)));
  }

  double get stepProgress{
    if(stepGoal == 0 || stepTaken == 0){
      return 0.001;
    }
    return stepTaken / stepGoal;
  }


  double get calorieProgress{
    if(calorieGoal == 0 || calorieBurnt == 0){
      return 0.001;
    }
    return calorieBurnt / calorieGoal;
  }


}
