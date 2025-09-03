import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:flutter/material.dart';
import 'package:phosphor_flutter/phosphor_flutter.dart';

class UpdateGoalTracker extends StatefulWidget {
  const UpdateGoalTracker({super.key});

  @override
  State<UpdateGoalTracker> createState() => _UpdateGoalTrackerState();
}

class _UpdateGoalTrackerState extends State<UpdateGoalTracker> {
  final GoalTracker _goalTracker = GoalTracker();

  int stepsGoal = GoalTracker().stepGoal;

  @override
  void initState() {
    super.initState();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
        appBar: AppBar(
          backgroundColor: Colors.transparent,
          leadingWidth: 80,
          leading: TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: Text("Cancel", style: TextStyle(color: Colors.green))),
        ),
        body: Padding(
          padding: const EdgeInsets.all(8.0),
          child: Column(
            children: [
              Center(
                child: Text("Step Goal",
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 30,
                        fontWeight: FontWeight.w700)),
              ),
              SizedBox(
                width: MediaQuery.of(context).size.width * 0.8,
                child: Text(
                    "Set a monthly Step goal based on how active you'd like to be.",
                    textAlign: TextAlign.center,
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 14,
                        fontWeight: FontWeight.w400)),
              ),
              Center(
                child: IntrinsicWidth(
                  child: Padding(
                    padding: const EdgeInsets.all(32.0),
                    child: Row(
                      spacing: 45,
                      children: [
                        changeButtons(
                            icon: PhosphorIcons.minus(),
                            onTap: () {
                              setState(() {
                                if(stepsGoal - GoalTracker().stepFactor <= 10000){
                                  return;
                                }
                                stepsGoal -= GoalTracker().stepFactor;
                              });
                            }),
                        RichText(
                          textAlign: TextAlign.center,
                          text: TextSpan(
                              text: stepsGoal.toString(),
                              style: TextStyle(
                                  fontSize: 32,
                                  color: Colors.white,
                                  fontWeight: FontWeight.w600),
                              children: [
                                TextSpan(text: "\n"),
                                TextSpan(
                                    text: "Steps / Month",
                                    style: TextStyle(
                                        fontSize: 16,
                                        color: Colors.white,
                                        fontWeight: FontWeight.w600)),
                              ]),
                        ),
                        changeButtons(
                            icon: PhosphorIcons.plus(),
                            onTap: () {
                              setState(() {
                                stepsGoal += GoalTracker().stepFactor;
                              });
                            })
                      ],
                    ),
                  ),
                ),
              ),
              Expanded(
                child: Padding(
                  padding: const EdgeInsets.all(16.0),
                  child: Align(
                    alignment: Alignment.bottomCenter,
                    child: TextButton(
                        style: TextButton.styleFrom(
                          backgroundColor: Color.fromRGBO(104, 104, 104, 0.6),
                          minimumSize:
                              Size(MediaQuery.of(context).size.width * 0.9, 10),
                          shape: RoundedRectangleBorder(
                            borderRadius:
                                const BorderRadius.all(Radius.circular(8)),
                          ),
                        ),
                        onPressed: () {
                          GoalTracker().updateStepGoal(stepsGoal);
                          Navigator.of(context).pop();
                        },
                        child: Text("Update Step Goal",
                            style:
                                TextStyle(color: Colors.green, fontSize: 16))),
                  ),
                ),
              )
            ],
          ),
        ));
  }

  Widget changeButtons(
      {required IconData icon, required GestureTapCallback onTap}) {
    const double widthHeight = 40;
    return InkWell(
      borderRadius: BorderRadius.all(Radius.circular(100.0)),
      onTap: onTap,
      child: Ink(
        width: widthHeight,
        height: widthHeight,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: Colors.redAccent,
        ),
        child: Icon(icon, color: Colors.black),
      ),
    );
  }
}
