import 'package:flutter/widgets.dart';

import '../models.dart';
import '../strings.dart';
import '../theme/page_theme.dart';
import '../theme/radii.dart';
import '../theme/space.dart';
import '../theme/type.dart';
import 'card_image.dart';
import 'pressable.dart';
import 'rarity_chip.dart';

/// Một ô của lưới, như ô của kho quà (CMP): ảnh và độ hiếm, tên, ngày đổi.
class CardTile extends StatelessWidget {
  const CardTile({
    super.key,
    required this.card,
    required this.strings,
    required this.width,
    required this.onTap,
    this.wide = false,
    this.imageProvider,
  });

  final OwnedCard card;
  final Strings strings;
  final double width;
  final VoidCallback onTap;

  /// Một cột: khung ảnh dẹt lại để ô không cao quá màn.
  final bool wide;
  final ImageProvider Function(String url)? imageProvider;

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    final redeemedAt = card.redeemedAt;
    return Pressable(
      label: [
        card.name,
        strings.rarity(card.rarity),
        if (redeemedAt != null) strings.redeemed(redeemedAt),
      ].join(', '),
      onTap: onTap,
      child: Container(
        clipBehavior: Clip.antiAlias,
        decoration: BoxDecoration(color: colors.surface, borderRadius: Radii.card),
        // Viền vẽ đè lên ảnh.
        foregroundDecoration: BoxDecoration(
          border: Border.all(color: colors.outline),
          borderRadius: Radii.card,
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            AspectRatio(
              aspectRatio: wide ? 1.5 : 1,
              child: Stack(
                fit: StackFit.expand,
                children: [
                  CardImage(url: card.imageUrl, width: width, inner: Space.s, provider: imageProvider),
                  PositionedDirectional(
                    start: Space.s,
                    top: Space.s,
                    child: RarityChip(rarity: card.rarity, strings: strings),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(Space.m, 10, Space.m, Space.m),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(card.name, style: Type.heading),
                  if (redeemedAt != null) ...[
                    const SizedBox(height: Space.xs),
                    Text(strings.date(redeemedAt), style: Type.caption.copyWith(color: colors.muted)),
                  ],
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
