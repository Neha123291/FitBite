import 'dart:async';
import 'dart:io';

import 'package:fitbite/Bloc/Models/StepData.dart';
import 'package:fitbite/Views/StepTracking/step_tracking_result.dart';
import 'package:flutter/material.dart';
import 'package:pedometer/pedometer.dart';
import 'package:permission_handler/permission_handler.dart';

import '../../Bloc/Models/StatusInfo.dart';
import '../../Bloc/Models/StepSession.dart';
import '../../Bloc/Models/StepTimestamp.dart';
import '../Utils/custom_button.dart';

class StepTrackingScreen extends StatefulWidget {
  final StepSession session;

  const StepTrackingScreen({Key? key, required this.session}) : super(key: key);

  @override
  _StepTrackingScreenState createState() => _StepTrackingScreenState();
}

class _StepTrackingScreenState extends State<StepTrackingScreen> {
  late Stream<StepCount> _stepCountStream;
  late Stream<PedestrianStatus> _pedestrianStatusStream;
  int? _initialSteps;
  int _displayedSteps = 0;
  int _latestSessionSteps = 0;
  String _status = '?';

  // Timer variables
  late int _remainingSeconds;
  Timer? _timer;
  bool _isPaused = false;

  // Active tracking period variables
  int _activePeriodStartSteps = 0;
  DateTime _activePeriodStartTime = DateTime.now();

  @override
  void initState() {
    super.initState();
    // Initialize countdown timer (convert minutes to seconds)
    _remainingSeconds = widget.session.durationInMinutes * 60;
    _startTimer();
    initPlatformState();
    // When session starts, active period begins at 0 session steps.
    _activePeriodStartSteps = 0;
    _activePeriodStartTime = DateTime.now();
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  // Countdown timer
  void _startTimer() {
    _timer = Timer.periodic(Duration(seconds: 1), (Timer t) {
      if (!_isPaused) {
        setState(() {
          if (_remainingSeconds > 0) {
            _remainingSeconds--;
          } else {
            // Time ended: end session automatically.
            _endSession();
            t.cancel();
          }
        });
      }
    });
  }

  // Format seconds as mm:ss.
  String get _formattedTime {
    int minutes = _remainingSeconds ~/ 60;
    int seconds = _remainingSeconds % 60;
    return '${minutes.toString().padLeft(2, '0')}:${seconds.toString().padLeft(2, '0')}';
  }

  // Pedometer listener: update session steps.
  void onStepCount(StepCount event) {
    _initialSteps ??= event.steps;
    int sessionSteps = event.steps - _initialSteps!;
    int diff = sessionSteps - _latestSessionSteps;
    if(diff!=0) {
      widget.session.steps
        .add(StepData(diff, DateTime.now().millisecondsSinceEpoch));
    }
    _latestSessionSteps = sessionSteps;
    if (!_isPaused) {
      setState(() {
        // Total steps = steps from completed active periods + current active period steps.
        _displayedSteps = widget.session.stepPeriods
                .fold(0, (sum, period) => sum + period.steps) +
            (sessionSteps - _activePeriodStartSteps);
      });
    }
  }

  void onPedestrianStatusChanged(PedestrianStatus event) {
    setState(() {
      _status = event.status;
    });
  }

  void onStepCountError(error) {
    // Optionally handle error.
    print(error);
  }

  void onPedestrianStatusError(error) {
    setState(() {
      _status = 'Pedestrian Status not available';
    });
  }

  Future<bool> _checkActivityRecognitionPermission() async {
    bool granted = false;

    if (Platform.isAndroid) {
      granted = await Permission.activityRecognition.isGranted;
      if (!granted) {
        granted = await Permission.activityRecognition.request() ==
            PermissionStatus.granted;
      }
    } else {
      granted = await Permission.sensors.request() == PermissionStatus.granted;
    }
    return granted;
  }

  Future<void> initPlatformState() async {
    bool granted = await _checkActivityRecognitionPermission();
    if (!granted) {
      // Handle permission not granted if needed.
      return;
    }
    _pedestrianStatusStream = Pedometer.pedestrianStatusStream;
    _pedestrianStatusStream
        .listen(onPedestrianStatusChanged)
        .onError(onPedestrianStatusError);

    _stepCountStream = Pedometer.stepCountStream;
    _stepCountStream.listen(onStepCount).onError(onStepCountError);
  }

  // Pause tracking: record the current active period
  void _pauseTracking() {
    if (!_isPaused) {
      setState(() {
        _isPaused = true;
      });
      int activePeriodSteps = _latestSessionSteps - _activePeriodStartSteps;
      widget.session.stepPeriods.add(
        StepTimestamp(
          steps: activePeriodSteps,
          startTime: _activePeriodStartTime,
          endTime: DateTime.now(),
        ),
      );
    }
  }

  // Resume tracking: start new active period.
  void _resumeTracking() {
    if (_isPaused) {
      setState(() {
        _isPaused = false;
        _activePeriodStartSteps = _latestSessionSteps;
        _activePeriodStartTime = DateTime.now();
      });
    }
  }

  Future<bool?> showEndSessionConfirmationDialog(BuildContext context) {
    return showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('End Session'),
        content: Text('Are you sure you want to end the session?'),
        actions: [
          Theme(
            data: Theme.of(context).copyWith(
              elevatedButtonTheme: ElevatedButtonThemeData(
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.blue,
                  foregroundColor: Colors.white,
                ),
              ),
            ),
            child: CustomButton(
              text: 'No',
              onPressed: () => Navigator.pop(context, false),
            ),
          ),
          Theme(
            data: Theme.of(context).copyWith(
              elevatedButtonTheme: ElevatedButtonThemeData(
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.blue,
                  foregroundColor: Colors.white,
                ),
              ),
            ),
            child: CustomButton(
              text: 'Yes',
              onPressed: () => Navigator.pop(context, true),
            ),
          ),
        ],
      ),
    );
  }

  // Ask confirmation before ending the session.
  Future<void> _confirmEndSession() async {
    bool? shouldEnd = await showEndSessionConfirmationDialog(context);
    if (shouldEnd == true) {
      _endSession();
    }
  }

  void _endSession() {
    if (!_isPaused) {
      int activePeriodSteps = _latestSessionSteps - _activePeriodStartSteps;
      widget.session.stepPeriods.add(
        StepTimestamp(
          steps: activePeriodSteps,
          startTime: _activePeriodStartTime,
          endTime: DateTime.now(),
        ),
      );
    }
    widget.session.sessionEnd = DateTime.now();
    Navigator.pushReplacement(
      context,
      MaterialPageRoute(
          builder: (context) =>
              StepTrackingResult(stepSession: widget.session)),
    );
  }

