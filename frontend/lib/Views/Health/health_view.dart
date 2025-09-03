import 'package:fitbite/Bloc/NotificationService/NotificationService.dart';
import 'package:fitbite/Views/Health/bio_tracker_list.dart';
import 'package:fitbite/Views/Health/calorie_intake_section.dart';
import 'package:fitbite/Views/Health/health_overview_card.dart';
import 'package:fitbite/Views/StepTracking/start_step_tracking.dart';
import 'package:flutter/material.dart';

class HealthView extends StatefulWidget {
  const HealthView({super.key});

  @override
  _HealthViewState createState() => _HealthViewState();
}

class _HealthViewState extends State<HealthView> {
  String _selectedPeriod = 'Last Week';
  final List<String> _periods = ['Last Day', 'Last Week', 'Last Month'];
  double _bmi = 0.0;
  double _weight = 70.0;
  double _height = 1.75;

  /*
  Calculates the Body Mass Index (BMI) based on weight and height.
  @param: None
  @return: None
  */
  void _calculateBMI() {
    setState(() {
      _bmi = _weight / (_height * _height);
    });
  }

  @override
  void initState() {
    super.initState();
    _calculateBMI();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      resizeToAvoidBottomInset: true,
      appBar: AppBar(
        title: const Text("Health"),
        // backgroundColor: Colors.black,
      ),
      // drawer: _buildCustomDrawer(), // ✅ Added Navigation Drawer
      body: Padding(
        padding: const EdgeInsets.all(8.0),
        child: SingleChildScrollView(
          padding: EdgeInsets.zero,
          child: Column(
            children: [
              HealthOverviewCard(),
              // _buildCenteredSectionTitle("Step Tracking")
              BioTrackerList(),
              SizedBox(height: 100),
              const SizedBox(height: 20),

              StartStepTracking(),
            ],
          ),
        ),
      ),
    );
  }

  /*
  Builds a styled container with a specified width.
  @param: double width - The width of the container.
  @param: Widget child - The child widget to be placed inside the container.
  @return: Widget - The constructed container widget.
  */
  Widget _buildContainer({required Widget child}) {
    return Container(
      decoration: BoxDecoration(
        color: Colors.grey[900],
        borderRadius: BorderRadius.circular(10),
      ),
      padding: const EdgeInsets.all(10),
      child: child,
    );
  }
}
