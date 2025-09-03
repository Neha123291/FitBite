import 'package:flutter/material.dart';
import 'package:fitbite/Services/SignUpService/SignUpService.dart';
import 'package:fitbite/Views/Auth/sign_in.dart';
import '../Utils/custom_button.dart';
import 'package:fitbite/Bloc/Models/SignUpRequest.dart';
import '../Utils/custom_text_field.dart';


class SignUpScreen extends StatefulWidget {
  @override
  _SignUpScreenState createState() => _SignUpScreenState();
}

class _SignUpScreenState extends State<SignUpScreen> {
  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _emailController = TextEditingController();
  final TextEditingController _passwordController = TextEditingController();

  String? _nameErrorText;
  String? _emailErrorText;
  String? _passwordErrorText;
  bool _obscurePassword = true;

  final RegExp passwordRegex = RegExp(
      r'^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&#])[A-Za-z\d@$!%*?&#]{8,}$');

  void _validateSignUp() {
    String name = _nameController.text.trim();
    String email = _emailController.text.trim();
    String password = _passwordController.text.trim();

    setState(() {
      // Name validation:
      _nameErrorText = name.isEmpty ? "Name cannot be empty" : null;

      // Email validation:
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

    // Check all error texts:
    if (_nameErrorText == null &&
        _emailErrorText == null &&
        _passwordErrorText == null) {
      _registerUser(name, email, password);
    }
  }

  void _registerUser(String name, String email, String password) async {
    SignUpRequest request = SignUpRequest(
      username: name,
      email: email,
      password: password,
    );

    try {
      final result = await SignUpService().create(request);
      _showSuccessDialog();
    } catch (e) {
      _showErrorDialog(e.toString());
    }
  }

  void _showSuccessDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        backgroundColor: Colors.black,
        title: Text("Account Created", style: TextStyle(color: Colors.white)),
        content: Text("Your account has been created. Please sign in.",
            style: TextStyle(color: Colors.white70)),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              Navigator.pushReplacement(
                  context, MaterialPageRoute(builder: (context) => SignInScreen()));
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
        title: Text("Sign Up Failed", style: TextStyle(color: Colors.white)),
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
      backgroundColor: Colors.black,
      body: Padding(
        padding: EdgeInsets.all(20.0),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text("Sign Up",
                style: TextStyle(
                    color: Colors.white,
                    fontSize: 28,
                    fontWeight: FontWeight.bold)),
            SizedBox(height: 20),
            CustomTextField(
                controller: _nameController,
                labelText: "Full Name",
                errorText: _nameErrorText), // Display name error
            SizedBox(height: 10),
            CustomTextField(
                controller: _emailController,
                labelText: "Dalhousie NetID",
                errorText: _emailErrorText),
            SizedBox(height: 10),
            CustomTextField( // Updated CustomTextField for password
              controller: _passwordController,
              labelText: "Password",
              isPassword: true,
              errorText: _passwordErrorText,
              obscureText: _obscurePassword, // Use the toggle variable
              suffixIcon: IconButton(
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
            CustomButton(text: "Sign Up", onPressed: _validateSignUp),
            SizedBox(height: 20), // Add spacing
            TextButton(
              onPressed: () => Navigator.pop(context), // Go back to login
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
