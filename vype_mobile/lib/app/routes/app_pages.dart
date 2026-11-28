import 'package:get/get.dart';

import '../features/auth/bindings/auth_binding.dart';
import '../features/auth/views/sign_in_view.dart';
import '../features/dashboard/bindings/dashboard_binding.dart';
import '../features/dashboard/views/dashboard_view.dart';
import '../features/profile/bindings/profile_binding.dart';
import '../features/profile/views/settings_view.dart';
import 'app_routes.dart';
import 'auth_middleware.dart';

abstract final class AppPages {
  static final pages = <GetPage<dynamic>>[
    GetPage(
      name: AppRoutes.signIn,
      page: SignInView.new,
      binding: AuthBinding(),
    ),
    GetPage(
      name: AppRoutes.dashboard,
      page: DashboardView.new,
      binding: DashboardBinding(),
      middlewares: [AuthMiddleware()],
    ),
    GetPage(
      name: AppRoutes.settings,
      page: SettingsView.new,
      binding: ProfileBinding(),
      middlewares: [AuthMiddleware()],
    ),
    GetPage(
      name: AppRoutes.editProfile,
      page: EditProfileView.new,
      binding: ProfileBinding(),
      middlewares: [AuthMiddleware()],
    ),
    GetPage(
      name: AppRoutes.blockedAccounts,
      page: BlockedAccountsView.new,
      binding: ProfileBinding(),
      middlewares: [AuthMiddleware()],
    ),
  ];
}
