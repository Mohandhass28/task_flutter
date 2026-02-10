import "dart:math";
import "package:dio/dio.dart";
import "package:flutter/foundation.dart";
import "package:flutter_dotenv/flutter_dotenv.dart";

class DioClient {
  late final Dio _dio;
  static const int maxRetries = 3;

  DioClient({
    Dio? dio,
  }) : _dio = dio ?? Dio() {
    _dio.options = BaseOptions(
      connectTimeout: const Duration(seconds: 30),
      receiveTimeout: const Duration(seconds: 30),
      sendTimeout: const Duration(seconds: 30),
    );

    String? baseUrl;
    try {
      baseUrl = dotenv.env['BASE_URL'];
      debugPrint('Loaded BASE_URL from .env: $baseUrl');
    } catch (e) {
      debugPrint('Error loading .env file: $e');
    }
    if (baseUrl == null || baseUrl.isEmpty) {
      debugPrint('Using fallback BASE_URL: $baseUrl');
    }

    if (baseUrl != null) {
      _dio.options = BaseOptions(
        baseUrl: baseUrl, // baseUrl is guaranteed to be non-null at this point
        connectTimeout: const Duration(seconds: 30),
        receiveTimeout: const Duration(seconds: 30),
        sendTimeout: const Duration(seconds: 30),
      );
    }
    _dio.interceptors.addAll([
      if (kDebugMode) LogInterceptor(requestBody: true, responseBody: true),
    ]);
  }

  Future<Response> _executeRequest(Future<Response> Function() request) async {
    int retryCount = 0;
    while (true) {
      try {
        return await request();
      } on DioException catch (e) {
        if (e.response?.statusCode == 401) {
          // Let the RefreshTokenInterceptor handle it
          rethrow;
        }

        if (retryCount >= maxRetries) {
          rethrow;
        }

        // Retry on network errors with exponential backoff
        if (e.type == DioExceptionType.connectionTimeout ||
            e.type == DioExceptionType.receiveTimeout ||
            e.type == DioExceptionType.sendTimeout) {
          retryCount++;
          final waitTime = Duration(
            milliseconds: pow(2, retryCount).toInt() * 1000,
          );
          await Future.delayed(waitTime);
          continue;
        }
        rethrow;
      }
    }
  }

  Future<Response> get({
    required String url,
    Map<String, dynamic>? params,
    FormData? data,
    Options? options,
  }) async {
    return _executeRequest(
      () => _dio.get(
        url,
        queryParameters: params,
        data: data,
        options: options,
      ),
    );
  }

  Future<Response> post<p>({
    required String url,
    p? params,
    FormData? data,
    Options? options,
  }) async {
    return _executeRequest(
      () => _dio.post(
        url,
        data: params ?? data,
        options: options,
      ),
    );
  }
}
