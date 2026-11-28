import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../create_post/views/create_post_view.dart';
import '../../explore/views/explore_view.dart';
import '../../home/views/home_view.dart';
import '../../profile/views/profile_view.dart';
import '../../reels/views/reels_view.dart';
import '../../../widgets/vype_bottom_navigation.dart';
import '../controllers/dashboard_controller.dart';

class DashboardView extends GetView<DashboardController> {
  const DashboardView({super.key});
  @override
  Widget build(BuildContext context) {
    const pages = [
      HomeView(),
      ExploreView(),
      CreatePostView(),
      ReelsView(),
      ProfileView(),
    ];
    return Obx(
      () => Scaffold(
        body: IndexedStack(
          index: controller.currentIndex.value,
          children: pages,
        ),
        bottomNavigationBar: VypeBottomNavigation(
          selectedIndex: controller.currentIndex.value,
          onSelected: controller.select,
        ),
      ),
    );
  }
}
