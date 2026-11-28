import 'package:flutter/material.dart';

import '../widgets/vype_widgets.dart';

class HomeView extends StatelessWidget {
  const HomeView({super.key});
  @override
  Widget build(BuildContext context) => const VypePage(
    title: 'vype.',
    child: PlaceholderPanel(
      title: 'Home feed coming soon',
      detail: 'The current backend does not yet provide a feed endpoint.',
    ),
  );
}
