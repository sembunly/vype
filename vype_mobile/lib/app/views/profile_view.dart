import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../theme/vype_theme.dart';
import '../widgets/vype_widgets.dart';
import 'settings_view.dart';

class ProfileView extends StatelessWidget {
  const ProfileView({super.key});
  @override
  Widget build(BuildContext context) {
    final c = Get.find<AppController>();
    return VypePage(
      title: 'Profile',
      child: Obx(() {
        final p = c.profileFields;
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
                      c.displayName.substring(0, 1).toUpperCase(),
                      style: const TextStyle(fontSize: 30, color: Colors.white),
                    ),
                  ),
                  const SizedBox(width: 26),
                  Expanded(
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        _Stat('${p['postsCount'] ?? 0}', 'Posts'),
                        _Stat('${p['followersCount'] ?? 0}', 'Followers'),
                        _Stat('${p['followingCount'] ?? 0}', 'Following'),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 12, 18, 0),
              child: Text(
                c.displayName,
                style: Theme.of(context).textTheme.titleMedium,
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(18, 6, 18, 14),
              child: Text(
                p['bio']?.toString() ?? 'Photography • everyday moments',
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: OutlinedButton(
                onPressed: () =>
                    Get.to(() => const SettingsView(editProfile: true)),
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
              itemBuilder: (_, i) => Container(
                color: [
                  const Color(0xFFB8C8D0),
                  const Color(0xFFD8B5A3),
                  const Color(0xFFA6B7A0),
                  const Color(0xFFC4B9DC),
                  const Color(0xFFD6C8A6),
                  const Color(0xFF829DAB),
                ][i % 6],
              ),
            ),
          ],
        );
      }),
    );
  }
}

class _Stat extends StatelessWidget {
  const _Stat(this.value, this.label);
  final String value, label;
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
