import 'package:fitbite/Views/Health/step_tracking_history.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:syncfusion_flutter_charts/charts.dart';

void main() {
  testWidgets('Health Dashboard UI Test', (WidgetTester tester) async {
    await tester.runAsync(() async {
      await tester.pumpWidget(MaterialApp(home: StepTrackingHistory()));
    });

    expect(find.text('Date Comes Here'), findsOneWidget);
    expect(find.text('Health'), findsOneWidget);

    expect(find.text('Sun'), findsOneWidget);
    expect(find.text('Mon'), findsOneWidget);
    expect(find.text('Tue'), findsOneWidget);
    expect(find.text('Wed'), findsOneWidget);
    expect(find.text('Thu'), findsOneWidget);
    expect(find.text('Fri'), findsOneWidget);
    expect(find.text('Sat'), findsOneWidget);

    expect(find.byType(CircularProgressIndicator), findsAtLeast(2));
    expect(find.byType(SfCartesianChart), findsOneWidget);

    expect(find.text('Total Step'), findsOneWidget);
    expect(find.text('Average'), findsOneWidget);
    expect(find.text('Distance'), findsOneWidget);

    expect(find.textContaining('value'), findsNWidgets(3));
  });
}
