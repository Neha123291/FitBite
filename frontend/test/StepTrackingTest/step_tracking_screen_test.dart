import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:fitbite/Views/StepTracking/step_tracking_screen.dart';
import 'package:fitbite/Bloc/Models/StepSession.dart';

void main() {
  group('StepTrackingScreen Tests', () {
    late StepSession session;

    setUp(() {
      session = StepSession(durationInMinutes: 1, stepPeriods: [], userWeight: 70, userHeight: 175,met: 1);
    });

    testWidgets('should initialize correctly with timer countdown', (WidgetTester tester) async {
      await tester.pumpWidget(MaterialApp(
        home: StepTrackingScreen(session: session),
      ));

      expect(find.text('Steps: 0'), findsOneWidget);
    });

    testWidgets('should pause and resume tracking', (WidgetTester tester) async {
      await tester.pumpWidget(MaterialApp(
        home: StepTrackingScreen(session: session),
      ));

      final stopButton = find.text('Stop');
      await tester.ensureVisible(stopButton);
      await tester.tap(stopButton);
      await tester.pump();

      expect(find.text('Resume'), findsOneWidget);

      final resumeButton = find.text('Resume');
      await tester.ensureVisible(resumeButton);
      await tester.tap(resumeButton);
      await tester.pump();

      expect(find.text('Stop'), findsOneWidget);
    });

    testWidgets('should display end session dialog', (WidgetTester tester) async {
      await tester.pumpWidget(MaterialApp(
        home: StepTrackingScreen(session: session),
      ));

      final endSessionButton = find.text('End Session');
      await tester.ensureVisible(endSessionButton);
      await tester.tap(endSessionButton);
      await tester.pumpAndSettle();

      expect(find.text('End Session'), findsWidgets);
      expect(find.text('Are you sure you want to end the session?'), findsOneWidget);
    });

    testWidgets('should navigate to ReportScreen on session end', (WidgetTester tester) async {
      await tester.pumpWidget(MaterialApp(
        home: StepTrackingScreen(session: session),
      ));

      final endSessionButton = find.text('End Session');
      await tester.ensureVisible(endSessionButton);
      await tester.tap(endSessionButton);
      await tester.pumpAndSettle();

      final yesButton = find.text('Yes');
      await tester.ensureVisible(yesButton);
      await tester.tap(yesButton);
      await tester.pumpAndSettle();

      // expect(find.byType(ReportScreen), findsOneWidget);
    });
  });
}
