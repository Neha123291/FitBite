import 'package:shared_preferences/shared_preferences.dart';
import 'package:jwt_decoder/jwt_decoder.dart';
import 'package:flutter/material.dart';
import 'package:fitbite/views/auth/sign_in.dart'; //  SignInScreen path

class SessionManager {
  static final SessionManager _instance = SessionManager._internal();
  factory SessionManager() => _instance;
  SessionManager._internal();

  static const String _prefTokenKey = 'auth_token';
  static const String _prefUserIdKey = 'userId';
  static const String _prefExpirationKey = 'expiration_time';

  Future<void> saveToken(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_prefTokenKey, token);

    try {
      Map<String, dynamic> decodedToken = JwtDecoder.decode(token);
      if (decodedToken.containsKey('exp')) {
        int expirationTimestamp = decodedToken['exp'];
        await prefs.setInt(_prefExpirationKey, expirationTimestamp);
      }
    } catch (e) {
      print("Error decoding token: $e");
    }
  }

  Future<void> saveUserId(int userId) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt(_prefUserIdKey, userId);
  }

  Future<String?> getToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_prefTokenKey);
  }

  Future<int?> getUserId() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(_prefUserIdKey);
  }

  Future<bool> signOut() async {
    final prefs = await SharedPreferences.getInstance();
    return await prefs.remove(_prefUserIdKey);
  }



  Future<bool> isLoggedIn() async {
    final token = await getToken();
    return token != null;
  }

  // Helper function for redirection (keeps code DRY).
  void redirectToLogin(BuildContext context) {
    if (context.mounted) {
      Navigator.pushReplacement(
        // Use pushReplacement
        context,
        MaterialPageRoute(
            builder: (context) =>
                SignInScreen()),
      );
    }
  }

  Future<void> clear() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_prefTokenKey);
    await prefs.remove(_prefUserIdKey);
    await prefs.remove(_prefExpirationKey);
  }

  Future<bool> validateTokenAndRedirect(BuildContext context) async {
    final prefs = await SharedPreferences.getInstance();
    final expirationTime = prefs.getInt(_prefExpirationKey);

    if (expirationTime == null) {
      await clear();
      redirectToLogin(context);
      return false; // Indicate invalid (no expiration time)
    }

    final now = DateTime.now().millisecondsSinceEpoch ~/ 1000;
    if (now > expirationTime) {
      await clear();
      redirectToLogin(context);
      return false; // Indicate expired
    }

    return true; // Token is valid
  }
}
