import 'package:fitbite/Bloc/Models/BarGraphData.dart';
import 'package:fitbite/Bloc/Models/StepSessionMetrics.dart';
import 'package:fitbite/Bloc/Utils/Aggregator.dart';
import 'package:fitbite/Views/Utils/Graphs/StepGraph/step_tracking_bar_graph.dart';
import 'package:flutter/material.dart';

import '../../../../Bloc/Models/StepSession.dart';

class StepGraph extends StatefulWidget {
  final StepSession stepSession;

  StepGraph({super.key, required this.stepSession});

  @override
  State<StepGraph> createState() => StepGraphState();
}

class StepGraphState<T extends StepGraph> extends State<StepGraph> {
  final Color primaryColor = Colors.redAccent;

  final IconData iconData = Icons.directions_walk;

  final String iconTitle = "Step";

  List<BarGraphData> graphData = [];

  StepSessionMetrics stepSessionMetrics = StepSessionMetrics(stepPeriods: [],stride:0.0);

  @override
  void initState() {
    super.initState();
    stepSessionMetrics =
        StepSessionMetrics(stepPeriods: widget.stepSession.steps,stride: widget.stepSession.stride);

    graphData = widget.stepSession.steps
        .map((item) => BarGraphData(item.timeStamp, item.steps.toDouble()))
        .toList();
  }


  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Header(icon: iconData, title: iconTitle),
        statRowBefore(),
        BarGraph(barGraphData: graphData, barColor: primaryColor),
        statRowAfter()
      ],
    );
  }

  Widget statRowBefore() {
    return Row(
      spacing: 2,
      children: [
        Expanded(
            child: statCard(
                key: "Max Step", value: stepSessionMetrics.maxStep.toString())),
        Expanded(
            child: statCard(
                key: "Min. Step",
                value: stepSessionMetrics.minStep.toString())),
        Expanded(
          child: statCard(
              key: "Avg.", value: stepSessionMetrics.avgStep.toString()),
        ),
      ],
    );
  }

  Widget statCard({required String key, required String value}) {
    return SizedBox(
        height: 100,
        width: double.infinity,
        child: Card(
            color: Colors.black45,
            child: Padding(
                padding: const EdgeInsets.all(8.0),
                child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(key,
                          style: TextStyle(
                              fontSize: 14,
                              color: Color.fromRGBO(136, 136, 136, 1.0))),
                      Text(value,
                          style: TextStyle(fontSize: 22, color: primaryColor)),
                    ]))));
  }

  Widget statRowAfter() {
    return Row(spacing: 2, children: [
      Expanded(
          child: statCard(
              key: "Total Steps", value: stepSessionMetrics.total.toString())),
      Expanded(child: statCard(key: "Distance", value: stepSessionMetrics.distanceString)),
    ]);
  }

  Widget Header({required IconData icon, required String title}) {
    return Column(
      spacing: 10,
      children: [
        Row(
          children: [
            Icon(icon, color: primaryColor),
            Text(title, style: TextStyle(fontSize: 24, color: primaryColor))
          ],
        ),
        Divider()
      ],
    );
  }
}
