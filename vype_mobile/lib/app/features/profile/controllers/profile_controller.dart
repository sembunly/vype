import 'package:dio/dio.dart';
import 'package:get/get.dart';

import '../../../data/repositories/auth_repository.dart';
import '../../../data/repositories/profile_repository.dart';
import '../../../data/repositories/social_repository.dart';
import '../../../routes/app_routes.dart';

class ProfileController extends GetxController {
  ProfileController(this._profiles, this._social, this._auth);
  final ProfileRepository _profiles;
  final SocialRepository _social;
  final AuthRepository _auth;
  final profile = <String, dynamic>{}.obs;
  final settings = <String, dynamic>{}.obs;
  final blocked = <Map<String, dynamic>>[].obs;
  final loading = false.obs;
  final error = ''.obs;
  String get displayName =>
      profile['profile']?['displayName']?.toString() ??
      profile['username']?.toString() ??
      'Alex Morgan';
  Map<String, dynamic> get fields =>
      Map<String, dynamic>.from(profile['profile'] ?? const {});
  @override
  void onReady() {
    super.onReady();
    load();
  }

  Future<void> load() async {
    try {
      profile.assignAll(await _profiles.profile());
      settings.assignAll(await _profiles.settings());
    } on DioException catch (e) {
      error.value =
          e.response?.data?['message']?.toString() ?? 'Unable to load profile.';
    }
  }

  Future<void> saveProfile(Map<String, dynamic> data) async {
    loading.value = true;
    try {
      await _profiles.updateProfile(data);
      await load();
      Get.back();
    } finally {
      loading.value = false;
    }
  }

  Future<void> saveSettings(Map<String, dynamic> data) =>
      _profiles.updateSettings(data);
  Future<void> loadBlocked() async =>
      blocked.assignAll(await _social.blocked());
  Future<void> unblock(String id) async {
    await _social.unblock(id);
    await loadBlocked();
  }

  Future<void> logout() async {
    await _auth.logout();
    profile.clear();
    settings.clear();
    Get.offAllNamed(AppRoutes.signIn);
  }
}
