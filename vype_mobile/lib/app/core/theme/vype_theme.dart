import 'package:flutter/material.dart';

abstract final class VypeColors {
  static const background = Color(0xFF101014);
  static const navigation = Color(0xFF16161D);
  static const ink = Color(0xFFF7F5FC);
  static const muted = Color(0xFFA7A5B2);
  static const surface = Color(0xFF25252E);
  static const purple = Color(0xFF7357F5);
  static const gallery = <Color>[
    Color(0xFFB8C8D0),
    Color(0xFFD8B5A3),
    Color(0xFFA6B7A0),
    Color(0xFFC4B9DC),
    Color(0xFFD6C8A6),
    Color(0xFF829DAB),
  ];
}

abstract final class VypeTheme {
  static final dark = ThemeData(
    useMaterial3: true,
    brightness: Brightness.dark,
    scaffoldBackgroundColor: VypeColors.background,
    colorScheme: ColorScheme.fromSeed(
      seedColor: VypeColors.purple,
      brightness: Brightness.dark,
    ),
    fontFamily: 'Inter',
    navigationBarTheme: const NavigationBarThemeData(
      backgroundColor: VypeColors.navigation,
      indicatorColor: Colors.transparent,
      height: 72,
    ),
    inputDecorationTheme: InputDecorationTheme(
      hintStyle: const TextStyle(color: VypeColors.muted),
      filled: true,
      fillColor: VypeColors.surface,
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: BorderSide.none,
      ),
    ),
    textTheme: const TextTheme(
      headlineMedium: TextStyle(
        fontSize: 24,
        fontWeight: FontWeight.w700,
        color: VypeColors.ink,
      ),
      titleMedium: TextStyle(
        fontSize: 16,
        fontWeight: FontWeight.w700,
        color: VypeColors.ink,
      ),
      bodyMedium: TextStyle(fontSize: 14, color: VypeColors.ink),
      bodySmall: TextStyle(fontSize: 12, color: VypeColors.muted),
    ),
  );
}
