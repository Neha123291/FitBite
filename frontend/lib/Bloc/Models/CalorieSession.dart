import 'package:fitbite/Bloc/Models/CaloricBurnData.dart';

class CalorieSession {
  List<CaloricData> caloricData = [];

  double met;

  double _avgCalorie = 0;
  double _totalCalorie = 0;

  String get avgCalorie {
    return "${_avgCalorie.toStringAsFixed(2)} KCal";
  }

  CalorieSession({required this.met, required this.caloricData}) {
    compute();
  }

  void compute() {
    _totalCalorie =
        caloricData.map((item) => item.caloricBurn).reduce((c1, c2) => c1 + c2) / 100;
    _avgCalorie = _totalCalorie /
        caloricData.length;

  }

  String get totalCalorie {
    return "${_totalCalorie.toStringAsFixed(2)} KCal";
  }
}
