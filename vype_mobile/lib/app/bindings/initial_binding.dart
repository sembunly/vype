import 'package:get/get.dart';

import '../core/network/dio_client.dart';
import '../core/storage/token_storage.dart';
import '../data/repositories/auth_repository.dart';
import '../data/repositories/media_repository.dart';
import '../data/repositories/post_repository.dart';
import '../data/repositories/profile_repository.dart';
import '../data/repositories/social_repository.dart';

class InitialBinding extends Bindings {
  @override
  void dependencies() {
    if (!Get.isRegistered<TokenStorage>()) {
      Get.put(TokenStorage(), permanent: true);
    }
    Get.put(DioClient(Get.find<TokenStorage>()), permanent: true);
    Get.put(AuthRepository(Get.find(), Get.find()), permanent: true);
    Get.put(MediaRepository(Get.find()), permanent: true);
    Get.put(ProfileRepository(Get.find()), permanent: true);
    Get.put(SocialRepository(Get.find()), permanent: true);
    Get.put(PostRepository(Get.find()), permanent: true);
  }
}
