
import 'package:flutter/material.dart';
import 'screens/login_screen.dart';

void main() {
  runApp(const WaitLessApp());
}

class WaitLessApp extends StatelessWidget {
  const WaitLessApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'WaitLess AI',
      theme: ThemeData(
        useMaterial3: true,
        scaffoldBackgroundColor: const Color(0xFFF5F8FF),
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF2563EB),
        ),
      ),
      home: const LoginScreen(),
    );
  }
}
