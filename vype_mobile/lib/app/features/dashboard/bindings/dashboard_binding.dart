import 'package:get/get.dart';

import '../../create_post/bindings/create_post_binding.dart';
import '../../explore/bindings/explore_binding.dart';
import '../../home/bindings/home_binding.dart';
import '../../profile/bindings/profile_binding.dart';
import '../../reels/bindings/reels_binding.dart';
import '../controllers/dashboard_controller.dart';

class DashboardBinding extends Bindings {
  @override
  void dependencies() {
    Get.put(DashboardController());
    HomeBinding().dependencies();
    ExploreBinding().dependencies();
    CreatePostBinding().dependencies();
    ReelsBinding().dependencies();
    ProfileBinding().dependencies();
  }
}
