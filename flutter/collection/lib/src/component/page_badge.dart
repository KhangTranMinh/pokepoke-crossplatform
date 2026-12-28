import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';

/// Nhãn cho người test biết trang viết bằng gì, là con của `Stack` ở gốc trang. Không bấm được, trình đọc
/// màn hình không thấy, không đổi bố cục. Inset dưới còn trống (vạch Home, thanh cử chỉ) thì nằm giữa dải đó;
/// thanh nút của Android hay không có inset thì nằm ngay trên.
class PageBadge extends StatelessWidget {
  const PageBadge({super.key, required this.text});

  final String text;

  static const _height = 16.0;

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    final media = MediaQuery.of(context);
    final inset = media.viewPadding.bottom;
    // Flutter không cho biết inset dưới có phải thanh nút không. Android điều hướng cử chỉ thì còn chừa
    // hai mép bên cho cử chỉ back, ba nút thì không.
    final buttons = !PageTheme.isIos(context) && media.systemGestureInsets.left == 0;
    final strip = !buttons && inset >= _height;
    final side = Directionality.of(context) == TextDirection.ltr ? media.viewPadding.left : media.viewPadding.right;
    return PositionedDirectional(
      // 32: né góc bo của màn hình.
      start: strip ? 32 : 4 + side,
      bottom: strip ? math.max(0, (inset - _height) / 2) : inset,
      child: IgnorePointer(
        child: ExcludeSemantics(
          child: Container(
            height: _height,
            padding: const EdgeInsets.symmetric(horizontal: 6),
            decoration: BoxDecoration(
              color: colors.surface.withValues(alpha: 0.5),
              borderRadius: const BorderRadius.all(Radius.circular(_height / 2)),
            ),
            child: Center(
              widthFactor: 1,
              child: Text(
                text,
                maxLines: 1,
                textScaler: TextScaler.noScaling,
                style: TextStyle(
                  color: colors.text.withValues(alpha: 0.5),
                  fontSize: 10,
                  fontWeight: FontWeight.w600,
                  height: 1.4,
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
