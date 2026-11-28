import 'package:dio/dio.dart';

import '../storage/token_storage.dart';

class JwtInterceptor extends Interceptor {
  JwtInterceptor(this._tokens);
  final TokenStorage _tokens;

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    final token = _tokens.accessToken;
    if (token?.isNotEmpty == true && options.extra['skipAuth'] != true) {
      options.headers['Authorization'] = 'Bearer $token';
    }
    handler.next(options);
  }
}
