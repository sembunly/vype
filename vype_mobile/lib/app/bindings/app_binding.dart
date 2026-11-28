import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../data/api_client.dart';

class AppBinding extends Bindings {
  @override
  void dependencies() {
    final api = Get.put(ApiClient(), permanent: true);
    api.initialize();
    Get.put(AppController(api), permanent: true);
  }
}
