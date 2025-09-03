import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'dart:convert';
import '../../Views/Utils/custom_text_field.dart';
import '../../Views/Utils/custom_button.dart';
import 'package:fitbite/Bloc/Environment/environment.dart';

class PasswordForgetScreen extends StatefulWidget {

  @override
  _PasswordForgetScreenState createState() => _PasswordForgetScreenState();
}

class _PasswordForgetScreenState extends State<PasswordForgetScreen> {
  final String endpoint = Environment.envVar.endPoint;
  String path = "forgot-password";
  final TextEditingController _emailController = TextEditingController();
  String? _emailErrorText;

  Future<void> _sendResetLink() async {
    String email = _emailController.text.trim();

    setState(() {
      if (email.isEmpty) {
        _emailErrorText = "Email cannot be empty";
      } else if (!email.toLowerCase().endsWith("@dal.ca")) {
        _emailErrorText = "Only @dal.ca emails are allowed!";
      } else {
        _emailErrorText = null;
      }
    });

    if (_emailErrorText == null) {
      // final String url = "http://134.190.233.30:8073/forgot-password";

      try {
        final response = await http.post(
          // Uri.parse(url),
          Uri.parse("${endpoint}$path"),
          headers: {'Content-Type': 'application/json'},
          body: json.encode({"email": email}),
        );

        if (response.statusCode == 200) {
          setState(() {
            _emailErrorText = null;
          });

          _showSuccessDialog();
        } else {
          setState(() {
            _emailErrorText = json.decode(response.body)["message"] ??
                "Failed to send reset link. Try again.";
          });
        }
      } catch (e) {
        setState(() {
          _emailErrorText = "Network error. Check your internet connection.";
        });
      }
    }
  }

  void _showSuccessDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text("Reset Link Sent"),
        content: Text(
            "A password reset link has been sent to your email. Please check your inbox."),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context); // Close the dialog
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
            Text("Forget Password",
                style: TextStyle(
                    color: Colors.white,
                    fontSize: 28,
                    fontWeight: FontWeight.bold)),
            SizedBox(height: 20),
            Text(
              "Enter your email address to reset your password.",
              style: TextStyle(color: Colors.white70),
              textAlign: TextAlign.center,
            ),
            SizedBox(height: 20),
            CustomTextField(
              controller: _emailController,
              labelText: "Email Address",
              errorText: _emailErrorText,
            ),
            SizedBox(height: 20),
            CustomButton(
              text: "Send Reset Link",
              onPressed: _sendResetLink,
            ),
            SizedBox(height: 20),
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: Text(
                "Back to Login",
                style: TextStyle(color: Colors.blueAccent),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
