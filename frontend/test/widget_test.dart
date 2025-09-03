// import 'package:fitbite/Views/Profile/profile_view.dart';
// import 'package:flutter/material.dart';
// import 'package:flutter_test/flutter_test.dart';
// void main() {
//   group('ProfileView Tests', () {
//     testWidgets('Profile page loads expected sections', (WidgetTester tester) async {
//       await tester.pumpWidget(const MaterialApp(home: ProfileView()));
//
//       // List of expected sections (generic, not tied to specific names)
//       List<String> expectedSections = ['Meal Preferences', 'Health', 'Personal Information', 'Notifications', 'Settings'];
//
//       // Verify each section exists
//       for (var section in expectedSections) {
//         expect(find.text(section), findsOneWidget);
//       }
//     });
//
//     testWidgets('Profile page displays user information', (WidgetTester tester) async {
//       await tester.pumpWidget(const MaterialApp(home: ProfileView()));
//
//       // Check if a name is displayed (assuming the UI has a text widget for it)
//       expect(find.byType(Text), findsWidgets);
//
//       // Ensure there is at least one profile picture
//       expect(find.byType(CircleAvatar), findsWidgets);
//     });
//
//     testWidgets('Navigation buttons work correctly', (WidgetTester tester) async {
//       await tester.pumpWidget(const MaterialApp(home: ProfileView()));
//
//       // Find and tap any button that triggers navigation
//       final Finder buttons = find.byType(ElevatedButton);
//
//       if (buttons.evaluate().isNotEmpty) {
//         await tester.tap(buttons.first);
//         await tester.pumpAndSettle();
//
//         // Verify that ProfileView is no longer on screen (assumes navigation occurs)
//         expect(find.byType(ProfileView), findsNothing);
//       }
//     });
//   });
// }
