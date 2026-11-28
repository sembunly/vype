import 'package:get/get.dart';

class DashboardController extends GetxController {
  final currentIndex = 0.obs;
  void select(int index) => currentIndex.value = index;
}
