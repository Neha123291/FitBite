import 'package:fitbite/Bloc/Models/StepSession.dart';
import 'package:fitbite/Bloc/Models/StepTimestamp.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  // StepTimestamp Test Cases
  group('StepTimestamp Model Tests', () {
    test('should create a valid StepTimestamp', () {
      final timestamp = StepTimestamp(
        steps: 100,
        startTime: DateTime(2025, 1, 1, 10, 0),
        endTime: DateTime(2025, 1, 1, 10, 10),
      );
      expect(timestamp.steps, equals(100));
      expect(timestamp.startTime, equals(DateTime(2025, 1, 1, 10, 0)));
      expect(timestamp.endTime, equals(DateTime(2025, 1, 1, 10, 10)));
    });
  });

  // StepSession Test Cases
  group('StepSession Model Tests', () {
    test('should create a valid StepSession', () {
      final session = StepSession(
        durationInMinutes: 30,
        userWeight: 70,
        met: 1,
        userHeight: 175,
        stepPeriods: [],
      );
      expect(session.durationInMinutes, equals(30));
      expect(session.userWeight, equals(70.0));
      expect(session.userHeight, equals(175.0));
      expect(session.sessionStart, equals(DateTime(2025, 1, 1, 9, 0)));
      expect(session.stepPeriods, isEmpty);
    });
  });
}
