import 'package:flutter/material.dart';
import 'package:get/get.dart';

import 'app/bindings/app_binding.dart';
import 'app/theme/vype_theme.dart';
import 'app/views/sign_in_view.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const VypeApp());
}

class VypeApp extends StatelessWidget {
  const VypeApp({super.key});
  @override
  Widget build(BuildContext context) => GetMaterialApp(
    title: 'VYPE',
    debugShowCheckedModeBanner: false,
    initialBinding: AppBinding(),
    theme: VypeTheme.light,
    home: const SignInView(),
  );
}
