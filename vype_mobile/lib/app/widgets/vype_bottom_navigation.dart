import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';

import '../core/theme/vype_theme.dart';

class VypeBottomNavigation extends StatelessWidget {
  const VypeBottomNavigation({
    super.key,
    required this.selectedIndex,
    required this.onSelected,
  });
  final int selectedIndex;
  final ValueChanged<int> onSelected;
  static const _assets = [
    'assets/vype/navigation/home.svg',
    'assets/vype/navigation/explore.svg',
    'assets/vype/navigation/create.svg',
    'assets/vype/navigation/reels.svg',
    'assets/vype/navigation/profile.svg',
  ];

  @override
  Widget build(BuildContext context) => SizedBox(
    height: 76,
    child: DecoratedBox(
      decoration: const BoxDecoration(
        color: VypeColors.navigation,
        border: Border(top: BorderSide(color: VypeColors.surface)),
      ),
      child: Row(
        children: List.generate(
          _assets.length,
          (index) => Expanded(
            child: InkResponse(
              onTap: () => onSelected(index),
              radius: 32,
              child: Center(
                child: SvgPicture.asset(
                  _assets[index],
                  width: 26,
                  height: 26,
                  colorFilter: const ColorFilter.mode(
                    VypeColors.ink,
                    BlendMode.srcIn,
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    ),
  );
}
