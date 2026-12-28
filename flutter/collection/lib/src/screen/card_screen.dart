import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../component/button_kind.dart';
import '../component/card_back.dart';
import '../component/card_image.dart';
import '../component/nav_bar.dart';
import '../component/poke_button.dart';
import '../component/rarity_chip.dart';
import '../component/reduce_motion.dart';
import '../models.dart';
import '../strings.dart';
import '../theme/page_theme.dart';
import '../theme/radii.dart';
import '../theme/space.dart';

/// Một thẻ xem lớn, phủ lên lưới. Chạm thẻ hoặc nút để lật.
class CardScreen extends StatefulWidget {
  const CardScreen({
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
  State<CardScreen> createState() => _CardScreenState();
}

class _CardScreenState extends State<CardScreen> with TickerProviderStateMixin {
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
    final colors = PageTheme.of(context);
    final redeemedAt = card.redeemedAt;
    return Semantics(
      scopesRoute: true,
      namesRoute: true,
      explicitChildNodes: true,
      label: card.name,
      onDismiss: widget.onClose,
      child: ColoredBox(
        color: colors.background,
        child: SafeArea(
          bottom: false,
          child: Column(
            children: [
              NavBar(
                title: card.name,
                closes: false,
                backLabel: strings.closeCard,
                onBack: widget.onClose,
              ),
              Expanded(
                child: LayoutBuilder(
                  builder: (context, box) {
                    // Thẻ vừa cả bề rộng lẫn chiều cao còn lại sau nhãn và nút; chữ to thì cuộn.
                    final width = math.max(
                      200.0,
                      math.min(
                        math.min(box.maxWidth - Space.xl * 2, 420.0),
                        (box.maxHeight - 180) * 600 / 825,
                      ),
                    );
                    final bottom = Space.l + MediaQuery.paddingOf(context).bottom;
                    return SingleChildScrollView(
                      child: ConstrainedBox(
                        constraints: BoxConstraints(minHeight: box.maxHeight),
                        child: Padding(
                          padding: EdgeInsets.fromLTRB(Space.l, Space.xs, Space.l, bottom),
                          child: Column(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Column(
                                children: [
                                  SizedBox(width: width, child: _card(width)),
                                  const SizedBox(height: Space.l),
                                  RarityChip(rarity: card.rarity, strings: strings),
                                  if (redeemedAt != null) ...[
                                    const SizedBox(height: Space.s),
                                    Text(
                                      strings.redeemed(redeemedAt),
                                      textAlign: TextAlign.center,
                                      style: TextStyle(color: colors.muted),
                                    ),
                                  ],
                                ],
                              ),
                              Padding(
                                padding: const EdgeInsets.only(top: Space.l),
                                child: ConstrainedBox(
                                  constraints: const BoxConstraints(maxWidth: 420),
                                  child: SizedBox(
                                    width: double.infinity,
                                    child: PokeButton(
                                      text: strings.flip,
                                      onTap: _turn,
                                      kind: ButtonKind.secondary,
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _card(double width) => Semantics(
    image: true,
    // Độ hiếm đọc cùng thẻ, kể cả thẻ thường không có nhãn.
    label: _back
        ? widget.strings.cardBack
        : '${widget.card.name}, ${widget.strings.rarity(widget.card.rarity)}',
    onTap: _turn,
    onTapHint: widget.strings.flip,
    excludeSemantics: true,
    child: GestureDetector(
      onTap: _turn,
      child: AspectRatio(
        aspectRatio: 600 / 825,
        child: AnimatedBuilder(
          animation: Listenable.merge([_flip, _shine]),
          builder: (context, _) {
            final angle = _flip.value * math.pi;
            final showBack = angle > math.pi / 2;
            Widget face = showBack
                ? CardBack(rarity: widget.card.rarity)
                : ClipRRect(
                    borderRadius: Radii.panel,
                    child: CardImage(
                      url: widget.card.imageUrl,
                      width: width,
                      inner: Space.m,
                      provider: widget.imageProvider,
                    ),
                  );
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
    ),
  );
}
