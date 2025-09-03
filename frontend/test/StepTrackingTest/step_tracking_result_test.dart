import 'package:fitbite/Bloc/Models/StepSession.dart';
import 'package:fitbite/Bloc/Utils/Aggregator.dart';
import 'package:fitbite/Views/StepTracking/step_tracking_result.dart';
import 'package:fitbite/Views/Utils/Graphs/StepGraph/step_tracking_bar_graph.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('Step Report Screen UI Test', (WidgetTester tester) async {
    StepSession stepSession = StepSession(
        durationInMinutes: 15,
        userWeight: 62,
        userHeight: 162,
        stepPeriods: [],
        met: 3.18);
    stepSession.steps = generateStepData(20, 15);

    await tester.runAsync(() async {
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: StepTrackingResult(
                stepSession: stepSession
            ),
          ),
        ),
      );
    });

    // Verify the title
    expect(find.text('Report'), findsOneWidget);

    // Verify Step section and values
    expect(find.text('Step'), findsOne);
    expect(find.text('Max Step'), findsOneWidget);
    expect(find.text('Min. Step'), findsOneWidget);
    expect(find.text('Avg.'), findsOneWidget);

    // Verify Bar Chart exists
    expect(find.byType(BarGraph), findsAtLeast(1));

    // Verify Total Steps and Distance
    expect(find.text('Total Steps'), findsOneWidget);
    expect(find.text('Distance'), findsOneWidget);

    // Verify Caloric Burn section
    expect(find.text('Caloric Burn'), findsOneWidget);

    // Verify Home button at the bottom
    expect(find.text('Home'), findsOneWidget);

    await tester.pumpAndSettle();
  });
}
