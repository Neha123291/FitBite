import 'dart:async';

import 'package:fitbite/Bloc/Environment/environment.dart';
import 'package:fitbite/Bloc/Logger/Loggers.dart';
import 'package:fitbite/Bloc/Logger/main.dart';
import 'package:fitbite/Bloc/Utils/Constants.dart';
import 'package:fitbite/Bloc/Utils/GoalTracker.dart';
import 'package:fitbite/Views/RootPage/root_page.dart';
import 'package:fitbite/Views/Splash/splash_screen.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

void main() {
  runZonedGuarded(() async {
    Environment.checkDebugMode();
    WidgetsFlutterBinding.ensureInitialized();
    await enableLogs();

    GoalTracker().init();

    runApp(FitbiteApp());
  }, (error, stackTrace) {
    logError(error: error, stackTrace: stackTrace);
  });
}

class FitbiteApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'FitBite',
      theme: ThemeData(
        appBarTheme: AppBarTheme(backgroundColor: AppColors().secondaryColor),
        textTheme: TextTheme(
            displayLarge: GoogleFonts.rubik(
                fontSize: 24, color: AppColors().primaryTextColor),
            titleLarge: GoogleFonts.rubik(
                fontSize: 24, color: AppColors().primaryTextColor),
            bodyMedium: GoogleFonts.rubik(
                fontSize: 14, color: AppColors().primaryTextColor),
            bodySmall: GoogleFonts.rubik(
                fontSize: 12, color: AppColors().primaryTextColor),
            bodyLarge: GoogleFonts.rubik(
                fontSize: 16, color: AppColors().primaryTextColor)),
        colorScheme: ColorScheme(
          brightness: Brightness.dark,
          primary: AppColors().primaryColor,
          onPrimary: AppColors().primaryColor,
          secondary: AppColors().secondaryColor,
          onSecondary: AppColors().secondaryColor,
          surface: AppColors().primaryColor,
          // AppBar Color
          onSurface: AppColors().primaryTextColor,
          error: AppColors().errorTextColor,
          onError: AppColors().errorTextColor,
        ),
      ),
      home: SplashScreen(),
    );
  }
}
