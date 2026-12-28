import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import 'glyph.dart';

/// Chỉ để nhìn: chỗ dùng phải tự đặt chữ cho trình đọc màn hình.
class GlyphIcon extends StatelessWidget {
  const GlyphIcon(this.glyph, {super.key, required this.color});

  final Glyph glyph;
  final Color color;

  @override
  Widget build(BuildContext context) =>
      CustomPaint(size: const Size.square(24), painter: _GlyphPainter(glyph, color));
}

class _GlyphPainter extends CustomPainter {
  const _GlyphPainter(this.glyph, this.color);

  final Glyph glyph;
  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.scale(size.width / 24);
    final paint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.1
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round
      ..color = color;
    for (final line in glyph.lines) {
      final path = Path()..moveTo(line[0], line[1]);
      for (var i = 2; i < line.length; i += 2) {
        path.lineTo(line[i], line[i + 1]);
      }
      canvas.drawPath(path, paint);
    }
    if (glyph == Glyph.reload) {
      canvas.drawArc(const Rect.fromLTRB(4, 4, 20, 20), 0, math.pi * 1.7, false, paint);
    }
  }

  @override
  bool shouldRepaint(_GlyphPainter old) => old.glyph != glyph || old.color != color;
}
