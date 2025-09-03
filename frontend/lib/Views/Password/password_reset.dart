import 'package:flutter/material.dart';
import '../Utils/custom_text_field.dart';
import '../Utils/custom_button.dart';
import '../Auth/sign_in.dart';

class PasswordResetScreen extends StatefulWidget {
  @override
  _PasswordResetScreenState createState() => _PasswordResetScreenState();
}

class _PasswordResetScreenState extends State<PasswordResetScreen> {
  final TextEditingController _newPasswordController = TextEditingController();
  final TextEditingController _confirmPasswordController =
  TextEditingController();

  String? _newPasswordErrorText;
  String? _confirmPasswordErrorText;
  bool _obscureNewPassword = true;
  bool _obscureConfirmPassword = true;


  final RegExp passwordRegex = RegExp(
      r'^(?=.[A-Z])(?=.[a-z])(?=.\d)(?=.[@$!%?&#])[A-Za-z\d@$!%?&#]{8,}$');

  void _validatePasswords() {
    String newPassword = _newPasswordController.text.trim();
    String confirmPassword = _confirmPasswordController.text.trim();

    setState(() {
      _newPasswordErrorText = !passwordRegex.hasMatch(newPassword)
          ? "Password must contain at least 8 characters, \nincluding uppercase, lowercase, digit & special char."
          : null;
      _confirmPasswordErrorText =
      newPassword != confirmPassword ? "Passwords do not match." : null;
    });

    if (_newPasswordErrorText == null && _confirmPasswordErrorText == null) {
      _showResetSuccessDialog();
    }
  }

  void _showResetSuccessDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        backgroundColor: Colors.black,
        title: Text("Password Reset Successful",
            style: TextStyle(color: Colors.white)),
        content: Text("Your password has been successfully reset.",
            style: TextStyle(color: Colors.white70)),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              // Go to SignInScreen and remove all previous routes
              Navigator.pushAndRemoveUntil(
                context,
                MaterialPageRoute(builder: (context) => SignInScreen()),
                    (Route<dynamic> route) => false,
              );
            },
            child: Text("OK", style: TextStyle(color: Colors.blueAccent)),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Padding(
        padding: EdgeInsets.all(20.0),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text(
              "Reset Password",
              style: TextStyle(
                  color: Colors.white, fontSize: 28, fontWeight: FontWeight.bold),
            ),
            SizedBox(height: 20),
            CustomTextField(
              controller: _newPasswordController,
              labelText: "Enter New Password",
              isPassword: true,
              errorText: _newPasswordErrorText,
              obscureText: _obscureNewPassword,
              suffixIcon: IconButton(
                icon: Icon(
                  _obscureNewPassword ? Icons.visibility : Icons.visibility_off,
                  color: Colors.grey,
                ),
                onPressed: () {
                  setState(() {
                    _obscureNewPassword = !_obscureNewPassword;
                  });
                },
              ),
            ),
            SizedBox(height: 10),
            CustomTextField(
              controller: _confirmPasswordController,
              labelText: "Confirm New Password",
              isPassword: true,
              errorText: _confirmPasswordErrorText,
              obscureText: _obscureConfirmPassword,
              suffixIcon: IconButton(
                icon: Icon(
                  _obscureConfirmPassword ? Icons.visibility : Icons.visibility_off,
                  color: Colors.grey,
                ),
                onPressed: () {
                  setState(() {
                    _obscureConfirmPassword = !_obscureConfirmPassword;
                  });
                },
              ),
            ),
            SizedBox(height: 20),
            CustomButton(
              text: "Reset Password",
              onPressed: _validatePasswords,
            ),
            SizedBox(height: 20),
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: Text("Back to Login",
                  style: TextStyle(color: Colors.blueAccent)),
            ),
          ],
        ),
      ),
    );
  }
}