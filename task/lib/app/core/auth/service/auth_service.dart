import 'dart:convert';
import 'dart:developer';
import 'package:http/http.dart' as http;
import '../model/register_response.dart';

class AuthService {
  final String baseUrl =
      'http://10.0.2.2:3001'; // Use 10.0.2.2 for Android emulator to access localhost

  Future<RegisterResponse> login(String username, String password) async {
    final response = await http.post(
      Uri.parse('$baseUrl/api/auth/login'),
      headers: {
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'username': username,
        'password': password,
      }),
    );

    if (response.statusCode == 200) {
      final json = jsonDecode(response.body);
      return RegisterResponse.fromJson(json);
    } else {
      throw Exception('Failed to login');
    }
  }

  Future<RegisterResponse> register(
    String username,
    String password,
    String email,
  ) async {
    final response = await http.post(
      Uri.parse('$baseUrl/api/auth/register'),
      headers: {
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'username': username,
        'password': password,
        'email': email,
      }),
    );
    log(response.body);
    try {
      if (response.statusCode == 200) {
        final json = jsonDecode(response.body);
        return RegisterResponse.fromJson(json);
      } else {
        throw Exception('Failed to register');
      }
    } catch (e) {
      log(e.toString());
      rethrow;
    }
  }
}
