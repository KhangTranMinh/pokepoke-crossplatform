import 'dart:async';
import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';
import '../theme/space.dart';
import 'spinner.dart';

/// Kéo quá đầu danh sách rồi thả để tải lại, không dùng Material / Cupertino. [child] phải cuộn được.
class PullToRefresh extends StatefulWidget {
  const PullToRefresh({
    super.key,
    required this.refreshing,
    required this.label,
    required this.onRefresh,
    required this.child,
  });

  /// Đang tải lại khi đã có nội dung: hiện vòng xoay.
  final bool refreshing;
  final String label;
  final VoidCallback onRefresh;
  final Widget child;

  @override
  State<PullToRefresh> createState() => _PullToRefreshState();
}

class _PullToRefreshState extends State<PullToRefresh> {
  static const _refreshAt = 72.0;

  /// Đang kéo quá đầu danh sách bao xa.
  double _pull = 0;
  bool _dragging = false;

  bool _onScroll(ScrollNotification notification) {
    if (notification.depth != 0 || notification.metrics.axis != Axis.vertical) return false;
    final pull = math.max(0.0, -notification.metrics.pixels);
    final dragging = switch (notification) {
      ScrollStartNotification(:final dragDetails) => dragDetails != null,
      ScrollUpdateNotification(:final dragDetails) => dragDetails != null,
      OverscrollNotification(:final dragDetails) => dragDetails != null,
      _ => false,
    };
    // Vừa nhấc tay ở đủ xa.
    final released = _dragging && !dragging && _pull >= _refreshAt;
    final shown = dragging ? pull : 0.0;
    final changed = (shown > Space.l) != (_pull > Space.l);
    _dragging = dragging;
    _pull = shown;
    if (released || changed) {
      // Thông báo cuộn có thể tới giữa lúc đang layout: đổi state sau đó.
      scheduleMicrotask(() {
        if (!mounted) return;
        if (released) widget.onRefresh();
        setState(() {});
      });
    }
    return false;
  }

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    return Stack(
      children: [
        Positioned.fill(
          child: NotificationListener<ScrollNotification>(onNotification: _onScroll, child: widget.child),
        ),
        if (widget.refreshing || _pull > Space.l)
          Positioned(
            top: Space.xs,
            left: 0,
            right: 0,
            child: Center(
              child: DecoratedBox(
                decoration: BoxDecoration(
                  color: colors.surface,
                  shape: BoxShape.circle,
                  border: Border.all(color: colors.outline),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(Space.s),
                  child: Spinner(label: widget.label),
                ),
              ),
            ),
          ),
      ],
    );
  }
}
