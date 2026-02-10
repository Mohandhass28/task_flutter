import 'dart:async';
import 'dart:developer';

import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:task/app/core/auth/model/register_response.dart';
import 'package:task/app/core/auth/service/auth_service.dart';
import 'package:task/app/core/router/app_routes_config.dart';
import 'package:task/app/presentation/home/page/home_page.dart';

class AuthController extends GetxService {
  final AuthService _authService = AuthService();
  final RxString token = "".obs;
  final RxBool isAuthenticated = false.obs;
  final RxBool isLoading = false.obs;

  Future<void> login(String username, String password) async {
    try {
      final result = await _authService.login(username, password);

      await _storeToken(result.token);
      token.value = result.token;
      isAuthenticated.value = true;

      // Navigate to home page
      Get.offAll(() => const HomePage());
    } catch (e) {
      rethrow;
    }
  }

  Future<void> register(String username, String password, String email) async {
    try {
      final RegisterResponse result = await _authService.register(
        username,
        password,
        email,
      );

      // Store token after successful registration
      await _storeToken(result.token);
      token.value = result.token;
      isAuthenticated.value = true;

      // Navigate to home page
      Get.offAll(() => const HomePage());
    } catch (e) {
      rethrow;
    }
  }

  Future<void> logout() async {
    isLoading(true);
    await _clearToken();
    token.value = "";
    isAuthenticated.value = false;
    Get.offAllNamed('/login');
    isLoading(false);
  }

  Future<void> _storeToken(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('auth_token', token);
  }

  Future<void> _clearToken() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('auth_token');
  }

  Future<void> checkAuthStatus() async {
    isLoading(true);

    final prefs = await SharedPreferences.getInstance();
    final tokenValue = prefs.getString('auth_token');

    if (tokenValue != null && tokenValue.isNotEmpty) {
      token.value = tokenValue;
      isAuthenticated.value = true;
    } else {
      isAuthenticated.value = false;
    }
    // isLoading(false);
    Timer(const Duration(seconds: 4), () {
      isLoading(false);
    });
  }

  @override
  void onInit() {
    super.onInit();
    checkAuthStatus();
  }
}
