import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../views/create_post_view.dart';
import '../views/explore_view.dart';
import '../views/home_view.dart';
import '../views/profile_view.dart';
import '../views/social_view.dart';

class VypeShell extends StatelessWidget {
  const VypeShell({super.key});
  @override
  Widget build(BuildContext context) {
    final c = Get.find<AppController>();
    const pages = [
      HomeView(),
      ExploreView(),
      CreatePostView(),
      SocialView(),
      ProfileView(),
    ];
    return Obx(
      () => Scaffold(
        body: IndexedStack(index: c.currentIndex.value, children: pages),
        bottomNavigationBar: NavigationBar(
          height: 76,
          selectedIndex: c.currentIndex.value,
          indicatorColor: Colors.transparent,
          onDestinationSelected: (i) => c.currentIndex.value = i,
          destinations: const [
            NavigationDestination(
              icon: Icon(Icons.home_outlined),
              selectedIcon: Icon(Icons.home),
              label: '',
            ),
            NavigationDestination(icon: Icon(Icons.search), label: ''),
            NavigationDestination(
              icon: Icon(Icons.add_box_outlined),
              selectedIcon: Icon(Icons.add_box),
              label: '',
            ),
            NavigationDestination(
              icon: Icon(Icons.people_outline),
              selectedIcon: Icon(Icons.people),
              label: '',
            ),
            NavigationDestination(
              icon: Icon(Icons.person_outline),
              selectedIcon: Icon(Icons.person),
              label: '',
            ),
          ],
        ),
      ),
    );
  }
}
