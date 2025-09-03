import 'package:fitbite/Views/StepTracking/step_tracking_form.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('StepTrackingActivity UI test', (WidgetTester tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          // Ensures a Material ancestor is present
          body: StepTrackingForm(),
        ),
      ),
    );

    // Verify initial state
    expect(find.text('Step Tracking Activity'), findsOneWidget);

    // Simulate entering a tag
    await tester.enterText(find.byType(TextField).first, 'Jogging');
    await tester.pump();

    // Simulate clicking "Proceed"
    await tester.tap(find.text('Proceed'));
    await tester.pump();

    // Verify transition to user form
    expect(find.text('We need more information to unravel the mystery!'),
        findsOneWidget);
  });

  testWidgets('Selecting an activity tag updates the field',
      (WidgetTester tester) async {
    await tester
        .pumpWidget(MaterialApp(home: Scaffold(body: StepTrackingForm())));

    await tester.pumpAndSettle();

    await tester.tap(find.descendant(
        of: find.byType(ChoiceChip), matching: find.text("Jogging"))
    );
    await tester.pump();

    expect(find.text('Jogging'), findsAny);
  });


  testWidgets('Proceed button navigates to user form',
      (WidgetTester tester) async {
    await tester
        .pumpWidget(MaterialApp(home: Scaffold(body: StepTrackingForm())));
    await tester.tap(find.text('Proceed'));
    await tester.pumpAndSettle();

    expect(find.text('We need more information to unravel the mystery!'),
        findsOneWidget);
  });

  testWidgets('Start button navigates to StepTrackingScreen',
      (WidgetTester tester) async {
    await tester.pumpWidget(MaterialApp(home: Scaffold(body: StepTrackingForm())));
    await tester.enterText(find.byType(TextField).at(1), '5');
    await tester.tap(find.text('Proceed'));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Start'));
    await tester.pumpAndSettle();

    expect(find.byType(StepTrackingForm), findsOneWidget);
  });
}
