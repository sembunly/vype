import 'dart:io';

import 'package:dio/dio.dart';
import 'package:get/get.dart';
import 'package:image_picker/image_picker.dart';

import '../../../data/repositories/post_repository.dart';

class CreatePostController extends GetxController {
  CreatePostController(this._repository);
  final PostRepository _repository;
  final selectedMedia = <XFile>[].obs;
  final loading = false.obs;
  final error = ''.obs;
  Future<void> choosePhotos() async => selectedMedia.assignAll(
    (await ImagePicker().pickMultiImage(imageQuality: 88)).take(20),
  );
  Future<bool> publish({
    required String caption,
    required String visibility,
    required bool allowComments,
  }) async {
    if (selectedMedia.isEmpty) {
      error.value = 'Select at least one photo to publish.';
      return false;
    }
    loading.value = true;
    error.value = '';
    try {
      await _repository.createPost(
        mediaFiles: selectedMedia.map((item) => File(item.path)).toList(),
        caption: caption,
        visibility: visibility,
        allowComments: allowComments,
      );
      selectedMedia.clear();
      return true;
    } on DioException catch (e) {
      error.value =
          e.response?.data?['message']?.toString() ??
          'Unable to publish this post.';
      return false;
    } finally {
      loading.value = false;
    }
  }
}
