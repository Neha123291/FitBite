import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class CustomTextField extends StatelessWidget {
  final TextEditingController controller;
  final String labelText;
  final bool isPassword;
  final String? errorText;
  final bool obscureText;
  final Widget? suffixIcon;
  final TextInputType? keyboardType;
  final Color? cursorColor;
  List<TextInputFormatter>? inputFormatter = [];
  final Function(String)? onChanged;

  CustomTextField({
    super.key,
    required this.controller,
    required this.labelText,
    this.isPassword = false,
    this.errorText,
    this.onChanged,
    this.obscureText = false,
    this.inputFormatter,
    this.suffixIcon,
    this.keyboardType,
    this.cursorColor,
  });

  @override
  Widget build(BuildContext context) {
    return Theme(
      data: Theme.of(context).copyWith(
        textSelectionTheme: TextSelectionThemeData(
          selectionHandleColor: Colors.blueAccent, // Set selection handle color
        ),
      ),
      child: TextField(
        controller: controller,
        obscureText: obscureText,
        onChanged: this.onChanged,
        style: TextStyle(color: Colors.white),
        cursorColor: cursorColor ?? Colors.blueAccent,
        decoration: InputDecoration(
          labelText: labelText,
          labelStyle: TextStyle(color: Colors.grey),
          enabledBorder: OutlineInputBorder(
            borderSide: BorderSide(color: Colors.grey),
          ),
          focusedBorder: OutlineInputBorder(
            borderSide: BorderSide(color: Colors.blueAccent),
          ),
          errorText: errorText,
          errorStyle: TextStyle(color: Colors.yellowAccent),
          errorBorder: OutlineInputBorder(
            borderSide: BorderSide(color: Colors.yellowAccent),
          ),
          focusedErrorBorder: OutlineInputBorder(
            borderSide: BorderSide(color: Colors.yellowAccent),
          ),
          suffixIcon: suffixIcon,
        ),
      ),
    );
  }
}