import 'package:dio/dio.dart';
import 'package:get/get.dart';

import '../../../data/repositories/social_repository.dart';

class ExploreController extends GetxController {
  ExploreController(this._repository);
  final SocialRepository _repository;
  final people = <Map<String, dynamic>>[].obs;
  final loading = false.obs;
  final error = ''.obs;
  Future<void> search(String query) async {
    if (query.isEmpty) return;
    loading.value = true;
    error.value = '';
    try {
      people.assignAll(await _repository.searchPeople(query));
    } on DioException catch (e) {
      error.value =
          e.response?.data?['message']?.toString() ??
          'Unable to search right now.';
    } finally {
      loading.value = false;
    }
  }

  Future<void> follow(String userId) async {
    await _repository.follow(userId);
    await search('');
  }
}
