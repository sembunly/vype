import 'dart:io';

import '../../core/constants/api_endpoints.dart';
import '../../core/network/dio_client.dart';

class PostRepository {
  PostRepository(this._client);
  final DioClient _client;
  Future<void> createPost({
    required List<File> mediaFiles,
    required String caption,
    required String visibility,
    required bool allowComments,
  }) async {
    final media = <Map<String, dynamic>>[];
    for (final file in mediaFiles) {
      final response = await _client.upload(file);
      media.add({'mediaId': response.data['id']});
    }
    await _client.dio.post(
      ApiEndpoints.posts,
      data: {
        'caption': caption,
        'visibility': visibility,
        'allowComments': allowComments,
        'hideLikeCount': false,
        'media': media,
      },
    );
  }

  Future<Map<String, dynamic>> post(String postId) async =>
      Map<String, dynamic>.from(
        (await _client.dio.get<Map<String, dynamic>>(
              ApiEndpoints.postById(postId),
            )).data ??
            const {},
      );

  Future<Map<String, dynamic>> updatePost(
    String postId,
    Map<String, dynamic> data,
  ) async => Map<String, dynamic>.from(
    (await _client.dio.patch<Map<String, dynamic>>(
          ApiEndpoints.postById(postId),
          data: data,
        )).data ??
        const {},
  );

  Future<void> deletePost(String postId) =>
      _client.dio.delete(ApiEndpoints.postById(postId));

  Future<Map<String, dynamic>> userPosts(
    String userId, {
    int page = 0,
    int size = 20,
  }) async => Map<String, dynamic>.from(
    (await _client.dio.get<Map<String, dynamic>>(
          ApiEndpoints.userPosts(userId),
          queryParameters: {'page': page, 'size': size},
        )).data ??
        const {},
  );
}
