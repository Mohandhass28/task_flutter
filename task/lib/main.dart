import 'dart:developer';

import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:task/app/core/auth/controller/auth_controller.dart';
import 'package:task/app/core/auth/service/auth_service.dart';
import 'package:task/app/core/router/app_routes_config.dart';
import 'package:task/app/presentation/auth/page/register_page.dart';

late SharedPreferences sharedPreferences;

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  sharedPreferences = await SharedPreferences.getInstance();
  debugPrint = (String? message, {int? wrapWidth}) {};

  Get.lazyPut<AuthController>(() => AuthController());

  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return GetMaterialApp(
      title: 'Auth Demo',
      theme: ThemeData(
        primarySwatch: Colors.blue,
      ),
      getPages: RouteManager.pages,
      initialRoute: RouterName.ROOT,
      initialBinding: BindingsBuilder(() {
        Get.put(AuthController());
      }),
    );
  }
}
