import 'package:flutter/widgets.dart';

import '../models.dart';
import '../strings.dart';
import '../theme/page_theme.dart';
import '../theme/radii.dart';
import '../theme/space.dart';
import '../theme/type.dart';

/// Nhãn độ hiếm; thẻ thường không có nhãn. Không tự đọc: nơi đặt đưa độ hiếm vào chữ của thẻ.
class RarityChip extends StatelessWidget {
  const RarityChip({super.key, required this.rarity, required this.strings});

  final Rarity rarity;
  final Strings strings;

  @override
  Widget build(BuildContext context) {
    if (rarity == Rarity.common) return const SizedBox.shrink();
    final colors = PageTheme.of(context);
    final ultra = rarity == Rarity.ultraRare;
    return ExcludeSemantics(
      child: MediaQuery.withClampedTextScaling(
        maxScaleFactor: 1.4,
        child: DecoratedBox(
          decoration: BoxDecoration(color: ultra ? colors.accent : colors.surface, borderRadius: Radii.chip),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: Space.s, vertical: 3),
            child: Text(
              strings.rarity(rarity),
              style: Type.chip.copyWith(color: ultra ? colors.onAccent : colors.text),
            ),
          ),
        ),
      ),
    );
  }
}
