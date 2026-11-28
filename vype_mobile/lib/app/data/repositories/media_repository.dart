import 'dart:io';

import '../../core/constants/api_endpoints.dart';
import '../../core/network/dio_client.dart';

class MediaRepository {
  MediaRepository(this._client);
  final DioClient _client;

  Future<Map<String, dynamic>> upload(File file) async =>
      Map<String, dynamic>.from((await _client.upload(file)).data ?? const {});
  Future<Map<String, dynamic>> list({int page = 0, int size = 20}) async =>
      Map<String, dynamic>.from(
        (await _client.dio.get<Map<String, dynamic>>(
              ApiEndpoints.media,
              queryParameters: {'page': page, 'size': size},
            )).data ??
            const {},
      );
  Future<Map<String, dynamic>> metadata(String mediaId) async =>
      Map<String, dynamic>.from(
        (await _client.dio.get<Map<String, dynamic>>(
              ApiEndpoints.mediaById(mediaId),
            )).data ??
            const {},
      );
  Future<Map<String, dynamic>> signedUrl(String mediaId) async =>
      Map<String, dynamic>.from(
        (await _client.dio.get<Map<String, dynamic>>(
              ApiEndpoints.mediaUrl(mediaId),
            )).data ??
            const {},
      );
  Future<void> delete(String mediaId) =>
      _client.dio.delete(ApiEndpoints.mediaById(mediaId));
}
