import 'package:fitbite/Bloc/Utils/Constants.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Views/Goals/goal_tracker.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class HealthOverviewCard extends StatefulWidget {
  HealthOverviewCard(
      {super.key});

  @override
  State<HealthOverviewCard> createState() => _HealthOverviewCardState();
}

class _HealthOverviewCardState extends State<HealthOverviewCard>
    with SingleTickerProviderStateMixin {
  AnimationController? _controller;

  Animation<double>? _animation;

  GoalTracker goalTracker = GoalTracker();


  double get upperBoundProgress{
    return goalTracker.fitScore / goalTracker.maxFitScore;
  }

  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    _controller = AnimationController(
        duration: const Duration(seconds: 1),
        vsync: this,
        upperBound: upperBoundProgress,
        lowerBound: 0.0);
    _animation =
        CurvedAnimation(parent: _controller!, curve: Curves.easeInOutBack);
    if(upperBoundProgress>0.0){
      _controller?.forward();
    }
  }

  @override
  void dispose() {
    _controller?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: () {
        Navigator.of(context)
            .push(MaterialPageRoute(builder: (_) => GoalTrackerScreen()));
      },
      child: Card(
        color: Color.fromRGBO(64, 116, 250, 1.0),
        child: SizedBox(
          width: MediaQuery.of(context).size.width * 0.9,
          child: Padding(
            padding: const EdgeInsets.all(8.0),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        "Fit Score",
                        style: GoogleFonts.rubik(
                            fontSize: 24, fontWeight: FontWeight.bold),
                      ),
                      RichText(
                        text: TextSpan(
                            text: "${goalTracker.fitScore.ceil()} / ${goalTracker.maxFitScore} ",
                            style: TextStyle(
                                fontSize: 12, fontWeight: FontWeight.bold),
                            children: [
                              TextSpan(
                                  text: "Completed",
                                  style:
                                      TextStyle(fontWeight: FontWeight.normal))
                            ]),
                      )
                    ],
                  ),
                ),
                Expanded(
                  child: Padding(
                    padding: const EdgeInsets.all(8.0),
                    child: Center(
                      child: AnimatedBuilder(
                          animation: _animation!,
                          builder: (context, animation) {
                            return SizedBox(
                              width: 100,
                              height: 100,
                              child: CircularProgressIndicator(
                                value: _controller?.value,
                                strokeWidth: 16.0,
                                backgroundColor:
                                    Colors.grey.shade400.withOpacity(0.4),
                                color: AppColors().primaryTextColor,
                                strokeCap: StrokeCap.round,
                              ),
                            );
                          }),
                    ),
                  ),
                )
              ],
            ),
          ),
        ),
      ),
    );
  }
}
