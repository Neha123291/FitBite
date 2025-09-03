import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Views/Health/bio_tracker_card.dart';
import 'package:fitbite/Views/Health/calorie_intake_section.dart';
import 'package:fitbite/Views/Health/step_tracking_history.dart';
import 'package:flutter/material.dart';
import 'package:phosphor_flutter/phosphor_flutter.dart';

class BioTrackerList extends StatelessWidget {
  BioTrackerList({super.key});

  @override
  Widget build(BuildContext context) {
    return GridView.count(
      crossAxisCount: 2,
      shrinkWrap: true,
      physics: NeverScrollableScrollPhysics(),
      padding: EdgeInsets.all(8.0),
      mainAxisSpacing: 4,
      crossAxisSpacing: 6,
      children: [
        BioTrackerCard(
            title: "Steps",
            color: Colors.redAccent,
            subTitle: "Keep moving, Stay Active!",
            progressValue: GoalTracker().stepProgress,
            onTap: () {
              Navigator.of(context).push(
                  MaterialPageRoute(builder: (_) => StepTrackingHistory()));
            },
            progressIndicatorIcon: Icons.directions_walk),

        BioTrackerCard(
            title: "Calories",
            color: Colors.deepOrangeAccent,
            subTitle: "Energy Expended, Progress made!",
            progressValue: GoalTracker().calorieProgress,
            onTap: () {
              Navigator.of(context).push(MaterialPageRoute(
                builder: (_) => CalorieIntakeSection(),
              ));
            },
            progressIndicatorIcon: PhosphorIcons.fire()),
      ],
    );
  }
}
