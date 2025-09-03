import 'package:fitbite/Bloc/Models/BarGraphData.dart';
import 'package:fitbite/Bloc/Utils/Extensions.dart';
import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';

class BarGraph extends StatefulWidget {
  final List<BarGraphData> barGraphData;

  final Color barColor;

  BarGraph({super.key, required this.barGraphData, required this.barColor});

  @override
  State<BarGraph> createState() => _BarGraphState();
}

class _BarGraphState extends State<BarGraph> {
  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    widget.barGraphData.sort((a1, a2) => a1.x - a2.x);
  }

  @override
  Widget build(BuildContext context) {
    widget.barGraphData.sort((a1, a2) => a1.x - a2.x);
    return SfCartesianChart(
        backgroundColor: Colors.black12,
        tooltipBehavior: TooltipBehavior(
          enable: true,
          borderWidth: 5,
        ),
        onTooltipRender: (tooltipArgs) {
          tooltipArgs.header =
              "${tooltipArgs.dataPoints![(tooltipArgs.pointIndex ?? 0).toInt()].x}";
          tooltipArgs.text =
              "${tooltipArgs.dataPoints![(tooltipArgs.pointIndex ?? 0).toInt()].y}";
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
                color: Colors.grey),
          ],
          labelStyle: const TextStyle(
            color: Colors.grey,
            fontSize: 12,
          ),
          labelPlacement: LabelPlacement.onTicks,
          axisLine: const AxisLine(
            color: Colors.grey,
            width: 0.8,
          ),
          borderColor: Colors.grey,
          majorGridLines: const MajorGridLines(width: 0, color: Colors.grey),
          majorTickLines: const MajorTickLines(
            width: 0.8,
            color: Colors.grey,
          ),
        ),
        primaryYAxis: NumericAxis(
          axisLine: const AxisLine(
            color: Colors.grey,
            width: 0.8,
          ),
          borderColor: Colors.grey,
          majorGridLines: const MajorGridLines(width: 0, color: Colors.grey),
          majorTickLines: const MajorTickLines(
            width: 0.8,
            color: Colors.grey,
          ),
        ),
        series: [
          ColumnSeries<BarGraphData, String>(
              dataSource: widget.barGraphData,
              xValueMapper: (BarGraphData data, _) =>
                  DateTime.fromMillisecondsSinceEpoch(data.x).toHHMM(),
              yValueMapper: (BarGraphData data, _) => data.y,
              // Width of the columns
              width: 0.3,
              animationDuration: 1250,
              color: widget.barColor,
              // Spacing between the columns
              spacing: 0.2)
        ]);
  }
}
