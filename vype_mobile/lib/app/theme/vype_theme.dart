import 'package:flutter/material.dart';

abstract final class VypeColors {
  static const ink = Color(0xFF15171B);
  static const muted = Color(0xFF8A8D96);
  static const surface = Color(0xFFF1F2F5);
  static const purple = Color(0xFF7357F5);
  static const white = Colors.white;
}

abstract final class VypeTheme {
  static final light = ThemeData(
    useMaterial3: true,
    scaffoldBackgroundColor: VypeColors.white,
    colorScheme: ColorScheme.fromSeed(seedColor: VypeColors.purple),
    fontFamily: 'Inter',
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
