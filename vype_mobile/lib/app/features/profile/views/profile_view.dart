import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../../../routes/app_routes.dart';
import '../../../widgets/vype_widgets.dart';
import '../controllers/profile_controller.dart';

class ProfileView extends GetView<ProfileController> {
  const ProfileView({super.key});
  @override
  Widget build(BuildContext context) => VypePage(
    title: 'Profile',
    child: Obx(() {
      final fields = controller.fields;
      final name = controller.displayName;
      return ListView(
        children: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 18),
            child: Row(
              children: [
                CircleAvatar(
                  radius: 43,
                  backgroundColor: const Color(0xFFA6B7A0),
                  child: Text(
                    name.isEmpty ? '?' : name[0].toUpperCase(),
                    style: const TextStyle(fontSize: 30, color: Colors.white),
                  ),
                ),
                const SizedBox(width: 26),
                Expanded(
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      _Stat('${fields['postsCount'] ?? 0}', 'Posts'),
                      _Stat('${fields['followersCount'] ?? 0}', 'Followers'),
                      _Stat('${fields['followingCount'] ?? 0}', 'Following'),
                    ],
                  ),
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(18, 12, 18, 0),
            child: Text(name, style: Theme.of(context).textTheme.titleMedium),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(18, 6, 18, 14),
            child: Text(
              fields['bio']?.toString() ?? 'Photography • everyday moments',
            ),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: OutlinedButton(
              onPressed: () => Get.toNamed(AppRoutes.editProfile),
              style: OutlinedButton.styleFrom(
                backgroundColor: VypeColors.surface,
                foregroundColor: VypeColors.ink,
                side: BorderSide.none,
              ),
              child: const Text('Edit profile'),
            ),
          ),
          const SizedBox(height: 12),
          GridView.builder(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            itemCount: 12,
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 3,
              crossAxisSpacing: 3,
              mainAxisSpacing: 3,
            ),
            itemBuilder: (_, index) => Container(
              color: [
                const Color(0xFFB8C8D0),
                const Color(0xFFD8B5A3),
                const Color(0xFFA6B7A0),
                const Color(0xFFC4B9DC),
                const Color(0xFFD6C8A6),
                const Color(0xFF829DAB),
              ][index % 6],
            ),
          ),
        ],
      );
    }),
  );
}

class _Stat extends StatelessWidget {
  const _Stat(this.value, this.label);
  final String value;
  final String label;
  @override
  Widget build(BuildContext context) => Column(
    children: [
      Text(
        value,
        style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 18),
      ),
      Text(
        label,
        style: const TextStyle(fontSize: 11, color: VypeColors.muted),
      ),
    ],
  );
}
