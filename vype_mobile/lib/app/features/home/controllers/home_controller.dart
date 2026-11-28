import 'package:get/get.dart';
import 'package:image_picker/image_picker.dart';

import '../../create_post/controllers/create_post_controller.dart';
import '../../dashboard/controllers/dashboard_controller.dart';

class HomeController extends GetxController {
  final viewedStories = <int>{}.obs;

  void markStoryViewed(int index) => viewedStories.add(index);

  Future<void> openCamera() async {
    final photo = await ImagePicker().pickImage(
      source: ImageSource.camera,
      imageQuality: 88,
    );
    if (photo == null) return;

    Get.find<CreatePostController>().selectedMedia.assignAll([photo]);
    Get.find<DashboardController>().select(2);
  }
}
