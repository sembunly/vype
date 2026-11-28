import 'dart:io';

import 'package:dio/dio.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class ApiClient {
  ApiClient()
    : _dio = Dio(
        BaseOptions(
          baseUrl: const String.fromEnvironment(
            'VYPE_API_URL',
            defaultValue: 'http://10.0.2.2:8080/api/v1',
          ),
          headers: {'Accept': 'application/json'},
          connectTimeout: const Duration(seconds: 15),
          receiveTimeout: const Duration(seconds: 20),
        ),
      );
  final Dio _dio;
  final FlutterSecureStorage _storage = const FlutterSecureStorage();
  Future<void> initialize() async {
    _dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (o, h) async {
          final t = await _storage.read(key: 'access_token');
          if (t != null) o.headers['Authorization'] = 'Bearer $t';
          h.next(o);
        },
      ),
    );
  }

  Future<void> saveTokens(Map<String, dynamic> data) async {
    await _storage.write(
      key: 'access_token',
      value: data['accessToken'] as String?,
    );
    await _storage.write(
      key: 'refresh_token',
      value: data['refreshToken'] as String?,
    );
  }

  Future<String?> refreshToken() => _storage.read(key: 'refresh_token');
  Future<void> clearTokens() => _storage.deleteAll();
  Future<Response<T>> get<T>(String path, {Map<String, dynamic>? query}) =>
      _dio.get<T>(path, queryParameters: query);
  Future<Response<T>> post<T>(String path, {dynamic data}) =>
      _dio.post<T>(path, data: data);
  Future<Response<T>> patch<T>(String path, {dynamic data}) =>
      _dio.patch<T>(path, data: data);
  Future<Response<T>> delete<T>(String path) => _dio.delete<T>(path);
  Future<Response<dynamic>> upload(File file) => _dio.post(
    '/media',
    data: FormData.fromMap({'file': MultipartFile.fromFileSync(file.path)}),
  );
}
