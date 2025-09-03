import 'dart:math';
import 'package:fitbite/Bloc/Models/DateRange.dart';
import 'package:fitbite/Bloc/Models/StepSessionSummary.dart';
import 'package:fitbite/Services/StepSessionService/StepSessionService.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:table_calendar/table_calendar.dart';
import 'package:intl/intl.dart'; // If not already imported


class ReportCalendar extends StatefulWidget {
  final void Function(DateTime) onSwipped;
  final void Function(StepSessionSummary?) onDaySummaryFetched; // New callback


  void Function(DateTime) onTap;
  DateTime? selectedDay; // Add this
  ReportCalendar({
    super.key,
    required this.onSwipped,
    required this.onTap,
    required this.onDaySummaryFetched,
    this.selectedDay // Add this
  });


  @override
  State<ReportCalendar> createState() => _ReportCalendarState();
}

class _ReportCalendarState extends State<ReportCalendar> {
  late DateTime _today;
  late DateTime _firstDay;
  late DateTime _lastDay;
  DateTime? _selectedDay;
  StepSessionSummary? _summary;

  Map<int, double> progressData = {};

  void _updateProgress() {
    progressData = {
      1: 0.0,
      2: 0.0,
      3: 0.0,
      4: 0.0,
      5: 0.0,
      6: 0.0,
      7: 0.0,
    };
  }

  // Sets up calendar and fetches initial data
  @override
  void initState() {
    super.initState();
    _today = DateTime.now();
    _firstDay = _today.subtract(const Duration(days: 28)); // 4 weeks ago
    // _lastDay = _today.add(Duration(days: DateTime.sunday - _today.weekday - 1));
    _lastDay = _today.add(Duration(days: DateTime.sunday - (_today.weekday == 0 ? 0:_today.weekday - 1) ));
    _updateProgress();
    _selectedDay = _today;
    _fetchSummary(_selectedDay!); // Fetch data for today on init
  }

  // Fetches summary for selected date
  Future<void> _fetchSummary(DateTime date) async {
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      // int? userId = prefs.getInt('userId') ?? 1; // Default to 1 if not found
      int? userId = prefs.getInt('userId');
      if (userId == null) {
        showDialog(
          context: context,
          builder: (context) => AlertDialog(
            title: const Text('Error'),
            content: const Text('User ID not found. Please log in again.'),
            actions: [
              TextButton(
                onPressed: () {
                  Navigator.of(context).pop();
                },
                child: const Text('OK'),
              ),
            ],
          ),
        );
        return; // Stop execution
      }

      DateTime selectedDate = DateTime (date.year, date.month, date.day);
      StepTrackingService service = StepTrackingService();
      String formattedDate = DateFormat('yyyy-MM-dd').format(selectedDate);
      StepSessionSummary summary = await service.getSummaryByDate(userId, formattedDate);
      widget.onDaySummaryFetched(summary);
    } catch (e) {
      print('Failed to fetch summary: $e');
      widget.onDaySummaryFetched(null);
    }
  }

  @override
  Widget build(BuildContext context) {
    return TableCalendar(
      focusedDay: _today,
      firstDay: _firstDay,
      lastDay: _lastDay,
      calendarFormat: CalendarFormat.week,
      headerVisible: false,
      availableCalendarFormats: const {CalendarFormat.week: 'Week'},
      onDaySelected: (selectedDay, focusedDay) {
        setState(() {
          _selectedDay = selectedDay;
          _fetchSummary(selectedDay); // Fetch data for selected day

        });
        widget.onTap.call(selectedDay);
      },
      rowHeight: 60,
      calendarStyle: const CalendarStyle(
        todayDecoration: BoxDecoration(
          color: Colors.transparent,
        ),
        selectedDecoration: BoxDecoration(
          color: Colors.redAccent,
          shape: BoxShape.circle,
        ),
      ),
      startingDayOfWeek: StartingDayOfWeek.sunday,
      calendarBuilders: CalendarBuilders(
        dowBuilder: (context, day) {
          final text = DateFormat.E().format(day);
          return Center(
            child: Text(
              text,
              style: const TextStyle(color: Colors.redAccent),
            ),
          );
        },
        defaultBuilder: (context, date, _) => dayBuilder(date: date),
        todayBuilder: (context, date, _) => dayBuilder(date: date),
      ),
      onPageChanged: (focusedDay) {
        widget.onSwipped(focusedDay);
        setState(() {
          _today = focusedDay;
          _updateProgress();
        });
      },
      selectedDayPredicate: (day) => widget.selectedDay != null &&
          day.year == widget.selectedDay!.year &&
          day.month == widget.selectedDay!.month &&
          day.day == widget.selectedDay!.day, // Add this

    );
  }

  Widget dayBuilder({required DateTime date}) {
    // double progress = progressData[date.weekday] ?? 0.0;
    return Center(
      child: Text(date.day.toString()),
    );
  }
}
