import 'package:dashed_circular_progress_bar/dashed_circular_progress_bar.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Views/Goals/update_goal_tracker.dart';
import 'package:flutter/material.dart';
import 'package:phosphor_flutter/phosphor_flutter.dart';
import 'package:url_launcher/url_launcher.dart';

class GoalTrackerScreen extends StatefulWidget {
  const GoalTrackerScreen({super.key});

  @override
  State<GoalTrackerScreen> createState() => _GoalTrackerScreenState();
}

class _GoalTrackerScreenState extends State<GoalTrackerScreen> {
  final Color primaryColor = Color.fromRGBO(64, 116, 250, 1.0);

  final ValueNotifier<double> _valueNotifier = ValueNotifier(0);

  GoalTracker goalTracker = GoalTracker();

  String _centerText({required double progress}) {
    if (progress < 10) {
      return "Your score suggests you're training for the Slow-Motion Olympics!";
    } else if (progress < 50) {
      return "You're moving up!, if fitness were WiFi, you've got atleast two bars";
    } else {
      return "If fitness were a currency, you'd be rich";
    }
  }

  double get _progress {
    return (goalTracker.fitScore / goalTracker.maxFitScore) * 100;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
        appBar: AppBar(
          leading: IconButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              icon: Icon(Icons.chevron_left, color: Colors.green)),
          title: Text("Fit Score"),
        ),
        body: SafeArea(
            child: SingleChildScrollView(
                child: Padding(
                    padding: const EdgeInsets.all(8.0),
                    child: Center(
                      child: Column(
                        children: [
                          DashedCircularProgressBar.aspectRatio(
                            aspectRatio: 1.3,
                            valueNotifier: _valueNotifier,
                            progress: _progress,
                            maxProgress: 100,
                            startAngle: 225,
                            sweepAngle: 270,
                            foregroundColor: primaryColor,
                            backgroundColor: Colors.white,
                            foregroundStrokeWidth: 15,
                            backgroundStrokeWidth: 15,
                            animation: true,
                            seekSize: 6,
                            seekColor: Colors.white,
                            child: Center(
                              child: ValueListenableBuilder(
                                  valueListenable: _valueNotifier,
                                  builder: (_, double value, __) => Column(
                                        mainAxisSize: MainAxisSize.min,
                                        children: [
                                          Text(
                                            '${_progress.ceil()}%',
                                            style: TextStyle(
                                                color: primaryColor,
                                                fontWeight: FontWeight.w300,
                                                fontSize: 60),
                                          ),
                                          SizedBox(
                                            width: MediaQuery.of(context)
                                                    .size
                                                    .width *
                                                0.4,
                                            child: Text(
                                              _centerText(progress: _progress),
                                              textAlign: TextAlign.center,
                                              style: const TextStyle(
                                                  color: Color(0xffeeeeee),
                                                  fontWeight: FontWeight.w400,
                                                  fontSize: 12),
                                            ),
                                          )
                                        ],
                                      )),
                            ),
                          ),
                          Card(
                            child: SizedBox(
                              width: MediaQuery.of(context).size.width * 0.9,
                              height: 100,
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                crossAxisAlignment: CrossAxisAlignment.center,
                                children: [
                                  Expanded(
                                    child: RichText(
                                      text: TextSpan(
                                          text: "Steps\n",
                                          style: TextStyle(
                                              color: Colors.white,
                                              fontSize: 22,
                                              fontWeight: FontWeight.w600),
                                          children: [
                                            TextSpan(
                                                text:
                                                    "${goalTracker.stepTaken} / ",
                                                style: TextStyle(
                                                    color: Colors.redAccent,
                                                    fontSize: 24,
                                                    fontWeight:
                                                        FontWeight.w400)),
                                            TextSpan(
                                                text: "${goalTracker.stepGoal}",
                                                style: TextStyle(
                                                    color: Colors.redAccent,
                                                    fontSize: 18,
                                                    fontWeight:
                                                        FontWeight.w400)),
                                          ]),
                                    ),
                                  ),
                                  IconButton(
                                      onPressed: () {
                                        showModalBottomSheet(
                                            context: context,
                                            builder: (_) =>
                                                UpdateGoalTracker()).then((_) {
                                          setState(() {});
                                        });
                                      },
                                      icon: Container(
                                        decoration: BoxDecoration(
                                            shape: BoxShape.circle,
                                            border: Border.all(
                                                color: Colors.redAccent,
                                                width: 3)),
                                        child: Padding(
                                          padding: const EdgeInsets.all(4.0),
                                          child: Icon(
                                            PhosphorIcons.plusMinus(
                                                PhosphorIconsStyle.bold),
                                            color: Colors.redAccent,
                                            size: 22,
                                          ),
                                        ),
                                      ))
                                ],
                              ),
                            ),
                          ),
                          Card(
                            child: SizedBox(
                              width: MediaQuery.of(context).size.width * 0.9,
                              height: 100,
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                crossAxisAlignment: CrossAxisAlignment.center,
                                children: [
                                  Expanded(
                                    child: RichText(
                                      text: TextSpan(
                                          text: "Calorie\n",
                                          style: TextStyle(
                                              color: Colors.white,
                                              fontSize: 22,
                                              fontWeight: FontWeight.w600),
                                          children: [
                                            TextSpan(
                                                text:
                                                    "${goalTracker.calorieBurnt} / ",
                                                style: TextStyle(
                                                    color:
                                                        Colors.deepOrangeAccent,
                                                    fontSize: 24,
                                                    fontWeight:
                                                        FontWeight.w400)),
                                            TextSpan(
                                                text:
                                                    "${goalTracker.calorieGoal} Kcal",
                                                style: TextStyle(
                                                    color:
                                                        Colors.deepOrangeAccent,
                                                    fontSize: 18,
                                                    fontWeight:
                                                        FontWeight.w400)),
                                          ]),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                          articles()
                        ],
                      ),
                    )
                )
            )
        )
    );
  }

  Widget articles() {
    return IntrinsicHeight(
      child: Column(
        children: [
          articleCard(
              title: "Exercise & fitness",
              imageUrl:
                  "https://d2icykjy7h7x7e.cloudfront.net/authors/GHyIDpymCA82aG9t0jaVvHGYWmhBELeXESjH7WUB.jpg",
              url: "https://www.health.harvard.edu/topics/exercise-and-fitness",
              subtitle:
                  "Importance of Exercise: Benefits & Recommended Types - Harvard Health"),
          articleCard(
              title: "How AI Can Help Improve Our Health",
              imageUrl:
                  "https://miro.medium.com/v2/resize:fit:1400/format:webp/1*PX_Iv5us6aSOdwBvpfTr8Q.jpeg",
              url:
                  "https://medium.com/codex/how-ai-can-help-improve-our-health-e068dd505d64",
              subtitle: "by Mariojose Palma | CodeX | Medium"),
          articleCard(
              title:
                  "Balancing Wellness: Nurturing Mental Health Amid Calorie Tracking",
              imageUrl:
                  "https://miro.medium.com/v2/resize:fit:1362/format:webp/1*6RiHe6lrp1xjoNUJfpv6eg.jpeg",
              url:
                  "https://medium.com/@thanhduydeptrai2509/balancing-wellness-nurturing-mental-health-amid-calorie-tracking-9f445dd4673e",
              subtitle:
                  "Discovering Harmony Between Nutrition Goals and Mental Well-being"),
        ],
      ),
    );
  }

  Widget articleCard({
    required String imageUrl,
    required String title,
    required String subtitle,
    required String url,
  }) {
    return GestureDetector(
      onTap: () async {
        if (await canLaunch(url)) {
          await launch(url);
        }
      },
      child: Container(
        height: 200,
        width: double.infinity,
        margin: EdgeInsets.all(8),
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(12),
          image: DecorationImage(
            image: NetworkImage(imageUrl),
            fit: BoxFit.cover,
          ),
        ),
        child: Stack(
          children: [
            Container(
              decoration: BoxDecoration(
                color: Colors.black.withOpacity(0.5),
                borderRadius: BorderRadius.circular(12),
              ),
            ),
            Align(
              alignment: Alignment.bottomCenter,
              child: Container(
                height: 30,
                decoration: BoxDecoration(
                  borderRadius:
                      BorderRadius.vertical(bottom: Radius.circular(12)),
                  boxShadow: [
                    BoxShadow(
                      color: Colors.black.withOpacity(0.3),
                      blurRadius: 10,
                      spreadRadius: -1,
                      offset: Offset(0, 8),
                    ),
                  ],
                ),
              ),
            ),
            Padding(
              padding: const EdgeInsets.all(8.0),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: TextStyle(
                      fontSize: 20,
                      fontWeight: FontWeight.bold,
                      color: Colors.white,
                      shadows: [
                        Shadow(
                          blurRadius: 4,
                          color: Colors.black54,
                          offset: Offset(1, 1),
                        ),
                      ],
                    ),
                  ),
                  SizedBox(height: 8),
                  Text(
                    subtitle,
                    textAlign: TextAlign.left,
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.white,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
