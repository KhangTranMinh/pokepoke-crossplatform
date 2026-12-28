import 'package:flutter/widgets.dart';

import '../icon/glyph.dart';
import '../icon/glyph_icon.dart';
import '../theme/page_theme.dart';
import '../theme/sizes.dart';
import 'pressable.dart';

/// Nút chỉ có hình, 48 × 48.
class GlyphButton extends StatelessWidget {
  const GlyphButton({super.key, required this.glyph, required this.label, required this.onTap});

  final Glyph glyph;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => Pressable(
    label: label,
    onTap: onTap,
    child: SizedBox.square(
      dimension: Sizes.touch,
      child: Center(child: GlyphIcon(glyph, color: PageTheme.of(context).text)),
    ),
  );
}
