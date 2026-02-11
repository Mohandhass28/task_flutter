import 'package:flutter/material.dart';
import 'package:flutter_embed_unity/flutter_embed_unity.dart';
import 'package:permission_handler/permission_handler.dart';

class Home extends StatefulWidget {
  const Home({super.key});

  @override
  State<Home> createState() => _HomeState();
}

class _HomeState extends State<Home> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: FutureBuilder(
        future: Permission.camera.request(),
        builder: (context, asyncSnapshot) {
          if (asyncSnapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (asyncSnapshot.hasError) {
            return Center(child: Text(asyncSnapshot.error.toString()));
          }
          if (asyncSnapshot.data!.isGranted) {
            return Column(
              children: [
                Expanded(
                  child: EmbedUnity(onMessageFromUnity: (String message) {}),
                ),
              ],
            );
          }
          if (asyncSnapshot.data!.isDenied) {
            return ElevatedButton(
              onPressed: () {
                Permission.camera.request();
              },
              child: Text("Need Camera Permission"),
            );
          }
          return Container();
        },
      ),
    );
  }
}
