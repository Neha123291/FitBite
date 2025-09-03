import 'dart:ui';

import 'package:flutter/material.dart';

class Constants {
  static String appName = "Fitbite";

  static String TAG = "fibite";
}

class AppColors {
  static final AppColors _instance = AppColors._();

  factory AppColors() => _instance;

  AppColors._();



  final Color primaryColor = Color.fromRGBO(18, 18, 18, 1.0);

  final Color secondaryColor = Color.fromRGBO(37, 37, 37, 1.0);

  final Color primaryTextColor =  Color.fromRGBO(255, 255, 255, 1.0);
  final Color secondaryTextColor =  Color.fromRGBO(142, 142, 142, 1.0);

  final Color errorTextColor = Colors.red;


}
