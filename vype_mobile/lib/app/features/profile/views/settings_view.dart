import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../../../routes/app_routes.dart';
import '../../../widgets/vype_widgets.dart';
import '../controllers/profile_controller.dart';

class SettingsView extends GetView<ProfileController> {
  const SettingsView({super.key});
  @override
  Widget build(BuildContext context) => VypePage(
    title: 'Settings',
    child: Obx(() {
      final privateAccount =
          (controller.settings['privateAccount'] ?? false).obs;
      return ListView(
        padding: const EdgeInsets.symmetric(horizontal: 18),
        children: [
          ListTile(
            leading: const CircleAvatar(child: Icon(Icons.person_outline)),
            title: const Text('Edit profile'),
            subtitle: const Text('Manage preferences'),
            onTap: () => Get.toNamed(AppRoutes.editProfile),
          ),
          SwitchListTile(
            secondary: const CircleAvatar(child: Icon(Icons.lock_outline)),
            title: const Text('Account privacy'),
            subtitle: const Text('Private account'),
            activeColor: VypeColors.purple,
            value: privateAccount.value,
            onChanged: (value) => privateAccount.value = value,
          ),
          ListTile(
            leading: const CircleAvatar(child: Icon(Icons.block)),
            title: const Text('Blocked accounts'),
            onTap: () => Get.toNamed(AppRoutes.blockedAccounts),
          ),
          VypeButton(
            label: 'Save settings',
            busy: controller.loading.value,
            onPressed: () => controller.saveSettings({
              'privateAccount': privateAccount.value,
            }),
          ),
          TextButton(
            onPressed: controller.logout,
            child: const Text('Log out', style: TextStyle(color: Colors.red)),
          ),
        ],
      );
    }),
  );
}

class EditProfileView extends GetView<ProfileController> {
  const EditProfileView({super.key});
  @override
  Widget build(BuildContext context) {
    final name = TextEditingController(text: controller.displayName);
    final bio = TextEditingController(
      text: controller.fields['bio']?.toString() ?? '',
    );
    return VypePage(
      title: 'Edit profile',
      child: Obx(
        () => ListView(
          padding: const EdgeInsets.symmetric(horizontal: 18),
          children: [
            VypeField(controller: name, hint: 'Display name'),
            const SizedBox(height: 12),
            VypeField(controller: bio, hint: 'Bio', maxLines: 4),
            const SizedBox(height: 16),
            VypeButton(
              label: 'Save profile',
              busy: controller.loading.value,
              onPressed: () => controller.saveProfile({
                'displayName': name.text,
                'bio': bio.text,
                'clearBio': bio.text.isEmpty,
              }),
            ),
          ],
        ),
      ),
    );
  }
}

class BlockedAccountsView extends GetView<ProfileController> {
  const BlockedAccountsView({super.key});
  @override
  Widget build(BuildContext context) {
    controller.loadBlocked();
    return VypePage(
      title: 'Blocked accounts',
      child: Obx(
        () => ListView(
          children: controller.blocked.map((item) {
            final user = Map<String, dynamic>.from(item['user'] ?? {});
            return ListTile(
              title: Text(user['displayName'] ?? user['username'] ?? ''),
              subtitle: Text('@${user['username'] ?? ''}'),
              trailing: TextButton(
                onPressed: () => controller.unblock(user['id'].toString()),
                child: const Text('Unblock'),
              ),
            );
          }).toList(),
        ),
      ),
    );
  }
}
