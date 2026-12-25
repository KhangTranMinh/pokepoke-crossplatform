import 'dart:async';
import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import 'detail.dart';
import 'host.dart';
import 'models.dart';
import 'store.dart';
import 'strings.dart';
import 'theme.dart';
import 'widgets.dart';

const screenName = 'collection';

class CollectionApp extends StatefulWidget {
  const CollectionApp({super.key, required this.host, this.imageProvider});

  final Host host;

  /// Test thay ảnh mạng.
  final ImageProvider Function(String url)? imageProvider;

  @override
  State<CollectionApp> createState() => _CollectionAppState();
}

class _CollectionAppState extends State<CollectionApp> {
  late final _store = CollectionStore(widget.host);
  late final AppLifecycleListener _lifecycle;

  HostConfig? _config;
  OwnedCard? _open;

  @override
  void initState() {
    super.initState();
    _lifecycle = AppLifecycleListener(
      onShow: () {
        if (_config != null) _store.load();
      },
    );
    _start();
  }

  Future<void> _start() async {
    final config = await widget.host.ready(
      onConfig: (config) {
        if (mounted) setState(() => _config = config);
      },
      onBack: () => _show(null),
    );
    if (!mounted) return;
    setState(() => _config ??= config);
    widget.host.screenViewed(screenName);
    await _store.load();
  }

  void _show(OwnedCard? card) {
    if (!mounted || (card == null && _open == null)) return;
    setState(() => _open = card);
    widget.host.canGoBack(card != null);
  }

  @override
  void dispose() {
    _lifecycle.dispose();
    _store.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final config = _config;
    // Chưa có cấu hình thì chưa biết sáng / tối: để trong suốt cho nền của view native lộ ra.
    if (config == null) return const SizedBox.expand();
    final colors = PageColors.of(dark: config.darkTheme, themeId: config.themeId);
    final strings = Strings(config.language);
    return WidgetsApp(
      color: colors.accent,
      debugShowCheckedModeBanner: false,
      // Một màn duy nhất, không cần Navigator: thẻ đang xem là lớp phủ.
      builder: (context, _) => PageTheme(
        colors: colors,
        child: DefaultTextStyle(
          style: Type.body.copyWith(color: colors.text),
          child: ScrollConfiguration(
            behavior: const _PlainScroll(),
            child: ColoredBox(color: colors.background, child: _content(strings)),
          ),
        ),
      ),
    );
  }

  Widget _content(Strings strings) {
    final open = _open;
    return Stack(
      children: [
        // Đang xem một thẻ thì trình đọc màn hình không thấy lưới phía sau.
        ExcludeSemantics(
          excluding: open != null,
          child: _Collection(
            store: _store,
            strings: strings,
            onClose: widget.host.close,
            onOpen: _show,
            imageProvider: widget.imageProvider,
          ),
        ),
        if (open != null)
          Positioned.fill(
            child: CardDetail(
              key: ValueKey(open.id),
              card: open,
              strings: strings,
              onClose: () => _show(null),
              imageProvider: widget.imageProvider,
            ),
          ),
      ],
    );
  }
}

/// Không kéo giãn hay quầng sáng kiểu Material: nảy như nhau trên hai nền tảng.
class _PlainScroll extends ScrollBehavior {
  const _PlainScroll();

  @override
  Widget buildOverscrollIndicator(BuildContext context, Widget child, ScrollableDetails details) => child;

  @override
  ScrollPhysics getScrollPhysics(BuildContext context) =>
      const BouncingScrollPhysics(parent: AlwaysScrollableScrollPhysics());
}

class _Collection extends StatefulWidget {
  const _Collection({
    required this.store,
    required this.strings,
    required this.onClose,
    required this.onOpen,
    this.imageProvider,
  });

  final CollectionStore store;
  final Strings strings;
  final VoidCallback onClose;
  final ValueChanged<OwnedCard> onOpen;
  final ImageProvider Function(String url)? imageProvider;

  @override
  State<_Collection> createState() => _CollectionState();
}

