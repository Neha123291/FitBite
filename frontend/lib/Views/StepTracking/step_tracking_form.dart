import 'package:fitbite/Bloc/Models/StepSession.dart';
import 'package:fitbite/Bloc/StepTracking/step_tracking_form_params.dart';
import 'package:fitbite/Bloc/Utils/Aggregator.dart';
import 'package:fitbite/Bloc/Utils/Extensions.dart';
import 'package:fitbite/Views/StepTracking/step_tracking_result.dart';
import 'package:fitbite/Views/StepTracking/step_tracking_screen.dart';
import 'package:fitbite/Views/Utils/custom_text_field.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:syncfusion_flutter_core/theme.dart';
import 'package:syncfusion_flutter_sliders/sliders.dart';

class StepTrackingForm extends StatefulWidget {
  const StepTrackingForm({super.key});

  @override
  State<StepTrackingForm> createState() => _StepTrackingFormState();
}

class _StepTrackingFormState extends State<StepTrackingForm> {
  final StepTrackingFormParams stepTrackingFormParams =
      StepTrackingFormParams(tag: "", timer: Duration(minutes: 5));


  // Normal walking = 3.5 METs
  // Brisk walking = 4.3 METs
  // Running = 9.8 METs

  final Map<String,double> _suggestions = {
    'Casual':2.2,
    'Brisk Walk':3.8,
    'Jogging':5.5,
    'Running':9.0,
    'Exercise':6.5,
    'Stair Climbing':10
  };
  final TextEditingController _tagController = TextEditingController(text: '');
  final TextEditingController _userWeightController =
      TextEditingController(text: '84');
  final TextEditingController _userHeightController =
      TextEditingController(text: '162');
  final TextEditingController _timeController =
      TextEditingController(text: '5');

  CrossFadeState _widgetState = CrossFadeState.showFirst;

  @override
  Widget build(BuildContext context) {
    return AnimatedContainer(
      duration: Duration(milliseconds: 400),
      child: Padding(
        padding: const EdgeInsets.all(8.0),
        child: AnimatedCrossFade(
          firstChild: trackingForm(),
          secondChild: userForm(),
          crossFadeState: _widgetState,
          duration: Duration(milliseconds: 400),
        ),
      ),
    );
  }

