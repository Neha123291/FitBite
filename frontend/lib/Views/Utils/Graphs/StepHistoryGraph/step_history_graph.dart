import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';
import '../../../../Bloc/Models/BarGraphData.dart';
import '../../../../Bloc/Models/HourlyStepData.dart';

class StepHistoryGraph extends StatefulWidget {
  final List<HourlyStepData> hourlySteps;

  const StepHistoryGraph({super.key, required this.hourlySteps});

  @override
  State<StepHistoryGraph> createState() => _StepHistoryGraphState();
}

class _StepHistoryGraphState extends State<StepHistoryGraph> {
  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Align(
          alignment: Alignment.centerLeft,
          child: Text(
            "Step",
            style: TextStyle(color: Colors.grey, fontSize: 24),
          ),
        ),
        const Divider(),
        stepGraph(),
      ],
    );
  }

  // Builds the step history graph
  Widget stepGraph() {
    List<BarGraphData> barData = widget.hourlySteps.map((data) {
      return BarGraphData(data.hour, data.steps.toDouble());
    }).toList();

    return SizedBox(
      height: 150,
      child: SfCartesianChart(
        backgroundColor: Colors.black12,
        tooltipBehavior: TooltipBehavior(
          enable: true,
          borderWidth: 5,
        ),
        onTooltipRender: (tooltipArgs) {
          tooltipArgs.header = "${tooltipArgs.dataPoints![tooltipArgs.pointIndex!.toInt()].x}:00";
          tooltipArgs.text = "${tooltipArgs.dataPoints![tooltipArgs.pointIndex!.toInt()].y} steps";
        },
        primaryXAxis: CategoryAxis(
          plotBands: <PlotBand>[
            PlotBand(
              size: 0,
              repeatEvery: 1,
              borderWidth: 0.4,
              isVisible: true,
              isRepeatable: true,
              dashArray: const [10, 5],
              borderColor: Colors.grey,
              color: Colors.grey,
            ),
          ],
          labelStyle: const TextStyle(color: Colors.grey, fontSize: 12),
          labelPlacement: LabelPlacement.onTicks,
          axisLine: const AxisLine(color: Colors.grey, width: 0.8),
          borderColor: Colors.grey,
          majorGridLines: const MajorGridLines(width: 0),
          majorTickLines: const MajorTickLines(width: 0.8, color: Colors.grey),
        ),
        primaryYAxis: NumericAxis(
          axisLine: const AxisLine(color: Colors.redAccent, width: 0.8),
          isVisible: true,
          borderColor: Colors.grey,
          majorGridLines: const MajorGridLines(width: 0),
        ),
        series: [
          ColumnSeries<BarGraphData, String>(
            dataSource: barData,
            xValueMapper: (BarGraphData data, _) => data.x.toString(),
            yValueMapper: (BarGraphData data, _) => data.y,
            // Width of the columns
            width: 0.7,
            animationDuration: 750,
            color: Colors.redAccent,
            // Spacing between the columns
            spacing: 0,
          ),
        ],
      ),
    );
  }
}