class _CollectionState extends State<_Collection> {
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
        if (released) widget.store.load();
        setState(() {});
      });
    }
    return false;
  }

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      bottom: false,
      child: ListenableBuilder(
        listenable: widget.store,
        builder: (context, _) {
          final cards = widget.store.cards;
          final error = widget.store.error;
          return Column(
            children: [
              _header(context, cards),
              if (cards != null && error != null) _banner(context, error),
              Expanded(
                child: Stack(
                  children: [
                    Positioned.fill(
                      child: NotificationListener<ScrollNotification>(
                        onNotification: _onScroll,
                        child: LayoutBuilder(builder: (context, box) => _list(context, box, cards, error)),
                      ),
                    ),
                    // Chưa có gì thì vòng xoay nằm giữa màn (trong _list).
                    if (cards != null && (widget.store.loading || _pull > Space.l))
                      Positioned(top: Space.s, left: 0, right: 0, child: Center(child: _refreshing())),
                  ],
                ),
              ),
            ],
          );
        },
      ),
    );
  }

  Widget _refreshing() => Builder(
    builder: (context) => DecoratedBox(
      decoration: BoxDecoration(color: PageTheme.of(context).surface, shape: BoxShape.circle),
      child: Padding(
        padding: const EdgeInsets.all(Space.s),
        child: Spinner(label: widget.strings.loading),
      ),
    ),
  );

  Widget _header(BuildContext context, List<OwnedCard>? cards) {
    final strings = widget.strings;
    return Padding(
      padding: const EdgeInsetsDirectional.fromSTEB(Space.s, Space.xs, Space.s, Space.xs),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          GlyphButton(glyph: Glyph.close, label: strings.close, onTap: widget.onClose),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: Space.s, vertical: Space.xs),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Tiêu đề vốn đã to: chữ to chỉ phóng tới 1,4 lần để còn chỗ cho thẻ.
                  Semantics(
                    header: true,
                    child: MediaQuery.withClampedTextScaling(
                      maxScaleFactor: 1.4,
                      child: Text(strings.title, style: Type.title),
                    ),
                  ),
                  if (cards != null && cards.isNotEmpty)
                    Text(
                      strings.count(cards.length),
                      style: Type.caption.copyWith(color: PageTheme.of(context).muted),
                    ),
                ],
              ),
            ),
          ),
          if (cards != null) GlyphButton(glyph: Glyph.reload, label: strings.reload, onTap: widget.store.load),
        ],
      ),
    );
  }

  Widget _banner(BuildContext context, LoadError error) {
    final colors = PageTheme.of(context);
    final strings = widget.strings;
    return Semantics(
      liveRegion: true,
      child: Container(
        width: double.infinity,
        margin: const EdgeInsets.fromLTRB(Space.l, 0, Space.l, Space.s),
        padding: const EdgeInsets.all(Space.m),
        decoration: BoxDecoration(
          color: colors.surface,
          borderRadius: Radii.button,
          border: Border.all(color: colors.outline),
        ),
        child: Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: Space.m,
          runSpacing: Space.s,
          children: [
            Text(error == LoadError.offline ? strings.offline : strings.failed),
            Pressable(
              onTap: widget.store.load,
              child: Padding(
                padding: const EdgeInsets.symmetric(vertical: Space.m),
                child: Text(strings.retry, style: Type.button.copyWith(color: colors.accent)),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _list(BuildContext context, BoxConstraints box, List<OwnedCard>? cards, LoadError? error) {
    final strings = widget.strings;
    if (cards == null || cards.isEmpty) {
      final Widget child;
      if (cards != null) {
        child = _message(context, strings.emptyTitle, strings.emptyBody);
      } else if (error != null) {
        child = _message(
          context,
          error == LoadError.offline ? strings.offline : strings.failed,
          error == LoadError.offline ? strings.offlineBody : strings.failedBody,
          retry: true,
        );
      } else {
        child = Spinner(label: strings.loading);
      }
      // Cuộn được để kéo làm mới và để chữ to không bị cắt.
      return SingleChildScrollView(
        child: ConstrainedBox(
          constraints: BoxConstraints(minHeight: box.maxHeight),
          child: Center(child: Padding(padding: const EdgeInsets.all(Space.xl), child: child)),
        ),
      );
    }

    // Chữ càng to thì ô càng rộng, ít cột hơn.
    final textScale = MediaQuery.textScalerOf(context).scale(10) / 10;
    final minTile = 130 * textScale.clamp(1.0, 2.0);
    final padding = MediaQuery.paddingOf(context);
    final width = box.maxWidth - Space.l * 2 - padding.horizontal;
    final columns = math.max(1, (width + Space.m) ~/ (minTile + Space.m));
    // Một cột thì không phóng thẻ quá to.
    final tile = math.min(320.0, (width - Space.m * (columns - 1)) / columns);
    return ListView.builder(
      padding: EdgeInsets.fromLTRB(Space.l, Space.s, Space.l, Space.l + padding.bottom),
      itemCount: (cards.length + columns - 1) ~/ columns,
      itemBuilder: (context, row) => Padding(
        padding: const EdgeInsets.only(bottom: Space.l),
        child: Row(
          mainAxisAlignment: columns == 1 ? MainAxisAlignment.center : MainAxisAlignment.start,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            for (var i = row * columns; i < math.min((row + 1) * columns, cards.length); i++)
              Padding(
                padding: EdgeInsetsDirectional.only(start: i % columns == 0 ? 0 : Space.m),
                child: SizedBox(width: tile, child: _tile(context, cards[i], tile)),
              ),
          ],
        ),
      ),
    );
  }

  Widget _tile(BuildContext context, OwnedCard card, double width) {
    final colors = PageTheme.of(context);
    final strings = widget.strings;
    final redeemedAt = card.redeemedAt;
    return Pressable(
      key: ValueKey('card-${card.id}'),
      label: [
        card.name,
        strings.rarity(card.rarity),
        if (redeemedAt != null) strings.redeemed(redeemedAt),
      ].join(', '),
      onTap: () => widget.onOpen(card),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          CardImage(url: card.imageUrl, width: width, provider: widget.imageProvider),
          const SizedBox(height: Space.s),
          Text(card.name, style: Type.heading),
          if (card.rarity != Rarity.common)
            Text(
              strings.rarity(card.rarity),
              style: Type.caption.copyWith(color: colors.accent, fontWeight: FontWeight.w600),
            ),
          if (redeemedAt != null)
            Text(strings.date(redeemedAt), style: Type.caption.copyWith(color: colors.muted)),
        ],
      ),
    );
  }

  Widget _message(BuildContext context, String title, String body, {bool retry = false}) => Semantics(
    liveRegion: true,
    child: Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Text(title, textAlign: TextAlign.center, style: Type.heading),
        const SizedBox(height: Space.s),
        Text(
          body,
          textAlign: TextAlign.center,
          style: Type.body.copyWith(color: PageTheme.of(context).muted),
        ),
        if (retry) ...[
          const SizedBox(height: Space.l),
          PrimaryButton(text: widget.strings.retry, onTap: widget.store.load),
        ],
      ],
    ),
  );
}
