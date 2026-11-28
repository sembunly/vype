import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../controllers/home_controller.dart';

class HomeView extends GetView<HomeController> {
  const HomeView({super.key});
  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: ListView(
        padding: EdgeInsets.zero,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(10, 8, 10, 10),
            child: Row(
              children: [
                IconButton(
                  tooltip: 'Open camera',
                  onPressed: controller.openCamera,
                  icon: const Icon(Icons.add, size: 30),
                ),
                const Expanded(
                  child: Text(
                    'vype.',
                    textAlign: TextAlign.center,
                    style: TextStyle(fontSize: 30, fontWeight: FontWeight.w700),
                  ),
                ),
                IconButton(
                  tooltip: 'Notifications',
                  onPressed: () => Get.snackbar(
                    'Notifications',
                    'You are all caught up.',
                    snackPosition: SnackPosition.BOTTOM,
                  ),
                  icon: const Icon(Icons.favorite_border_rounded, size: 29),
                ),
              ],
            ),
          ),
          _Stories(controller: controller),
          const _PostHeader(),
          Container(
            height: 365,
            color: VypeColors.gallery.first,
            alignment: Alignment.topRight,
            padding: const EdgeInsets.all(14),
            child: const Text(
              '01 / 03',
              style: TextStyle(
                fontWeight: FontWeight.w700,
                color: Colors.white,
              ),
            ),
          ),
          const Padding(
            padding: EdgeInsets.fromLTRB(16, 12, 16, 0),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Row(
                  children: [
                    Icon(Icons.favorite_border, size: 28),
                    SizedBox(width: 22),
                    Icon(Icons.mode_comment_outlined, size: 27),
                    SizedBox(width: 22),
                    Icon(Icons.north_east, size: 27),
                  ],
                ),
                Icon(Icons.bookmark_border, size: 28),
              ],
            ),
          ),
          const Padding(
            padding: EdgeInsets.fromLTRB(16, 12, 16, 0),
            child: Text(
              '1,248 likes',
              style: TextStyle(fontWeight: FontWeight.w700),
            ),
          ),
          const Padding(
            padding: EdgeInsets.fromLTRB(16, 7, 16, 0),
            child: Text('sophia.lee  Slow mornings in the city.'),
          ),
          const Padding(
            padding: EdgeInsets.fromLTRB(16, 8, 16, 14),
            child: Text(
              'View all 24 comments',
              style: TextStyle(color: VypeColors.muted),
            ),
          ),
        ],
      ),
    ),
  );
}

class _Stories extends StatelessWidget {
  const _Stories({required this.controller});
  final HomeController controller;

  @override
  Widget build(BuildContext context) {
    const labels = ['Your story', 'dara', 'sophia', 'alex', 'lina'];
    return SizedBox(
      height: 116,
      child: Obx(() {
        final viewedStoryIndexes = controller.viewedStories.toSet();
        return ListView.separated(
          scrollDirection: Axis.horizontal,
          padding: const EdgeInsets.symmetric(horizontal: 14),
          itemCount: labels.length,
          separatorBuilder: (_, _) => const SizedBox(width: 12),
          itemBuilder: (_, index) => _StoryAvatar(
            label: labels[index],
            color: VypeColors.gallery[index % VypeColors.gallery.length],
            viewed: viewedStoryIndexes.contains(index),
            isCurrentUser: index == 0,
            onTap: () {
              if (index == 0) {
                controller.openCamera();
                return;
              }
              controller.markStoryViewed(index);
            },
          ),
        );
      }),
    );
  }
}

class _StoryAvatar extends StatelessWidget {
  const _StoryAvatar({
    required this.label,
    required this.color,
    required this.viewed,
    required this.isCurrentUser,
    required this.onTap,
  });

  final String label;
  final Color color;
  final bool viewed;
  final bool isCurrentUser;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => SizedBox(
    width: 76,
    child: Column(
      children: [
        InkWell(
          onTap: onTap,
          borderRadius: BorderRadius.circular(40),
          child: Stack(
            clipBehavior: Clip.none,
            children: [
              Container(
                width: 72,
                height: 72,
                padding: const EdgeInsets.all(3),
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: isCurrentUser
                      ? null
                      : viewed
                      ? const LinearGradient(
                          colors: [Color(0xFF5B5B64), Color(0xFF5B5B64)],
                        )
                      : const LinearGradient(
                          begin: Alignment.bottomLeft,
                          end: Alignment.topRight,
                          colors: [
                            Color(0xFFFFC329),
                            Color(0xFFFF2559),
                            Color(0xFFD629E8),
                          ],
                        ),
                  color: isCurrentUser ? VypeColors.surface : null,
                ),
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: VypeColors.background,
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(2),
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: color,
                      ),
                    ),
                  ),
                ),
              ),
              if (isCurrentUser)
                const Positioned(
                  right: -2,
                  bottom: -2,
                  child: CircleAvatar(
                    radius: 13,
                    backgroundColor: VypeColors.ink,
                    child: Icon(
                      Icons.add,
                      size: 19,
                      color: VypeColors.background,
                    ),
                  ),
                ),
            ],
          ),
        ),
        const SizedBox(height: 7),
        Text(
          label,
          maxLines: 1,
          overflow: TextOverflow.ellipsis,
          style: const TextStyle(fontSize: 11),
        ),
      ],
    ),
  );
}

class _PostHeader extends StatelessWidget {
  const _PostHeader();
  @override
  Widget build(BuildContext context) => const Padding(
    padding: EdgeInsets.fromLTRB(16, 2, 16, 14),
    child: Row(
      children: [
        CircleAvatar(radius: 17, backgroundColor: Color(0xFFD8B5A3)),
        SizedBox(width: 11),
        Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('sophia.lee', style: TextStyle(fontWeight: FontWeight.w700)),
            Text(
              'Phnom Penh',
              style: TextStyle(fontSize: 11, color: VypeColors.muted),
            ),
          ],
        ),
        Spacer(),
        Icon(Icons.more_horiz_rounded, size: 25),
      ],
    ),
  );
}
