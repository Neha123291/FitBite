import 'package:fitbite/Bloc/Utils/SessionManger.dart';
import 'package:flutter/material.dart';
import 'package:fitbite/Views/Auth/sign_in.dart';
import 'package:http/http.dart' as http;
import 'dart:convert';
import 'package:fitbite/Bloc/Environment/environment.dart';
import 'package:shared_preferences/shared_preferences.dart';


class SettingsView extends StatelessWidget {
  const SettingsView({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      appBar: AppBar(
        title: const Text("Settings"),
        backgroundColor: Colors.black,
      ),
      body: Padding(
        padding: const EdgeInsets.all(10),
        child: Column(
          children: [
            _buildSettingsOption(
              context,
              Icons.lock,
              "Change Password",
                  () {
                _showChangePasswordDialog(context); // Show dialog
              },
            ),
            _buildSettingsOption(
              context,
              Icons.logout,
              "Logout",
                  () {
                _showLogoutConfirmationDialog(context);
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSettingsOption(
      BuildContext context, IconData icon, String title, VoidCallback onTap) {
    return Card(
      color: Colors.grey[850],
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
      child: ListTile(
        leading: Icon(icon, color: Colors.white),
        title: Text(
          title,
          style: const TextStyle(fontSize: 16, color: Colors.white),
        ),
        onTap: onTap,
      ),
    );
  }

  void _showLogoutConfirmationDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          backgroundColor: Colors.grey[850],
          title: const Text("Confirm Logout", style: TextStyle(color: Colors.white)),
          content: const Text("Are you sure you want to log out?",
              style: TextStyle(color: Colors.white70)),
          actions: <Widget>[
            TextButton(
              child: const Text("Cancel", style: TextStyle(color: Colors.blueAccent)),
              onPressed: () {
                Navigator.of(context).pop();
              },
            ),
            TextButton(
              child: const Text("Logout", style: TextStyle(color: Colors.redAccent)),
              onPressed: () {
                SessionManager().signOut();
                Navigator.of(context).pop();
                Navigator.pushAndRemoveUntil(
                  context,
                  MaterialPageRoute(builder: (context) => SignInScreen()),
                      (Route<dynamic> route) => false,
                );
              },
            ),
          ],
        );
      },
    );
  }

  void _showChangePasswordDialog(BuildContext context) {
    final TextEditingController emailController = TextEditingController();
    String? emailErrorText;  // Use a local variable for error text
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return StatefulBuilder( // Use StatefulBuilder
          builder: (BuildContext context, StateSetter setState) {  // Use StateSetter
            return AlertDialog(
              backgroundColor: Colors.grey[850],
              title: const Text("Change Password",
                  style: TextStyle(color: Colors.white)),
              content: Column(
                mainAxisSize: MainAxisSize.min, // Important for Column in AlertDialog
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text(
                    "Enter your email address to receive a password reset link.",
                    style: TextStyle(color: Colors.white70),
                  ),
                  const SizedBox(height: 16),
                  TextField(
                    controller: emailController,
                    style: const TextStyle(color: Colors.white),
                    keyboardType: TextInputType.emailAddress,
                    decoration: InputDecoration(
                      hintText: "Email Address",
                      hintStyle: const TextStyle(color: Colors.grey),
                      filled: true,
                      fillColor: Colors.grey[800],
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(8),
                        borderSide: BorderSide.none,
                      ),
                      errorText: emailErrorText, // Display error text
                      errorStyle: const TextStyle(color: Colors.red), // Red error text
                    ),
                  ),
                ],
              ),
              actions: <Widget>[
                TextButton(
                  child: const Text("Cancel",
                      style: TextStyle(color: Colors.blueAccent)),
                  onPressed: () {
                    Navigator.of(context).pop();
                  },
                ),
                TextButton(
                  child: const Text("Send Link",
                      style: TextStyle(color: Colors.green)),
                  onPressed: () async {
                    String email = emailController.text.trim();

                    if (email.isEmpty) {
                      setState(() {
                        emailErrorText = "Email cannot be empty";
                      });
                      return;
                    } else if (!email.toLowerCase().endsWith("@dal.ca")) {
                      setState(() {
                        emailErrorText = "Only @dal.ca emails are allowed!";
                      });
                      return;
                    } else {
                      setState(() {
                        emailErrorText = null; // Clear any previous errors
                      });
                    }

                    try {
                      final String endpoint = Environment.envVar.endPoint;
                      final response = await http.post(
                        Uri.parse("${endpoint}forgot-password"),
                        headers: {'Content-Type': 'application/json'},
                        body: jsonEncode({"email": email}),
                      );

                      if (response.statusCode == 200) {
                        // Show success dialog
                        if (!context.mounted) return;
                        Navigator.of(context).pop();
                        _showSuccessDialog(context);
                      } else {
                        setState(() {
                          emailErrorText =
                          "Failed to send reset link. Try again.";
                        });
                      }
                    } catch (e) {
                      setState(() {
                        emailErrorText =
                        "Network error. Check your internet connection.";
                      });
                    }
                  },

                ),
              ],
            );
          },
        );
      },
    );
  }

  void _showSuccessDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          backgroundColor: Colors.grey[850],
          title: const Text("Reset Link Sent", style: TextStyle(color: Colors.white)),
          content: const Text(
              "A password reset link has been sent to your email. Please check your inbox.",
              style: TextStyle(color: Colors.white70)),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.pop(context); // Close the dialog
              },
              child:
              const Text("OK", style: TextStyle(color: Colors.blueAccent)),
            ),
          ],
        );
      },
    );
  }
}
