import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../theme/vype_theme.dart';
import '../widgets/vype_widgets.dart';

class SocialView extends StatefulWidget {
  const SocialView({super.key});
  @override
  State<SocialView> createState() => _SocialViewState();
}

class _SocialViewState extends State<SocialView> {
  final query = TextEditingController();
  @override
  void dispose() {
    query.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = Get.find<AppController>();
    return VypePage(
      title: 'Social',
      child: Obx(
        () => Column(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: TextField(
                controller: query,
                onSubmitted: (v) {
                  if (v.trim().isNotEmpty) c.searchPeople(v.trim());
                },
                decoration: InputDecoration(
                  hintText: 'Search people',
                  prefixIcon: const Icon(Icons.search),
                  filled: true,
                  fillColor: VypeColors.surface,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),
            ),
            const SizedBox(height: 12),
            if (c.error.isNotEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: Text(
                  c.error.value,
                  style: const TextStyle(color: Colors.red),
                ),
              ),
            Expanded(
              child: c.people.isEmpty
                  ? const PlaceholderPanel(
                      title: 'Find your people',
                      detail:
                          'Search by username or name to follow VYPE accounts.',
                    )
                  : ListView.builder(
                      itemCount: c.people.length,
                      itemBuilder: (_, i) {
                        final p = c.people[i];
                        final pending = p['followStatus'] == 'PENDING';
                        final followed = p['followStatus'] == 'ACCEPTED';
                        return ListTile(
                          leading: CircleAvatar(
                            backgroundColor: const Color(0xFFB8C8D0),
                            child: Text(
                              (p['displayName'] ?? p['username'])
                                  .toString()
                                  .substring(0, 1)
                                  .toUpperCase(),
                            ),
                          ),
                          title: Text(p['displayName'] ?? p['username']),
                          subtitle: Text('@${p['username']}'),
                          trailing: followed
                              ? const Text(
                                  'Following',
                                  style: TextStyle(color: VypeColors.muted),
                                )
                              : TextButton(
                                  onPressed: () => c.follow(p['id'].toString()),
                                  child: Text(pending ? 'Requested' : 'Follow'),
                                ),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
    );
  }
}
