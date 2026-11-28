import 'package:flutter/material.dart';

import '../widgets/vype_widgets.dart';

class ExploreView extends StatelessWidget {
  const ExploreView({super.key});
  @override
  Widget build(BuildContext context) => const VypePage(
    title: 'Explore',
    child: PlaceholderPanel(
      title: 'Explore coming soon',
      detail: 'Search people is available under Social while feed discovery is unfinished.',
    ),
  );
}
