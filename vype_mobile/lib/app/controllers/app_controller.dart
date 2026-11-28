import 'dart:io';

import 'package:dio/dio.dart';
import 'package:get/get.dart';
import 'package:image_picker/image_picker.dart';

import '../data/api_client.dart';

class AppController extends GetxController {
  AppController(this._api);
  final ApiClient _api;
  final currentIndex = 0.obs, loading = false.obs, error = ''.obs;
  final profile = <String, dynamic>{}.obs, settings = <String, dynamic>{}.obs;
  final people = <Map<String, dynamic>>[].obs,
      blocked = <Map<String, dynamic>>[].obs;
  final selectedMedia = <XFile>[].obs;
  String get displayName =>
      profile['profile']?['displayName']?.toString() ??
      profile['username']?.toString() ??
      'Alex Morgan';
  String get username => profile['username']?.toString() ?? 'alex.morgan';
  Map<String, dynamic> get profileFields =>
      Map<String, dynamic>.from(profile['profile'] ?? const {});
  Future<bool> login(String identifier, String password) => _run(() async {
    final r = await _api.post<Map<String, dynamic>>(
      '/auth/login',
      data: {
        'identifier': identifier,
        'password': password,
        'device': {
          'installationId': 'vype-flutter-device',
          'deviceName': 'VYPE mobile',
          'platform': Platform.isIOS ? 'IOS' : 'ANDROID',
          'appVersion': '1.0.0',
        },
      },
    );
    final data = Map<String, dynamic>.from(r.data!);
    await _api.saveTokens(data);
    profile.assignAll(Map<String, dynamic>.from(data['user'] ?? const {}));
    await Future.wait([loadProfile(), loadSettings(), loadBlocked()]);
  });
  Future<void> loadProfile() async {
    final r = await _api.get<Map<String, dynamic>>('/users/me');
    profile.assignAll(Map<String, dynamic>.from(r.data ?? const {}));
  }

  Future<void> loadSettings() async {
    final r = await _api.get<Map<String, dynamic>>('/users/me/settings');
    settings.assignAll(Map<String, dynamic>.from(r.data ?? const {}));
  }

  Future<bool> saveProfile(Map<String, dynamic> data) => _run(() async {
    await _api.patch('/users/me/profile', data: data);
    await loadProfile();
  });
  Future<bool> saveSettings(Map<String, dynamic> data) => _run(() async {
    await _api.patch('/users/me/settings', data: data);
    await loadSettings();
  });
  Future<bool> searchPeople(String q) => _run(() async {
    final r = await _api.get<Map<String, dynamic>>(
      '/social/users/search',
      query: {'query': q, 'page': 0, 'size': 20},
    );
    people.assignAll(
      (r.data?['content'] as List? ?? []).map(
        (e) => Map<String, dynamic>.from(e as Map),
      ),
    );
  });
  Future<bool> follow(String id) => _run(() async {
    await _api.post('/social/users/$id/follow');
  });
  Future<bool> loadBlocked() => _run(() async {
    final r = await _api.get<Map<String, dynamic>>('/social/blocks');
    blocked.assignAll(
      (r.data?['content'] as List? ?? []).map(
        (e) => Map<String, dynamic>.from(e as Map),
      ),
    );
  });
  Future<bool> unblock(String id) => _run(() async {
    await _api.delete('/social/users/$id/block');
    await loadBlocked();
  });
  Future<void> choosePhotos() async {
    selectedMedia.assignAll(
      (await ImagePicker().pickMultiImage(imageQuality: 88)).take(20),
    );
  }

  Future<bool> createPost({
    required String caption,
    required String visibility,
    required bool allowComments,
  }) => _run(() async {
    if (selectedMedia.isEmpty)
      throw StateError('Select at least one photo to publish.');
    final media = <Map<String, dynamic>>[];
    for (final image in selectedMedia) {
      final r = await _api.upload(File(image.path));
      media.add({'mediaId': r.data['id']});
    }
    await _api.post(
      '/posts',
      data: {
        'caption': caption,
        'visibility': visibility,
        'allowComments': allowComments,
        'hideLikeCount': false,
        'media': media,
      },
    );
    selectedMedia.clear();
  });
  Future<void> logout() async {
    final t = await _api.refreshToken();
    if (t != null) {
      try {
        await _api.post('/auth/logout', data: {'refreshToken': t});
      } on DioException {}
    }
    await _api.clearTokens();
    profile.clear();
    settings.clear();
    currentIndex.value = 0;
  }

  Future<bool> _run(Future<void> Function() work) async {
    loading.value = true;
    error.value = '';
    try {
      await work();
      return true;
    } on DioException catch (e) {
      error.value =
          e.response?.data?['message']?.toString() ??
          'Unable to reach VYPE. Please try again.';
      return false;
    } catch (e) {
      error.value = e.toString().replaceFirst('Bad state: ', '');
      return false;
    } finally {
      loading.value = false;
    }
  }
}
