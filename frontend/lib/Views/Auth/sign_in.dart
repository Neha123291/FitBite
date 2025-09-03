import 'package:fitbite/Bloc/Models/SignInRequest.dart';
import 'package:fitbite/Services/SignInService/SignInService.dart';
import 'package:fitbite/Views/Auth/sign_up.dart';
import 'package:fitbite/Views/Password/password_forget.dart';
import 'package:fitbite/Views/RootPage/root_page.dart';
import 'package:flutter/material.dart';

import '../Utils/custom_button.dart';
import '../Utils/custom_text_field.dart';

class SignInScreen extends StatefulWidget {
  @override
  _SignInScreenState createState() => _SignInScreenState();
}

class _SignInScreenState extends State<SignInScreen> {
  final TextEditingController _emailController = TextEditingController();
  final TextEditingController _passwordController = TextEditingController();

  String? _emailErrorText;
  String? _passwordErrorText;
  bool _obscurePassword = true; // Add this for password visibility

  final RegExp passwordRegex = RegExp(
      r'^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&#])[A-Za-z\d@$!%*?&#]{8,}$');

  /*
  Validates the user's email and password.
  Sets error text if validation fails, otherwise attempts login.
  @param  None
  @return None
  */
  void _validateCredentials() {
    String email = _emailController.text.trim();
    String password = _passwordController.text.trim();

    setState(() {
      if (email.isEmpty) {
        _emailErrorText = "NetID cannot be empty";
      } else if (!email.toLowerCase().endsWith("@dal.ca")) {
        _emailErrorText = "Only @dal.ca emails are allowed!";
      } else {
        _emailErrorText = null;
      }
      _passwordErrorText = !passwordRegex.hasMatch(password)
          ? "Password must contain at least 8 characters, \nincluding uppercase, lowercase, digit & special char."
          : null;
    });

    if (_emailErrorText == null && _passwordErrorText == null) {
      _attemptLogin(email, password);
    }
  }

  void _attemptLogin(String email, String password) async {
    SignInRequest request = SignInRequest(email: email, password: password);

    try {
      final result = await SignInService().authenticate(request);

      if (result['success']) {
        _showSuccessDialog(email);
      } else {
        _showErrorDialog(result['message']);
      }
    } catch (e) {
      _showErrorDialog(e.toString());
    }
  }

  void _showSuccessDialog(String email) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        backgroundColor: Colors.black,
        title: Text("Login Successful", style: TextStyle(color: Colors.white)),
        content: Text("You have successfully logged in with $email.",
            style: TextStyle(color: Colors.white70)),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pushAndRemoveUntil(
                  context,
                  MaterialPageRoute(builder: (context) => RootPage()),
                  (_) => false);
            },
            child: Text("OK", style: TextStyle(color: Colors.blueAccent)),
          ),
        ],
      ),
    );
  }

  void _showErrorDialog(String message) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        backgroundColor: Colors.black,
        title: Text("Login Failed", style: TextStyle(color: Colors.white)),
        content: Text(message, style: TextStyle(color: Colors.white70)),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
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
            Text("Sign In",
                style: TextStyle(
                    color: Colors.white,
                    fontSize: 28,
                    fontWeight: FontWeight.bold)),
            SizedBox(height: 20),
            CustomTextField(
              controller: _emailController,
              labelText: "Dalhousie NetID",
              errorText: _emailErrorText,
              obscureText: false,
              // Add this
              suffixIcon: null,
            ),
            SizedBox(height: 10),
            CustomTextField(
              controller: _passwordController,
              labelText: "Password",
              isPassword: true,
              errorText: _passwordErrorText,
              obscureText: _obscurePassword,
              // Use the toggle variable
              suffixIcon: IconButton(
                // Add the IconButton
                icon: Icon(
                  _obscurePassword ? Icons.visibility : Icons.visibility_off,
                  color: Colors.grey,
                ),
                onPressed: () {
                  setState(() {
                    _obscurePassword = !_obscurePassword; // Toggle visibility
                  });
                },
              ),
            ),
            SizedBox(height: 20),
            CustomButton(text: "  Login", onPressed: _validateCredentials),
            SizedBox(height: 20),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                TextButton(
                  onPressed: () => Navigator.push(context,
                      MaterialPageRoute(builder: (context) => SignUpScreen())),
                  // No change
                  child: Text("Create an Account",
                      style: TextStyle(color: Colors.blueAccent)),
                ),
                TextButton(
                  onPressed: () {
                    Navigator.push(
                      context,
                      MaterialPageRoute(
                          builder: (context) =>
                              PasswordForgetScreen()), // Navigate to new screen
                    );
                  },
                  child: Text(
                    "Forget Password?",
                    style: TextStyle(color: Colors.orangeAccent),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
