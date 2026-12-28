import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';
import '../theme/radii.dart';
import '../theme/sizes.dart';
import '../theme/space.dart';
import '../theme/type.dart';
import 'button_kind.dart';
import 'pressable.dart';

/// Cao tối thiểu 48, chữ dài thì xuống dòng.
class PokeButton extends StatelessWidget {
  const PokeButton({super.key, required this.text, required this.onTap, this.kind = ButtonKind.primary});

  final String text;
  final VoidCallback onTap;
  final ButtonKind kind;

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    final primary = kind == ButtonKind.primary;
    return Pressable(
      onTap: onTap,
      child: Container(
        constraints: const BoxConstraints(minWidth: Sizes.touch, minHeight: Sizes.touch),
        padding: const EdgeInsets.symmetric(horizontal: Space.l, vertical: Space.m),
        decoration: BoxDecoration(
          color: primary ? colors.accent : null,
          border: primary ? null : Border.all(color: colors.outline),
          borderRadius: Radii.button,
        ),
        child: Center(
          widthFactor: 1,
          heightFactor: 1,
          child: Text(
            text,
            textAlign: TextAlign.center,
            style: Type.strong.copyWith(color: primary ? colors.onAccent : colors.text),
          ),
        ),
      ),
    );
  }
}
