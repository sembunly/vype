import '../../core/constants/api_endpoints.dart';
import '../../core/network/dio_client.dart';

class SocialRepository {
  SocialRepository(this._client);
  final DioClient _client;
  Future<List<Map<String, dynamic>>> searchPeople(String query) async {
    final data = (await _client.dio.get<Map<String, dynamic>>(
      ApiEndpoints.socialUserSearch,
      queryParameters: {'query': query, 'page': 0, 'size': 20},
    )).data;
    return (data?['content'] as List? ?? [])
        .map((value) => Map<String, dynamic>.from(value as Map))
        .toList();
  }

  Future<void> follow(String userId) =>
      _client.dio.post(ApiEndpoints.socialFollow(userId));
  Future<void> unfollow(String userId) =>
      _client.dio.delete(ApiEndpoints.socialFollow(userId));

  Future<Map<String, dynamic>> followers(
    String userId, {
    int page = 0,
    int size = 20,
  }) => _page(ApiEndpoints.socialFollowers(userId), page: page, size: size);
  Future<Map<String, dynamic>> following(
    String userId, {
    int page = 0,
    int size = 20,
  }) => _page(ApiEndpoints.socialFollowing(userId), page: page, size: size);
  Future<Map<String, dynamic>> followRequests({int page = 0, int size = 20}) =>
      _page(ApiEndpoints.socialFollowRequests, page: page, size: size);
  Future<Map<String, dynamic>> acceptFollowRequest(String requestId) async =>
      Map<String, dynamic>.from(
        (await _client.dio.post<Map<String, dynamic>>(
              ApiEndpoints.socialAcceptFollowRequest(requestId),
            )).data ??
            const {},
      );
  Future<void> rejectFollowRequest(String requestId) =>
      _client.dio.delete(ApiEndpoints.socialFollowRequest(requestId));
  Future<Map<String, dynamic>> block(String userId) async =>
      Map<String, dynamic>.from(
        (await _client.dio.post<Map<String, dynamic>>(
              ApiEndpoints.socialBlock(userId),
            )).data ??
            const {},
      );
  Future<List<Map<String, dynamic>>> blocked() async {
    final data = (await _client.dio.get<Map<String, dynamic>>(
      ApiEndpoints.socialBlocks,
    )).data;
    return (data?['content'] as List? ?? [])
        .map((value) => Map<String, dynamic>.from(value as Map))
        .toList();
  }

  Future<void> unblock(String userId) =>
      _client.dio.delete(ApiEndpoints.socialBlock(userId));

  Future<Map<String, dynamic>> _page(
    String path, {
    required int page,
    required int size,
  }) async => Map<String, dynamic>.from(
    (await _client.dio.get<Map<String, dynamic>>(
          path,
          queryParameters: {'page': page, 'size': size},
        )).data ??
        const {},
  );
}
