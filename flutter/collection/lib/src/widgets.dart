import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import 'models.dart';
import 'theme.dart';

/// Ảnh thẻ trong khung 600 × 825. Đang tải, lỗi, không có URL: ô giữ chỗ.
/// Ảnh placeholder vuông của server nằm giữa khung.
class CardImage extends StatelessWidget {
  const CardImage({super.key, required this.url, required this.width, this.provider});

  final String? url;
  final double width;

  /// Test thay ảnh mạng.
  final ImageProvider Function(String url)? provider;

  @override
  Widget build(BuildContext context) {
    const empty = _EmptyCard();
    final url = this.url;
    if (url == null) return const AspectRatio(aspectRatio: 600 / 825, child: empty);
    final pixels = (width * MediaQuery.devicePixelRatioOf(context)).round();
    return AspectRatio(
      aspectRatio: 600 / 825,
      child: Image(
        // Giải mã đúng cỡ hiển thị cho nhẹ bộ nhớ.
        image: provider?.call(url) ?? ResizeImage(NetworkImage(url), width: math.max(pixels, 1)),
        fit: BoxFit.contain,
        excludeFromSemantics: true,
        gaplessPlayback: true,
        frameBuilder: (_, child, frame, sync) => sync || frame != null ? child : empty,
        errorBuilder: (_, _, _) => empty,
      ),
    );
  }
}

class _EmptyCard extends StatelessWidget {
  const _EmptyCard();

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: Radii.card,
        border: Border.all(color: colors.outline),
      ),
      child: Center(
        child: CustomPaint(size: const Size.square(36), painter: _RingPainter(colors.outline)),
      ),
    );
  }
}

/// Mặt sau của thẻ, hình tự vẽ của PokePoke.
class CardBack extends StatelessWidget {
  const CardBack({super.key, required this.rarity});

  final Rarity rarity;

  @override
  Widget build(BuildContext context) => AspectRatio(
    aspectRatio: 600 / 825,
    child: CustomPaint(painter: _BackPainter(PageTheme.of(context).accent, rarity)),
  );
}

class _BackPainter extends CustomPainter {
  const _BackPainter(this.accent, this.rarity);

  final Color accent;
  final Rarity rarity;

  @override
  void paint(Canvas canvas, Size size) {
    final card = RRect.fromRectAndRadius(Offset.zero & size, Radius.circular(size.width * 0.05));
    canvas.drawRRect(
      card,
      Paint()
        ..shader = const LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFF2A2F3A), Color(0xFF14171D)],
        ).createShader(card.outerRect),
    );
    final line = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = size.width * 0.012
      ..color = accent;
    canvas.drawRRect(card.deflate(size.width * 0.05), line);
    final center = size.center(Offset.zero);
    // Số hình thoi theo độ hiếm.
    for (var i = 0; i < rarity.index + 2; i++) {
      final r = size.width * (0.12 + 0.09 * i);
      canvas.drawPath(
        Path()
          ..moveTo(center.dx, center.dy - r * 1.3)
          ..lineTo(center.dx + r, center.dy)
          ..lineTo(center.dx, center.dy + r * 1.3)
          ..lineTo(center.dx - r, center.dy)
          ..close(),
        line,
      );
    }
    canvas.drawCircle(center, size.width * 0.04, Paint()..color = accent);
  }

  @override
  bool shouldRepaint(_BackPainter old) => old.accent != accent || old.rarity != rarity;
}

class _RingPainter extends CustomPainter {
  const _RingPainter(this.color, {this.sweep = math.pi * 2, this.start = 0});

  final Color color;
  final double sweep;
  final double start;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawArc(
      (Offset.zero & size).deflate(2),
      start,
      sweep,
      false,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3
        ..strokeCap = StrokeCap.round
        ..color = color,
    );
  }

  @override
  bool shouldRepaint(_RingPainter old) =>
      old.color != color || old.sweep != sweep || old.start != start;
}

bool reduceMotion(BuildContext context) =>
    MediaQuery.disableAnimationsOf(context) || MediaQuery.reduceMotionOf(context);

class Spinner extends StatefulWidget {
  const Spinner({super.key, required this.label});

  final String label;

