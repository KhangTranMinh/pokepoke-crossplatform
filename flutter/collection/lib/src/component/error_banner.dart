import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';
import '../theme/radii.dart';
import '../theme/sizes.dart';
import '../theme/space.dart';
import '../theme/type.dart';
import 'pressable.dart';

/// Dòng báo lỗi trên danh sách, kèm một hành động.
class ErrorBanner extends StatelessWidget {
  const ErrorBanner({super.key, required this.text, required this.action, required this.onAction});

  final String text;
  final String action;
  final VoidCallback onAction;

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    return Semantics(
      liveRegion: true,
      child: Container(
        width: double.infinity,
        padding: const EdgeInsetsDirectional.fromSTEB(Space.m, Space.xs, Space.xs, Space.xs),
        decoration: BoxDecoration(
          color: colors.surface,
          borderRadius: Radii.banner,
          border: Border.all(color: colors.error),
        ),
        // Không đủ một hàng thì hành động xuống dưới, vẫn nằm bên phải.
        child: OverflowBar(
          alignment: MainAxisAlignment.spaceBetween,
          overflowAlignment: OverflowBarAlignment.end,
          children: [
            Padding(padding: const EdgeInsets.symmetric(vertical: Space.s), child: Text(text)),
            Pressable(
              onTap: onAction,
              child: ConstrainedBox(
                constraints: const BoxConstraints(minWidth: Sizes.touch, minHeight: Sizes.touch),
                child: Center(
                  widthFactor: 1,
                  heightFactor: 1,
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: Space.s),
                    child: Text(action, style: Type.strong.copyWith(color: colors.accent)),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
