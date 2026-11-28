import 'package:dio/dio.dart';
import 'package:get/get.dart';

import '../../../data/repositories/auth_repository.dart';
import '../../../routes/app_routes.dart';

class AuthController extends GetxController {
  AuthController(this._repository);
  final AuthRepository _repository;
  final loading = false.obs;
  final error = ''.obs;
  Future<void> login(String identifier, String password) async {
    loading.value = true;
    error.value = '';
    try {
      await _repository.login(identifier, password);
      Get.offAllNamed(AppRoutes.dashboard);
    } on DioException catch (e) {
      error.value =
          e.response?.data?['message']?.toString() ??
          'Unable to reach VYPE. Please try again.';
    } catch (e) {
      error.value = e.toString().replaceFirst('Bad state: ', '');
    } finally {
      loading.value = false;
    }
  }
}
