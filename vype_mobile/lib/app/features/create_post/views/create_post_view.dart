import 'dart:io';

import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../../../widgets/vype_widgets.dart';
import '../controllers/create_post_controller.dart';

class CreatePostView extends GetView<CreatePostController> {
  const CreatePostView({super.key});
  @override
  Widget build(BuildContext context) {
    final caption = TextEditingController();
    final visibility = 'PUBLIC'.obs;
    final comments = true.obs;
    return VypePage(
      title: 'Create post',
      child: Obx(
        () => ListView(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          children: [
            GestureDetector(
              onTap: controller.choosePhotos,
              child: Container(
                height: 220,
                decoration: BoxDecoration(
                  color: const Color(0xFFA6B7A0),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: controller.selectedMedia.isEmpty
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
                          File(controller.selectedMedia.first.path),
                          fit: BoxFit.cover,
                        ),
                      ),
              ),
            ),
            const SizedBox(height: 16),
            Text(
              '${controller.selectedMedia.length} selected',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: 12),
            VypeField(
              controller: caption,
              hint: 'Write a caption…',
              maxLines: 4,
            ),
            const SizedBox(height: 14),
            DropdownButtonFormField<String>(
              value: visibility.value,
              decoration: const InputDecoration(labelText: 'Visibility'),
              items: const [
                DropdownMenuItem(value: 'PUBLIC', child: Text('Public')),
                DropdownMenuItem(value: 'FOLLOWERS', child: Text('Followers')),
                DropdownMenuItem(value: 'ONLY_ME', child: Text('Only me')),
              ],
              onChanged: (value) => visibility.value = value!,
            ),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('Allow comments'),
              value: comments.value,
              activeColor: VypeColors.purple,
              onChanged: (value) => comments.value = value,
            ),
            if (controller.error.isNotEmpty)
              Text(
                controller.error.value,
                style: const TextStyle(color: Colors.red),
              ),
            VypeButton(
              label: 'Share post',
              busy: controller.loading.value,
              onPressed: () async {
                if (await controller.publish(
                  caption: caption.text,
                  visibility: visibility.value,
                  allowComments: comments.value,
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
