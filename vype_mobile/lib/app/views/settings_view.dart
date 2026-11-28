import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../theme/vype_theme.dart';
import '../widgets/vype_widgets.dart';
import 'sign_in_view.dart';

class SettingsView extends StatefulWidget {
  const SettingsView({super.key, this.editProfile = false});
  final bool editProfile;
  @override
  State<SettingsView> createState() => _SettingsViewState();
}

class _SettingsViewState extends State<SettingsView> {
  final c = Get.find<AppController>();
  late final name = TextEditingController(text: c.displayName),
      bio = TextEditingController(
        text: c.profileFields['bio']?.toString() ?? '',
      );
  bool privateAccount = false;
  @override
  void initState() {
    super.initState();
    privateAccount = c.settings['privateAccount'] ?? false;
  }

  @override
  void dispose() {
    name.dispose();
    bio.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => VypePage(
    title: widget.editProfile ? 'Edit profile' : 'Settings',
    child: Obx(
      () => ListView(
        padding: const EdgeInsets.symmetric(horizontal: 18),
        children: widget.editProfile
            ? [
                VypeField(controller: name, hint: 'Display name'),
                const SizedBox(height: 12),
                VypeField(controller: bio, hint: 'Bio', maxLines: 4),
                const SizedBox(height: 16),
                VypeButton(
                  label: 'Save profile',
                  busy: c.loading.value,
                  onPressed: () async {
                    if (await c.saveProfile({
                      'displayName': name.text,
                      'bio': bio.text,
                      'clearBio': bio.text.isEmpty,
                    }))
                      Get.back();
                  },
                ),
              ]
            : [
                ListTile(
                  leading: const CircleAvatar(
                    child: Icon(Icons.person_outline),
                  ),
                  title: const Text('Edit profile'),
                  subtitle: const Text('Manage preferences'),
                  onTap: () =>
                      Get.to(() => const SettingsView(editProfile: true)),
                ),
                SwitchListTile(
                  secondary: const CircleAvatar(
                    child: Icon(Icons.lock_outline),
                  ),
                  title: const Text('Account privacy'),
                  subtitle: const Text('Private account'),
                  activeColor: VypeColors.purple,
                  value: privateAccount,
                  onChanged: (v) => setState(() => privateAccount = v),
                ),
                ListTile(
                  leading: const CircleAvatar(
                    child: Icon(Icons.notifications_none),
                  ),
                  title: const Text('Notifications'),
                  subtitle: const Text('Coming soon'),
                ),
                _SettingsTile(
                  icon: Icons.bookmark_border,
                  title: 'Saved posts',
                  placeholder: true,
                ),
                _SettingsTile(
                  icon: Icons.block,
                  title: 'Blocked accounts',
                  onTap: () => Get.to(() => const BlockedAccountsView()),
                ),
                ListTile(
                  leading: const CircleAvatar(
                    child: Icon(Icons.palette_outlined),
                  ),
                  title: const Text('Appearance'),
                  subtitle: Text((c.settings['theme'] ?? 'SYSTEM').toString()),
                ),
                if (c.error.isNotEmpty)
                  Text(
                    c.error.value,
                    style: const TextStyle(color: Colors.red),
                  ),
                VypeButton(
                  label: 'Save settings',
                  busy: c.loading.value,
                  onPressed: () =>
                      c.saveSettings({'privateAccount': privateAccount}),
                ),
                TextButton(
                  onPressed: () async {
                    await c.logout();
                    Get.offAll(() => const SignInView());
                  },
                  child: const Text(
                    'Log out',
                    style: TextStyle(color: Colors.red),
                  ),
                ),
              ],
      ),
    ),
  );
}

class _SettingsTile extends StatelessWidget {
  const _SettingsTile({
    required this.icon,
    required this.title,
    this.placeholder = false,
    this.onTap,
  });
  final IconData icon;
  final String title;
  final bool placeholder;
  final VoidCallback? onTap;
  @override
  Widget build(BuildContext context) => ListTile(
    leading: CircleAvatar(child: Icon(icon)),
    title: Text(title),
    subtitle: Text(placeholder ? 'Coming soon' : 'Manage preferences'),
    onTap: onTap,
  );
}

class BlockedAccountsView extends StatelessWidget {
  const BlockedAccountsView({super.key});
  @override
  Widget build(BuildContext context) {
    final c = Get.find<AppController>();
    c.loadBlocked();
    return VypePage(
      title: 'Blocked accounts',
      child: Obx(
        () => ListView(
          children: c.blocked.map((b) {
            final u = Map<String, dynamic>.from(b['user'] ?? {});
            return ListTile(
              title: Text(u['displayName'] ?? u['username'] ?? ''),
              subtitle: Text('@${u['username'] ?? ''}'),
              trailing: TextButton(
                onPressed: () => c.unblock(u['id'].toString()),
                child: const Text('Unblock'),
              ),
            );
          }).toList(),
        ),
      ),
    );
  }
}
