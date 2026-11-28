import 'dart:io';

import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../controllers/app_controller.dart';
import '../theme/vype_theme.dart';
import '../widgets/vype_widgets.dart';

class CreatePostView extends StatefulWidget {
  const CreatePostView({super.key});
  @override
  State<CreatePostView> createState() => _CreatePostViewState();
}

class _CreatePostViewState extends State<CreatePostView> {
  final caption = TextEditingController();
  String visibility = 'PUBLIC';
  bool comments = true;
  @override
  void dispose() {
    caption.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = Get.find<AppController>();
    return VypePage(
      title: 'Create post',
      child: Obx(
        () => ListView(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          children: [
            GestureDetector(
              onTap: c.choosePhotos,
              child: Container(
                height: 220,
                decoration: BoxDecoration(
                  color: const Color(0xFFA6B7A0),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: c.selectedMedia.isEmpty
                    ? const Center(
                        child: Icon(
                          Icons.add_photo_alternate_outlined,
                          size: 48,
                          color: Colors.white,
                        ),
                      )
                    : ClipRRect(
                        borderRadius: BorderRadius.circular(12),
                        child: Image.file(
                          File(c.selectedMedia.first.path),
                          fit: BoxFit.cover,
                        ),
                      ),
              ),
            ),
            const SizedBox(height: 16),
            Text(
              '${c.selectedMedia.length} selected',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: 12),
            VypeField(
              controller: caption,
              hint: 'Write a caption…',
              maxLines: 4,
            ),
            const SizedBox(height: 14),
            DropdownButtonFormField(
              value: visibility,
              decoration: const InputDecoration(labelText: 'Visibility'),
              items: const [
                DropdownMenuItem(value: 'PUBLIC', child: Text('Public')),
                DropdownMenuItem(value: 'FOLLOWERS', child: Text('Followers')),
                DropdownMenuItem(value: 'ONLY_ME', child: Text('Only me')),
              ],
              onChanged: (v) => setState(() => visibility = v!),
            ),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('Allow comments'),
              value: comments,
              activeColor: VypeColors.purple,
              onChanged: (v) => setState(() => comments = v),
            ),
            if (c.error.isNotEmpty)
              Text(c.error.value, style: const TextStyle(color: Colors.red)),
            VypeButton(
              label: 'Share post',
              busy: c.loading.value,
              onPressed: () async {
                if (await c.createPost(
                  caption: caption.text,
                  visibility: visibility,
                  allowComments: comments,
                )) {
                  caption.clear();
                  Get.snackbar('Published', 'Your post is now live.');
                }
              },
            ),
          ],
        ),
      ),
    );
  }
}