  Widget trackingForm() {
    return Container(
      constraints: BoxConstraints.expand(
          height: MediaQuery.of(context).size.height * 0.7),
      child: Padding(
        padding:
            EdgeInsets.only(bottom: MediaQuery.of(context).viewInsets.bottom),
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            spacing: 30.0,
            children: [
              Text("Step Tracking Activity", style: TextStyle(fontSize: 24)),
              Padding(
                padding: const EdgeInsets.only(top: 20, bottom: 10),
                child: CustomTextField(
                  controller: _tagController,
                  labelText: "Tag your activity",
                  obscureText: false,
                  onChanged: (value) {
                    setState(() {
                      stepTrackingFormParams.tag = value;
                    });
                  },
                  // Add this
                  suffixIcon: null,
                ),
              ),
              SizedBox(
                width: MediaQuery.of(context).size.width,
                child: Wrap(
                  spacing: 10,
                  children: _suggestions.keys.toList()
                      .mapWithIndex<Padding>((item, index) => Padding(
                            padding: const EdgeInsets.all(0.0),
                            child: ChoiceChip(
                              label: Text(item),
                              showCheckmark: false,
                              selected: stepTrackingFormParams.tag == item,
                              onSelected: (_) {
                                setState(() {
                                  stepTrackingFormParams.tag = item;
                                  _tagController.text = item;
                                });
                              },
                              selectedColor: Colors.white,
                            ),
                          ))
                      .toList(),
                ),
              ),
              CustomTextField(
                controller: _timeController,
                keyboardType: TextInputType.number,
                inputFormatter: [FilteringTextInputFormatter.digitsOnly],
                labelText: "Duration",
                onChanged: (value) {
                  if (value.isEmpty) {
                    return;
                  }
                  int minutes = double.parse(value.toString()).ceil();
                  if (minutes > 15) {
                    Fluttertoast.showToast(
                        msg:
                            "Timer cannot be grater than ${stepTrackingFormParams.maxTime.inMinutes}");
                    _timeController.text = "3";
                    stepTrackingFormParams.timer = Duration(minutes: 3);
                  }
                },
                suffixIcon: TextButton(
                    onPressed: () {},
                    child: const Text(
                      "Mins",
                      textAlign: TextAlign.center,
                      style: TextStyle(color: Colors.white),
                    )),
              ),
              SizedBox(
                  child: SfSliderTheme(
                      data: SfSliderThemeData(
                          tooltipBackgroundColor: Colors.white),
                      child: SfSlider(
                          value: double.parse(_timeController.text),
                          min: 0,
                          max: stepTrackingFormParams.maxTime.inMinutes,
                          interval:
                              stepTrackingFormParams.maxTime.inMinutes / 5,
                          showLabels: true,
                          enableTooltip: true,
                          activeColor: Colors.white,
                          showTicks: true,
                          minorTicksPerInterval: 1,
                          onChanged: (value) {
                            if (value.toString().isEmpty) {
                              return;
                            }
                            setState(() {
                              int minutes =
                                  double.parse(value.toString()).ceil();
                              _timeController.text = minutes.toString();
                              stepTrackingFormParams.timer =
                                  Duration(minutes: minutes);
                            });
                          }))),
              Padding(
                padding: const EdgeInsets.all(8.0),
                child: SizedBox(
                    width: double.infinity,
                    child: ElevatedButton(
                      onPressed: () {
                        try {
                          stepTrackingFormParams.validateTags();
                          setState(() {
                            _widgetState = CrossFadeState.showSecond;
                          });
                        } catch (error) {
                          Fluttertoast.showToast(msg: error.toString());
                        }
                      },
                      style: ElevatedButton.styleFrom(
                        backgroundColor: Colors.white,
                        foregroundColor: Colors.black,
                        padding:
                            EdgeInsets.symmetric(vertical: 15, horizontal: 30),
                      ),
                      child: Text("Proceed"),
                    )),
              )
            ],
          ),
        ),
      ),
    );
  }

  Widget userForm() {
    return Padding(
      padding:
          EdgeInsets.only(bottom: MediaQuery.of(context).viewInsets.bottom),
      child: IntrinsicHeight(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          spacing: 30.0,
          children: [
            Text("We need more information to unravel the mystery!",
                style: TextStyle(fontSize: 24)),
            CustomTextField(
              controller: _userHeightController,
              labelText: "Height in cm",
              keyboardType: TextInputType.number,
              inputFormatter: [FilteringTextInputFormatter.digitsOnly],
              obscureText: false,
              suffixIcon: null,
            ),
            CustomTextField(
              controller: _userWeightController,
              labelText: "Weight in Kgs",
              keyboardType: TextInputType.number,
              inputFormatter: [FilteringTextInputFormatter.digitsOnly],
              obscureText: false,
              suffixIcon: null,
            ),
            Padding(
              padding: const EdgeInsets.all(8.0),
              child: SizedBox(
                  width: double.infinity,
                  child: ElevatedButton(
                    onPressed: () {
                      try {
                        stepTrackingFormParams.height =
                            int.parse(_userHeightController.text);
                        stepTrackingFormParams.weight =
                            int.parse(_userWeightController.text);
                        stepTrackingFormParams.validaHeightWeight();

                        StepSession session = StepSession(
                            durationInMinutes:
                                stepTrackingFormParams.timer.inMinutes,
                            userWeight: stepTrackingFormParams.weight,
                            userHeight: stepTrackingFormParams.height,
                            stepPeriods: [],
                            met: _suggestions[_tagController.text] ?? 2.2);
                        // session.steps = generateStepData(20, 20);
                        Navigator.of(context).pushAndRemoveUntil(
                            MaterialPageRoute(
                                builder: (_) =>
                                    StepTrackingScreen(session: session)),
                            (_) => false);
                      } catch (error) {
                        Fluttertoast.showToast(msg: error.toString());
                      }
                    },
                    style: ElevatedButton.styleFrom(
                      backgroundColor: Colors.white,
                      foregroundColor: Colors.black,
                      padding:
                          EdgeInsets.symmetric(vertical: 15, horizontal: 30),
                    ),
                    child: Text("Start"),
                  )),
            )
          ],
        ),
      ),
    );
  }
}