  @override
  State<Spinner> createState() => _SpinnerState();
}

class _SpinnerState extends State<Spinner> with SingleTickerProviderStateMixin {
  late final _turn = AnimationController(vsync: this, duration: const Duration(milliseconds: 900));

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    reduceMotion(context) ? _turn.stop() : _turn.repeat();
  }

  @override
  void dispose() {
    _turn.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Semantics(
    label: widget.label,
    liveRegion: true,
    child: AnimatedBuilder(
      animation: _turn,
      builder: (context, _) => CustomPaint(
        size: const Size.square(28),
        painter: _RingPainter(
          PageTheme.of(context).accent,
          sweep: math.pi * 1.5,
          start: _turn.value * math.pi * 2,
        ),
      ),
    ),
  );
}

/// Nhấn thì mờ đi, không ripple. Tối thiểu 48 × 48, chữ dài thì xuống dòng.
class Pressable extends StatefulWidget {
  const Pressable({super.key, required this.onTap, required this.child, this.label});

  final VoidCallback onTap;
  final Widget child;

  /// Đọc thay cho nội dung.
  final String? label;

  @override
  State<Pressable> createState() => _PressableState();
}

class _PressableState extends State<Pressable> {
  bool _pressed = false;

  void _press(bool value) => setState(() => _pressed = value);

  @override
  Widget build(BuildContext context) => Semantics(
    button: true,
    container: true,
    label: widget.label,
    excludeSemantics: widget.label != null,
    onTap: widget.onTap,
    child: GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTap: widget.onTap,
      onTapDown: (_) => _press(true),
      onTapUp: (_) => _press(false),
      onTapCancel: () => _press(false),
      child: Opacity(opacity: _pressed ? 0.6 : 1, child: widget.child),
    ),
  );
}

class PrimaryButton extends StatelessWidget {
  const PrimaryButton({super.key, required this.text, required this.onTap});

  final String text;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colors = PageTheme.of(context);
    return Pressable(
      onTap: onTap,
      child: Container(
        constraints: const BoxConstraints(minWidth: 48, minHeight: 48),
        padding: const EdgeInsets.symmetric(horizontal: Space.xl, vertical: Space.m),
        decoration: BoxDecoration(color: colors.accent, borderRadius: Radii.button),
        child: Center(
          widthFactor: 1,
          heightFactor: 1,
          child: Text(
            text,
            textAlign: TextAlign.center,
            style: Type.button.copyWith(color: colors.onAccent),
          ),
        ),
      ),
    );
  }
}

enum Glyph { close, reload }

/// Nút chỉ có hình (vẽ tay, không dùng font icon).
class GlyphButton extends StatelessWidget {
  const GlyphButton({
    super.key,
    required this.glyph,
    required this.label,
    required this.onTap,
    this.color,
  });

  final Glyph glyph;
  final String label;
  final VoidCallback onTap;
  final Color? color;

  @override
  Widget build(BuildContext context) => Pressable(
    label: label,
    onTap: onTap,
    child: SizedBox.square(
      dimension: 48,
      child: Center(
        child: CustomPaint(
          size: const Size.square(20),
          painter: _GlyphPainter(glyph, color ?? PageTheme.of(context).text),
        ),
      ),
    ),
  );
}

class _GlyphPainter extends CustomPainter {
  const _GlyphPainter(this.glyph, this.color);

  final Glyph glyph;
  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.2
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round
      ..color = color;
    final w = size.width;
    switch (glyph) {
      case Glyph.close:
        canvas.drawLine(Offset(w * .15, w * .15), Offset(w * .85, w * .85), paint);
        canvas.drawLine(Offset(w * .85, w * .15), Offset(w * .15, w * .85), paint);
      case Glyph.reload:
        canvas.drawArc((Offset.zero & size).deflate(2), 0, math.pi * 1.6, false, paint);
        canvas.drawPath(
          Path()
            ..moveTo(w * .98, w * .18)
            ..lineTo(w * .88, w * .48)
            ..lineTo(w * .6, w * .34),
          paint,
        );
    }
  }

  @override
  bool shouldRepaint(_GlyphPainter old) => old.glyph != glyph || old.color != color;
}
