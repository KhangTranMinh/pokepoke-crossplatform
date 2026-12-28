import 'package:flutter/widgets.dart';

/// Vai màu của trang, cùng tên với bản CMP (docs/design.md).
@immutable
class PageColors {
  const PageColors({
    required this.background,
    required this.surface,
    required this.inset,
    required this.text,
    required this.muted,
    required this.outline,
    required this.accent,
    required this.onAccent,
    required this.container,
    required this.onContainer,
    required this.gold,
    required this.error,
  });

  final Color background;
  final Color surface;

  /// Nền sau ảnh thẻ, nút tắt.
  final Color inset;
  final Color text;
  final Color muted;
  final Color outline;
  final Color accent;
  final Color onAccent;
  final Color container;
  final Color onContainer;

  /// Chỉ cho credit; trang này chưa dùng, giữ để bảng giống bản CMP.
  final Color gold;
  final Color error;
}
