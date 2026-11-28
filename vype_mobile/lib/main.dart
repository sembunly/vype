import 'package:flutter/material.dart';
import 'package:get/get.dart';

import 'app/bindings/initial_binding.dart';
import 'app/core/theme/vype_theme.dart';
import 'app/core/storage/token_storage.dart';
import 'app/routes/app_pages.dart';
import 'app/routes/app_routes.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final tokens = TokenStorage();
  await tokens.restore();
  Get.put(tokens, permanent: true);
  runApp(const VypeApp());
}

class VypeApp extends StatelessWidget {
  const VypeApp({super.key});
  @override
  Widget build(BuildContext context) => GetMaterialApp(
    title: 'VYPE',
    debugShowCheckedModeBanner: false,
    initialBinding: InitialBinding(),
    theme: VypeTheme.dark,
    themeMode: ThemeMode.dark,
    initialRoute: AppRoutes.dashboard,
    getPages: AppPages.pages,
  );
}
