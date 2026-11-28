import '../../core/constants/api_endpoints.dart';
import '../../core/network/dio_client.dart';

class ProfileRepository {
  ProfileRepository(this._client);
  final DioClient _client;
  Future<Map<String, dynamic>> profile() async => Map<String, dynamic>.from(
    (await _client.dio.get<Map<String, dynamic>>(ApiEndpoints.currentUser))
            .data ??
        const {},
  );
  Future<Map<String, dynamic>> settings() async => Map<String, dynamic>.from(
    (await _client.dio.get<Map<String, dynamic>>(
          ApiEndpoints.currentUserSettings,
        )).data ??
        const {},
  );
  Future<void> updateProfile(Map<String, dynamic> data) =>
      _client.dio.patch(ApiEndpoints.currentUserProfile, data: data);
  Future<void> updateSettings(Map<String, dynamic> data) =>
      _client.dio.patch(ApiEndpoints.currentUserSettings, data: data);
  Future<Map<String, dynamic>> publicProfile(String username) async =>
      Map<String, dynamic>.from(
        (await _client.dio.get<Map<String, dynamic>>(
              ApiEndpoints.userByUsername(username),
            )).data ??
            const {},
      );
  Future<void> updateAccount({
    required String currentPassword,
    String? username,
    String? email,
  }) => _client.dio.patch(
    ApiEndpoints.currentUserAccount,
    data: {
      'currentPassword': currentPassword,
      if (username != null) 'username': username,
      if (email != null) 'email': email,
    },
  );
  Future<void> changePassword({
    required String currentPassword,
    required String newPassword,
  }) => _client.dio.post(
    ApiEndpoints.currentUserChangePassword,
    data: {'currentPassword': currentPassword, 'newPassword': newPassword},
  );
  Future<void> deleteAccount() => _client.dio.delete(ApiEndpoints.currentUser);
}
