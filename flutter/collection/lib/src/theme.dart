import 'package:flutter/widgets.dart';

// Mọi màu, hình, chữ, khoảng cách của trang nằm ở file này. Bảng màu như trang CMP
// (cmp/rewards/.../RewardsTheme.kt); giao diện trung tính, không thành phần Material / Cupertino.

class PageColors {
  const PageColors({
    required this.background,
    required this.surface,
    required this.text,
    required this.muted,
    required this.outline,
    required this.accent,
    required this.onAccent,
  });

  /// Màu nhấn theo `themeId` (api.md §20). `null` hoặc lạ → mặc định.
  factory PageColors.of({required bool dark, String? themeId}) {
    final (light, night) = switch (themeId) {
      'fire' => (0xFFB3421A, 0xFFFF9B73),
      'water' => (0xFF0B6B9E, 0xFF6CC7F5),
      'grass' => (0xFF2E7031, 0xFF86D489),
      'electric' => (0xFF7A5900, 0xFFF6C945),
      'psychic' => (0xFFA8326E, 0xFFF590C1),
      'dragon' => (0xFF4B46A8, 0xFFB0ABFF),
      _ => (0xFF24558A, 0xFF8FBDF0),
    };
    return dark
        ? PageColors(
            background: const Color(0xFF0F1114),
            surface: const Color(0xFF1A1D22),
            text: const Color(0xFFF1F2F4),
            muted: const Color(0xFFA9AFB8),
            outline: const Color(0xFF333842),
            accent: Color(night),
            onAccent: const Color(0xFF101216),
          )
        : PageColors(
            background: const Color(0xFFF4F5F7),
            surface: const Color(0xFFFFFFFF),
            text: const Color(0xFF15171A),
            muted: const Color(0xFF565D66),
            outline: const Color(0xFFD6D9DE),
            accent: Color(light),
            onAccent: const Color(0xFFFFFFFF),
          );
  }

  final Color background;
  final Color surface;
  final Color text;
  final Color muted;
  final Color outline;
  final Color accent;
  final Color onAccent;

  /// Nền sau thẻ đang xem và chữ trên nó, giống nhau ở sáng / tối.
  static const scrim = Color(0xFF0B0D10);
  static const onScrim = Color(0xFFF1F2F4);
  static const onScrimMuted = Color(0xFFB4BAC3);
}

abstract final class Space {
  static const xs = 4.0;
  static const s = 8.0;
  static const m = 12.0;
  static const l = 16.0;
  static const xl = 24.0;
}

abstract final class Radii {
  static const card = BorderRadius.all(Radius.circular(16));
  static const button = BorderRadius.all(Radius.circular(12));
}

abstract final class Type {
  static const title = TextStyle(fontSize: 28, fontWeight: FontWeight.w700);
  static const heading = TextStyle(fontSize: 17, fontWeight: FontWeight.w600);
  static const body = TextStyle(fontSize: 15);
  static const caption = TextStyle(fontSize: 13);
  static const button = TextStyle(fontSize: 15, fontWeight: FontWeight.w600);
}

class PageTheme extends InheritedWidget {
  const PageTheme({super.key, required this.colors, required super.child});

  final PageColors colors;

  static PageColors of(BuildContext context) =>
      context.dependOnInheritedWidgetOfExactType<PageTheme>()!.colors;

  @override
  bool updateShouldNotify(PageTheme oldWidget) => colors != oldWidget.colors;
}
