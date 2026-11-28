import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../../../widgets/vype_widgets.dart';
import '../controllers/explore_controller.dart';

class ExploreView extends GetView<ExploreController> {
  const ExploreView({super.key});

  @override
  Widget build(BuildContext context) {
    final query = TextEditingController();
    return VypePage(
      title: 'Explore',
      child: Obx(
        () => Column(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: SizedBox(
                height: 40,
                child: TextField(
                  controller: query,
                  onSubmitted: (value) => controller.search(value.trim()),
                  decoration: InputDecoration(
                    hintText: 'Search people and hashtags',
                    isDense: true,
                    filled: true,
                    fillColor: VypeColors.surface,
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(12),
                      borderSide: BorderSide.none,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 9),
            if (controller.error.isNotEmpty)
              Text(
                controller.error.value,
                style: const TextStyle(color: Colors.red),
              ),
            Expanded(
              child: controller.people.isEmpty
                  ? const _ExploreGrid()
                  : _PeopleResults(
                      people: controller.people,
                      onFollow: controller.follow,
                    ),
            ),
          ],
        ),
      ),
    );
  }
}

class _ExploreGrid extends StatelessWidget {
  const _ExploreGrid();
  @override
  Widget build(BuildContext context) => GridView.builder(
    padding: EdgeInsets.zero,
    itemCount: 12,
    gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
      crossAxisCount: 3,
      crossAxisSpacing: 3,
      mainAxisSpacing: 3,
      childAspectRatio: 128 / 129,
    ),
    itemBuilder: (_, index) =>
        Container(color: VypeColors.gallery[index % VypeColors.gallery.length]),
  );
}

class _PeopleResults extends StatelessWidget {
  const _PeopleResults({required this.people, required this.onFollow});
  final List<Map<String, dynamic>> people;
  final Future<void> Function(String) onFollow;
  @override
  Widget build(BuildContext context) => ListView.builder(
    itemCount: people.length,
    itemBuilder: (_, index) {
      final person = people[index];
      final name = (person['displayName'] ?? person['username'] ?? '')
          .toString();
      final pending = person['followStatus'] == 'PENDING';
      final followed = person['followStatus'] == 'ACCEPTED';
      return ListTile(
        leading: CircleAvatar(
          backgroundColor: const Color(0xFFB8C8D0),
          child: Text(name.isEmpty ? '?' : name[0].toUpperCase()),
        ),
        title: Text(name),
        subtitle: Text('@${person['username'] ?? ''}'),
        trailing: followed
            ? const Text('Following', style: TextStyle(color: VypeColors.muted))
            : TextButton(
                onPressed: () => onFollow(person['id'].toString()),
                child: Text(pending ? 'Requested' : 'Follow'),
              ),
      );
    },
  );
}
