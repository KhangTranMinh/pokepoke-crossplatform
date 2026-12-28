import 'package:flutter/widgets.dart';

import '../models.dart';
import '../theme/page_theme.dart';

/// Mặt sau của thẻ, hình tự vẽ của PokePoke. Lấp đầy khung của nơi đặt.
class CardBack extends StatelessWidget {
  const CardBack({super.key, required this.rarity});

  final Rarity rarity;

  @override
  Widget build(BuildContext context) =>
      CustomPaint(size: Size.infinite, painter: _BackPainter(PageTheme.of(context).accent, rarity));
}

class _BackPainter extends CustomPainter {
  const _BackPainter(this.accent, this.rarity);

  final Color accent;
  final Rarity rarity;

  @override
  void paint(Canvas canvas, Size size) {
    final card = RRect.fromRectAndRadius(Offset.zero & size, const Radius.circular(20));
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
