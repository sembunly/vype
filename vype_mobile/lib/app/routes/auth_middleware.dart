import 'package:get/get.dart';
import 'package:flutter/widgets.dart';

import '../core/storage/token_storage.dart';
import 'app_routes.dart';

// class AuthMiddleware extends GetMiddleware {
//   @override
//   RouteSettings? redirect(String? route) {
//     final tokens = Get.find<TokenStorage>();
//     return tokens.hasSession
//         ? null
//         : const RouteSettings(name: AppRoutes.signIn);
//   }
// }

const _bypassAuth = bool.fromEnvironment(
  'VYPE_BYPASS_AUTH',
  defaultValue: true,
);

class AuthMiddleware extends GetMiddleware {
  @override
  RouteSettings? redirect(String? route) {
    if (_bypassAuth) return null;

    final tokens = Get.find<TokenStorage>();
    return tokens.hasSession
        ? null
        : const RouteSettings(name: AppRoutes.signIn);
  }
}
