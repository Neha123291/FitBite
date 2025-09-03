import 'package:fitbite/Bloc/Models/StepSession.dart';
import 'package:fitbite/Bloc/Models/StepSessionMetrics.dart';
import 'package:fitbite/Bloc/Utils/Aggregator.dart';
import 'package:fitbite/Bloc/Models/StepSessionRequest.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Views/RootPage/root_page.dart';
import 'package:fitbite/Views/Utils/Graphs/CaloricGraph/caloric_graph.dart';
import 'package:fitbite/Views/Utils/Graphs/CircularGraph/circular_graph.dart';
import 'package:fitbite/Views/Utils/Graphs/StepGraph/step_graph.dart';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fluttertoast/fluttertoast.dart';

import '../../Services/StepSessionService/StepSessionService.dart';

class StepTrackingResult extends StatefulWidget {
  final StepSession stepSession;

  const StepTrackingResult({super.key, required this.stepSession});

  @override
  State<StepTrackingResult> createState() => _StepTrackingResultState();
}

class _StepTrackingResultState extends State<StepTrackingResult> {
  bool _isSaved = false;

  @override
  void initState() {
    super.initState();
    widget.stepSession.steps = accumulateStepsWithRelativeMinutes(
        widget.stepSession.steps,
        widget.stepSession.sessionStart.millisecondsSinceEpoch);
    _saveStepSession();
  }

  // Saves step session to server
  Future<void> _saveStepSession() async {
    if (_isSaved || widget.stepSession.steps.isEmpty || widget.stepSession.steps.length < 2) return;
    try {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      int? userId = prefs.getInt('userId');
      if (userId == null) {
        Fluttertoast.showToast(msg: 'User ID not found. Please log in again.');
        return;
      }

      int totalSteps =
      widget.stepSession.steps.fold(0, (sum, data) => sum + data.steps);
      double distance = totalSteps * widget.stepSession.stride;
      double calories = widget.stepSession.met *
          widget.stepSession.userWeight *
          (widget.stepSession.durationInMinutes / 60.0);

      StepSessionRequest request = StepSessionRequest(
        userId: userId,
        sessionStart: widget.stepSession.sessionStart.toIso8601String(),
        sessionEnd: widget.stepSession.sessionEnd?.toIso8601String(),
        totalSteps: totalSteps,
        durationMinutes: widget.stepSession.durationInMinutes,
        distanceMeters: distance,
        caloriesBurned: calories,
      );

      StepTrackingService service = StepTrackingService();
      await service.create(request);
      GoalTracker().updateStepTaken(request.totalSteps);
      GoalTracker().updateCalorieBurnt((request.caloriesBurned ?? 0.0).ceil());
      setState(() {
        _isSaved = true;
      });
      Fluttertoast.showToast(msg: 'Step session saved successfully!');
    } catch (e) {
      Fluttertoast.showToast(msg: 'Failed to save step session: $e');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Colors.transparent,
        title: Text("Report"),
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(8.0),
          child: Builder(builder: (context) {
            if (widget.stepSession.steps.isEmpty) {
              return Center(
                child: IntrinsicHeight(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.center,
                    children: [
                      Icon(
                        Icons.error,
                        color: Colors.red,
                        size: 48,
                      ),
                      Text(
                        "Sorry!. We could not generate the report for this session.",
                        style: TextStyle(color: Colors.red, fontSize: 22),
                        textAlign: TextAlign.center,
                      )
                    ],
                  ),
                ),
              );
            }

            return SingleChildScrollView(
              child: Column(
                spacing: 20,
                children: [
                  StepGraph(stepSession: widget.stepSession),
                  CaloricGraph(stepSession: widget.stepSession),
                  CircularGraph(
                    distance: StepSessionMetrics(
                      stepPeriods: widget.stepSession.steps,
                      stride: widget.stepSession.stride,
                    ).distance,
                  ),
                ],
              ),
            );
          }),
        ),
      ),
      bottomNavigationBar: Ink(
        color: Colors.redAccent,
        height: 40,
        width: MediaQuery.of(context).size.width * 0.9,
        child: InkWell(
          onTap: () {
            Navigator.of(context).pushAndRemoveUntil(
              MaterialPageRoute(builder: (context) => RootPage()),
                  (_) => false,
            );
          },
          child: Center(
            child: Text(
              "Home",
              style: TextStyle(color: Colors.black, fontSize: 16),
            ),
          ),
        ),
      ),
    );
  }
}
