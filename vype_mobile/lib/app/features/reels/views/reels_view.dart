import 'package:flutter/material.dart';

import '../../../core/theme/vype_theme.dart';

class ReelsView extends StatelessWidget {
  const ReelsView({super.key});
  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Padding(
            padding: EdgeInsets.fromLTRB(18, 24, 18, 14),
            child: Text(
              'Reels',
              style: TextStyle(fontSize: 24, fontWeight: FontWeight.w700),
            ),
          ),
          Expanded(
            child: Container(
              color: VypeColors.gallery[5],
              child: const Stack(
                children: [
                  Positioned(
                    left: 20,
                    bottom: 55,
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          '@alex.morgan',
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 17,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        SizedBox(height: 6),
                        Text(
                          'Original audio • VYPE',
                          style: TextStyle(color: Colors.white),
                        ),
                      ],
                    ),
                  ),
                  Positioned(
                    right: 18,
                    bottom: 130,
                    child: Column(
                      children: [
                        Icon(
                          Icons.favorite_border,
                          color: Colors.white,
                          size: 33,
                        ),
                        SizedBox(height: 18),
                        Icon(
                          Icons.mode_comment_outlined,
                          color: Colors.white,
                          size: 33,
                        ),
                        SizedBox(height: 18),
                        Icon(Icons.north_east, color: Colors.white, size: 33),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    ),
  );
}
