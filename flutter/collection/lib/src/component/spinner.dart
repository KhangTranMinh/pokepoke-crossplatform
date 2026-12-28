import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';
import 'reduce_motion.dart';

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
        painter: _ArcPainter(PageTheme.of(context).accent, _turn.value * math.pi * 2),
      ),
    ),
  );
}

class _ArcPainter extends CustomPainter {
  const _ArcPainter(this.color, this.start);

  final Color color;
  final double start;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawArc(
      (Offset.zero & size).deflate(1.5),
      start,
      math.pi * 1.5,
      false,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3
        ..strokeCap = StrokeCap.round
        ..color = color,
    );
  }

  @override
  bool shouldRepaint(_ArcPainter old) => old.color != color || old.start != start;
}
