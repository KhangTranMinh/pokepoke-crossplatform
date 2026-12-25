import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import 'models.dart';
import 'strings.dart';
import 'theme.dart';
import 'widgets.dart';

/// Một thẻ xem lớn, phủ lên lưới. Chạm thẻ hoặc nút để lật.
class CardDetail extends StatefulWidget {
  const CardDetail({
    super.key,
    required this.card,
    required this.strings,
    required this.onClose,
    this.imageProvider,
  });

  final OwnedCard card;
  final Strings strings;
  final VoidCallback onClose;
  final ImageProvider Function(String url)? imageProvider;

  @override
  State<CardDetail> createState() => _CardDetailState();
}

class _CardDetailState extends State<CardDetail> with TickerProviderStateMixin {
  late final _flip = AnimationController(vsync: this, duration: const Duration(milliseconds: 450));

  /// Vệt sáng chạy qua một lần khi mở thẻ hiếm.
  late final _shine = AnimationController(vsync: this, duration: const Duration(milliseconds: 1100));

  bool _back = false;
  bool _started = false;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    if (_started) return;
    _started = true;
    if (widget.card.rarity != Rarity.common && !reduceMotion(context)) _shine.forward();
  }

  @override
  void dispose() {
    _flip.dispose();
    _shine.dispose();
    super.dispose();
  }

  void _turn() {
    setState(() => _back = !_back);
    final target = _back ? 1.0 : 0.0;
    if (reduceMotion(context)) {
      _flip.value = target;
    } else {
      _flip.animateTo(target, curve: Curves.easeInOut);
    }
  }

  @override
  Widget build(BuildContext context) {
    final card = widget.card;
    final strings = widget.strings;
    final redeemedAt = card.redeemedAt;
    return Semantics(
      scopesRoute: true,
      namesRoute: true,
      explicitChildNodes: true,
      label: card.name,
      onDismiss: widget.onClose,
      child: ColoredBox(
        color: PageColors.scrim,
        child: SafeArea(
          child: LayoutBuilder(
            builder: (context, box) {
              // Thẻ vừa cả bề rộng lẫn khoảng 2/3 chiều cao; chữ to thì cuộn.
              final width = math.max(
                120.0,
                math.min(math.min(box.maxWidth - Space.xl * 2, 420.0), box.maxHeight * 0.66 * 600 / 825),
              );
              return Column(
                children: [
                  Align(
                    alignment: AlignmentDirectional.centerEnd,
                    child: Padding(
                      padding: const EdgeInsets.all(Space.s),
                      child: GlyphButton(
                        glyph: Glyph.close,
                        label: strings.closeCard,
                        color: PageColors.onScrim,
                        onTap: widget.onClose,
                      ),
                    ),
                  ),
                  Expanded(
                    child: SingleChildScrollView(
                      padding: const EdgeInsets.fromLTRB(Space.xl, 0, Space.xl, Space.xl),
                      child: Column(
                        children: [
                          SizedBox(width: width, child: _card(width)),
                          const SizedBox(height: Space.l),
                          Text(
                            card.name,
                            textAlign: TextAlign.center,
                            style: Type.title.copyWith(color: PageColors.onScrim),
                          ),
                          const SizedBox(height: Space.xs),
                          Text(
                            [
                              strings.rarity(card.rarity),
                              if (redeemedAt != null) strings.redeemed(redeemedAt),
                            ].join(' · '),
                            textAlign: TextAlign.center,
                            style: Type.body.copyWith(color: PageColors.onScrimMuted),
                          ),
                          const SizedBox(height: Space.l),
                          PrimaryButton(text: strings.flip, onTap: _turn),
                        ],
                      ),
                    ),
                  ),
                ],
              );
            },
          ),
        ),
      ),
    );
  }

  Widget _card(double width) => Semantics(
    image: true,
    label: _back ? widget.strings.cardBack : widget.card.name,
    onTap: _turn,
    onTapHint: widget.strings.flip,
    excludeSemantics: true,
    child: GestureDetector(
      onTap: _turn,
      child: AnimatedBuilder(
        animation: Listenable.merge([_flip, _shine]),
        builder: (context, _) {
          final angle = _flip.value * math.pi;
          final showBack = angle > math.pi / 2;
          Widget face = showBack
              ? CardBack(rarity: widget.card.rarity)
              : CardImage(url: widget.card.imageUrl, width: width, provider: widget.imageProvider);
          if (!showBack && _shine.isAnimating) {
            face = ShaderMask(
              blendMode: BlendMode.srcATop,
              shaderCallback: (bounds) {
                final at = _shine.value * 2.4 - 0.7;
                return LinearGradient(
                  begin: const Alignment(-1, -0.6),
                  end: const Alignment(1, 0.6),
                  colors: const [Color(0x00FFFFFF), Color(0x80FFF4C2), Color(0x6690E8FF), Color(0x00FFFFFF)],
                  stops: [at - 0.18, at - 0.04, at + 0.04, at + 0.18].map((s) => s.clamp(0.0, 1.0)).toList(),
                ).createShader(bounds);
              },
              child: face,
            );
          }
          if (angle == 0) return face;
          // Nửa sau xoay ngược lại để mặt sau không bị lộn gương.
          return Transform(
            alignment: Alignment.center,
            transform: Matrix4.identity()
              ..setEntry(3, 2, 0.0012)
              ..rotateY(showBack ? angle - math.pi : angle),
            child: face,
          );
        },
      ),
    ),
  );
}
