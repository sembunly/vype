import 'dart:io';

import 'package:dio/dio.dart';

import '../constants/api_endpoints.dart';
import '../storage/token_storage.dart';
import 'jwt_interceptor.dart';

class DioClient {
  DioClient(TokenStorage tokens)
    : dio = Dio(
        BaseOptions(
          baseUrl: ApiEndpoints.baseUrl,
          headers: const {'Accept': 'application/json'},
          connectTimeout: const Duration(seconds: 15),
          receiveTimeout: const Duration(seconds: 20),
        ),
      ) {
    dio.interceptors.add(JwtInterceptor(tokens));
  }

  final Dio dio;

  Future<Response<dynamic>> upload(File file) => dio.post(
    ApiEndpoints.media,
    data: FormData.fromMap({'file': MultipartFile.fromFileSync(file.path)}),
  );
}
