import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:task/app/core/auth/controller/auth_controller.dart';
import 'package:task/app/presentation/auth/page/login_page.dart';
import 'package:task/app/presentation/home/page/home_page.dart';
import 'package:task/app/presentation/splash_screen.dart';
import 'package:task/main.dart';

class RootPage extends StatefulWidget {
  const RootPage({super.key});

  @override
  State<RootPage> createState() => _RootPageState();
}

class _RootPageState extends State<RootPage> {
  late AuthController controller;

  @override
  void initState() {
    super.initState();
    controller = Get.find<AuthController>();
    controller.checkAuthStatus();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Obx(() {
        if (controller.isLoading.value) {
          return SplashScreen();
        }
        return _buildBody();
      }),
    );
  }

  Widget _buildBody() {
    if (controller.isAuthenticated.value) {
      return const HomePage();
    } else {
      return const LoginPage();
    }
  }
}
