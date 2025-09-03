import 'package:fitbite/Bloc/Models/BarGraphData.dart';
import 'package:fitbite/Bloc/Models/CaloricBurnData.dart';
import 'package:fitbite/Bloc/Models/CalorieSession.dart';
import 'package:fitbite/Bloc/Models/StepSessionMetrics.dart';
import 'package:fitbite/Bloc/Utils/Aggregator.dart';
import 'package:fitbite/Views/Utils/Graphs/StepGraph/step_graph.dart';
import 'package:flutter/material.dart';
import 'package:phosphor_flutter/phosphor_flutter.dart';

class CaloricGraph extends StepGraph {
  CaloricGraph({super.key, required super.stepSession});

  @override
  _CaloricGraphState createState() => _CaloricGraphState();
}

class _CaloricGraphState extends StepGraphState<CaloricGraph> {
  @override
  final Color primaryColor = Colors.deepOrange;

  @override
  final IconData iconData = PhosphorIcons.fire();

  @override
  final String iconTitle = "Caloric Burn";

  List<CaloricData> caloricData = [];

  CalorieSession? calorieSession;

  @override
  void initState() {
    super.initState();
    caloricData = computeCaloriesPerMinute(
        stepsPerMinute: widget.stepSession.steps,
        MET: widget.stepSession.met,
        weight: widget.stepSession.userWeight,
        avgStepsPerMinute: StepSessionMetrics(
                stepPeriods: widget.stepSession.steps,
                stride: widget.stepSession.stride)
            .avgStep);
    graphData = caloricData
        .map((item) => BarGraphData(item.timeStamp, item.caloricBurn))
        .toList();
    calorieSession =
        CalorieSession(met: widget.stepSession.met, caloricData: caloricData);
  }

  @override
  Widget statRowBefore() {
    return SizedBox.shrink();
  }

  @override
  Widget statRowAfter() {
    return Row(
      spacing: 2,
      children: [
        Expanded(
          child: statCard(key: "Average", value: calorieSession!.avgCalorie),
        ),
        Expanded(
          child: statCard(key: "Total.", value: calorieSession!.totalCalorie),
        ),
      ],
    );
  }
}
