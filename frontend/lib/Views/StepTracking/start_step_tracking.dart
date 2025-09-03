import 'package:fitbite/Views/StepTracking/step_tracking_form.dart';
import 'package:flutter/material.dart';

class StartStepTracking extends StatelessWidget {
  const StartStepTracking({super.key});

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: () {
        showModalBottomSheet(
            isScrollControlled: true,
            context: context,
            enableDrag: false,
            showDragHandle: false,
            elevation: 10.0,
            builder: (_) => Padding(
                  padding: const EdgeInsets.all(8.0),
                  child: StepTrackingForm(),
                ));
      },
      child: Ink(
        width: MediaQuery.of(context).size.width * 0.9,
        decoration: BoxDecoration(
            color: Colors.redAccent,
            shape: BoxShape.rectangle,
            borderRadius: BorderRadius.all(Radius.circular(8.0))),
        child: Padding(
          padding: EdgeInsets.all(8.0),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.directions_walk,
                color: Colors.black,
              ),
              Text(
                "Start Step Tracking",
                style:
                    TextStyle(fontWeight: FontWeight.bold, color: Colors.black),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
