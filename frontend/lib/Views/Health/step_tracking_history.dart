import 'package:fitbite/Bloc/Models/StepSessionSummary.dart';
import 'package:fitbite/Views/Utils/Graphs/CircularGraph/circular_graph.dart';
import 'package:fitbite/Views/Utils/Graphs/StepHistoryGraph/step_history_graph.dart';
import 'package:fitbite/Views/Utils/table_calendar.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../../Bloc/Models/HourlyStepData.dart';
import '../../Bloc/Models/StepSessionResponse.dart';
import '../../Services/StepSessionService/StepSessionService.dart';

class StepTrackingHistory extends StatefulWidget {
  const StepTrackingHistory({super.key});

  @override
  State<StepTrackingHistory> createState() => _StepTrackingHistoryState();
}

class _StepTrackingHistoryState extends State<StepTrackingHistory> {
  late DateTime _today;
  late DateTime _firstDay;
  late DateTime _lastDay;
  DateTime _selectedDate = DateTime.now();
  StepSessionSummary? _summary;
  List<HourlyStepData> _hourlySteps = [];

  // Sets up widget and fetches initial data
  @override
  void initState() {
    super.initState();
    _today = DateTime.now();
    _firstDay = _today.subtract(const Duration(days: 28));
    _lastDay = _today.add(Duration(days: DateTime.sunday - _today.weekday - 1));
    _fetchHourlySteps(_selectedDate); // Fetch initial data
  }

  void _handleDaySummaryFetched(StepSessionSummary? summary) {
    setState(() {
      _summary = summary;
    });
    _fetchHourlySteps(
        _selectedDate); // Fetch hourly steps when summary is fetched
  }

  // Fetches hourly steps for selected date
  Future<void> _fetchHourlySteps(DateTime date) async {
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId') ?? 0; // Default to 0 if not set
      String formattedDate = DateFormat('yyyy-MM-dd').format(date);
      StepTrackingService service = StepTrackingService();
      List<StepSessionResponse> sessions =
          await service.getSessionsByDate(userId, formattedDate);
      List<HourlyStepData> hourlySteps = aggregateHourlySteps(sessions);
      setState(() {
        _hourlySteps = hourlySteps;
      });
    } catch (e) {
      print('Failed to fetch hourly steps: $e');
      setState(() {
        _hourlySteps = List.generate(24, (index) => HourlyStepData(index, 0));
      });
    }
  }

  List<HourlyStepData> aggregateHourlySteps(
      List<StepSessionResponse> sessions) {
    Map<int, int> hourlySteps = {
      for (int i = 0; i < 24; i++) i: 0
    }; // Initialize all hours to 0

    for (var session in sessions) {
      DateTime start = DateTime.parse(session.sessionStart);
      DateTime end =
          DateTime.parse(session.sessionEnd ?? '2000-01-01T00:00:00');
      int totalSteps = session.totalSteps;

      int durationMinutes = end.difference(start).inMinutes;
      if (durationMinutes <= 0) continue;

      double stepsPerMinute = totalSteps / durationMinutes;

      for (int min = 0; min < durationMinutes; min++) {
        DateTime currentTime = start.add(Duration(minutes: min));
        int hour = currentTime.hour;
        hourlySteps[hour] = (hourlySteps[hour] ?? 0) + stepsPerMinute.round();
      }
    }

    return hourlySteps.entries
        .map((entry) => HourlyStepData(entry.key, entry.value))
        .toList();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        leading: TextButton.icon(
          onPressed: () => Navigator.of(context).pop(),
          label: const Text("Health", style: TextStyle(fontSize: 18)),
          icon: const Icon(Icons.arrow_back_ios, color: Colors.green),
          style: TextButton.styleFrom(foregroundColor: Colors.green),
        ),
        leadingWidth: 120,
        title: Text(
          DateFormat('EEE, d MMM yyyy').format(_selectedDate),
          style: const TextStyle(color: Colors.white, fontSize: 22),
        ),
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          child: Padding(
            padding: const EdgeInsets.all(16.0),
            child: Column(
              children: [
                ReportCalendar(
                  onSwipped: (focusedDay) {},
                  onTap: (selectedDay) {
                    setState(() {
                      _selectedDate = selectedDay;
                    });
                  },
                  selectedDay: _selectedDate,
                  onDaySummaryFetched: _handleDaySummaryFetched,
                ),
                SizedBox(
                  child: CircularGraph(
                    distance: _summary?.totalDistanceMeters ?? 0.0,
                  ),
                ),
                StepHistoryGraph(hourlySteps: _hourlySteps),
                Row(
                  children: [
                    Expanded(
                      child: statCard(
                        key: "Total Steps",
                        value: _summary?.totalSteps.toString() ?? "0",
                      ),
                    ),
                    Expanded(
                      child: statCard(
                        key: "Average Steps",
                        value: _summary != null
                            ? (_summary!.totalSteps / 7).toStringAsFixed(1)
                            : "0.0",
                      ),
                    ),
                  ],
                ),
                statCard(
                  key: "Total Distance",
                  value: _summary != null
                      ? _summary!.totalDistanceMeters.toStringAsFixed(1)
                      : "0.0",
                ),
              ],
            ),
          ),
        ),
      ),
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
              Text(
                key,
                style: const TextStyle(
                  fontSize: 14,
                  color: Color.fromRGBO(136, 136, 136, 1.0),
                ),
              ),
              Text(
                value,
                style: const TextStyle(fontSize: 22, color: Colors.redAccent),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
