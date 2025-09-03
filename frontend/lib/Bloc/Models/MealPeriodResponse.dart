class MealPeriodResponse {
  final int periodId;
  final String mealPeriodName;
  final String mealStartTime;
  final String mealEndTime;

  MealPeriodResponse(
      this.periodId, this.mealPeriodName, this.mealStartTime, this.mealEndTime);

  MealPeriodResponse.fromJson(Map<String, dynamic> json)
      : periodId = json['periodId'],
        mealPeriodName = json['mealPeriodName'],
        mealStartTime = json['mealStartTime'],
        mealEndTime = json['mealEndTime'];
}