// Override the back button: show confirmation dialog.
  Future<bool> _onWillPop() async {
    bool? shouldEnd = await showEndSessionConfirmationDialog(context);
    if (shouldEnd == true) {
      _endSession();
      return true;
    }
    return false;
  }

  @override
  Widget build(BuildContext context) {
    double screenWidth = MediaQuery.of(context).size.width;
    double circleSize = screenWidth * 0.8; // Circle size is 80% of screen width
    double progress =
        _remainingSeconds / (widget.session.durationInMinutes * 60);

    StatusInfo statusInfo = _getStatusInfo();

    return WillPopScope(
      onWillPop: _onWillPop,
      child: Scaffold(
        backgroundColor: Colors.black,
        body: SafeArea(
          child: Column(
            children: [
              _buildProgressCircle(circleSize, progress, statusInfo),
              _buildBottomButtons(),
            ],
          ),
        ),
      ),
    );
  }

  /// Return status icon, text, and color based on session state
  StatusInfo _getStatusInfo() {
    if (_isPaused) {
      return StatusInfo(Icons.pause, 'Paused', Colors.orange);
    }

    switch (_status) {
      case 'walking':
        return StatusInfo(Icons.directions_walk, _status, Colors.green);
      case 'stopped':
        return StatusInfo(Icons.accessibility_new, _status, Colors.redAccent);
      default:
        return StatusInfo(Icons.error, _status, Colors.white);
    }
  }

  /// Build circular progress indicator with status info
  Widget _buildProgressCircle(
      double circleSize, double progress, StatusInfo statusInfo) {
    return Expanded(
      child: Center(
        child: Stack(
          alignment: Alignment.center,
          children: [
            SizedBox(
              width: circleSize,
              height: circleSize,
              child: CircularProgressIndicator(
                value: progress,
                strokeWidth: 15,
                backgroundColor: Colors.red.shade900,
                valueColor: AlwaysStoppedAnimation<Color>(Colors.redAccent),
              ),
            ),
            Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Icon(statusInfo.icon, size: 30, color: statusInfo.color),
                SizedBox(height: 30),
                Text(
                  _formattedTime,
                  style: TextStyle(
                      fontSize: 90,
                      fontWeight: FontWeight.bold,
                      color: Colors.white),
                ),
                SizedBox(height: 30),
                Text(
                  'Steps: $_displayedSteps',
                  style: TextStyle(fontSize: 30, color: Colors.white),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  /// Build 'Resume/Stop', and 'End Session' buttons at bottom of screen
  Widget _buildBottomButtons() {
    return Align(
      alignment: Alignment.bottomCenter,
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Row(
          spacing: 20.0,
          mainAxisAlignment: MainAxisAlignment.spaceEvenly,
          children: [
            Expanded(
              child: _buildActionButton(_isPaused ? 'Resume' : 'Stop',
                  Colors.white, Colors.black, _toggleTracking),
            ),
            Expanded(
              child: _buildActionButton('End Session', Colors.redAccent,
                  Colors.black, _confirmEndSession),
            ),
          ],
        ),
      ),
    );
  }

  /// Create elevated button with common styling
  Widget _buildActionButton(
      String text, Color bgColor, Color textColor, VoidCallback onPressed) {
    return ElevatedButton(
      style: ElevatedButton.styleFrom(
        backgroundColor: bgColor,
        foregroundColor: textColor,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(30)),
        padding: EdgeInsets.symmetric(horizontal: 40, vertical: 15),
      ),
      onPressed: onPressed,
      child: Text(text),
    );
  }

  /// Tracking toggle
  void _toggleTracking() {
    if (_isPaused) {
      _resumeTracking();
    } else {
      _pauseTracking();
    }
  }
}
