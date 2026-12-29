import 'package:flutter/widgets.dart';

/// Vai màu của trang, do app chính đưa vào (docs/host-api.md); cùng tên với bản CMP.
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

  /// `colors` của kênh: mỗi vai là số `0xRRGGBB` (byte cao hơn bị bỏ qua). Thiếu hay sai kiểu một vai thì `null`.
  static PageColors? tryParse(Object? value) {
    if (value is! Map) return null;
    var broken = false;
    Color role(String name) {
      final rgb = value[name];
      if (rgb is! int) broken = true;
      return Color(0xFF000000 | (rgb is int ? rgb & 0xFFFFFF : 0));
    }

    final colors = PageColors(
      background: role('background'),
      surface: role('surface'),
      inset: role('inset'),
      text: role('text'),
      muted: role('muted'),
      outline: role('outline'),
      accent: role('accent'),
      onAccent: role('onAccent'),
      container: role('container'),
      onContainer: role('onContainer'),
      gold: role('gold'),
      error: role('error'),
    );
    return broken ? null : colors;
  }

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

  /// Chỉ cho credit; trang này chưa dùng, giữ để hai trang cùng một bộ vai.
  final Color gold;
  final Color error;
}
