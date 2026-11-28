import 'dart:io';

import 'package:dio/dio.dart';

import '../../core/constants/api_endpoints.dart';
import '../../core/network/dio_client.dart';
import '../../core/storage/token_storage.dart';
import '../models/auth_session.dart';

class AuthRepository {
  AuthRepository(this._client, this._tokens);
  final DioClient _client;
  final TokenStorage _tokens;

  Future<AuthSession> login(String identifier, String password) async {
    final response = await _client.dio.post<Map<String, dynamic>>(
      ApiEndpoints.authLogin,
      options: Options(extra: const {'skipAuth': true}),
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
    final session = AuthSession.fromJson(response.data ?? const {});
    if (session.accessToken.isEmpty)
      throw StateError('The server did not return an access token.');
    await _tokens.save(
      accessToken: session.accessToken,
      refreshToken: session.refreshToken,
    );
    return session;
  }

  Future<void> logout() async {
    final refreshToken = _tokens.refreshToken;
    if (refreshToken != null) {
      try {
        await _client.dio.post(
          ApiEndpoints.authLogout,
          data: {'refreshToken': refreshToken},
        );
      } on DioException {}
    }
    await _tokens.clear();
  }

  Future<void> register({
    required String username,
    required String email,
    required String password,
    required String displayName,
  }) => _client.dio.post(
    ApiEndpoints.authRegister,
    options: Options(extra: const {'skipAuth': true}),
    data: {
      'username': username,
      'email': email,
      'password': password,
      'displayName': displayName,
    },
  );

  Future<AuthSession> refresh() async {
    final refreshToken = _tokens.refreshToken;
    if (refreshToken == null || refreshToken.isEmpty) {
      throw StateError('No refresh token is available.');
    }
    final response = await _client.dio.post<Map<String, dynamic>>(
      ApiEndpoints.authRefresh,
      options: Options(extra: const {'skipAuth': true}),
      data: {'refreshToken': refreshToken},
    );
    final session = AuthSession.fromJson(response.data ?? const {});
    if (session.accessToken.isEmpty) {
      throw StateError('The server did not return an access token.');
    }
    await _tokens.save(
      accessToken: session.accessToken,
      refreshToken: session.refreshToken,
    );
    return session;
  }

  Future<void> verifyEmail(String token) => _client.dio.post(
    ApiEndpoints.authVerifyEmail,
    options: Options(extra: const {'skipAuth': true}),
    data: {'token': token},
  );

  Future<void> resendVerification(String email) => _client.dio.post(
    ApiEndpoints.authResendVerification,
    options: Options(extra: const {'skipAuth': true}),
    data: {'email': email},
  );

  Future<void> requestPasswordReset(String email) => _client.dio.post(
    ApiEndpoints.authForgotPassword,
    options: Options(extra: const {'skipAuth': true}),
    data: {'email': email},
  );

  Future<void> resetPassword({
    required String token,
    required String newPassword,
  }) => _client.dio.post(
    ApiEndpoints.authResetPassword,
    options: Options(extra: const {'skipAuth': true}),
    data: {'token': token, 'newPassword': newPassword},
  );
}
