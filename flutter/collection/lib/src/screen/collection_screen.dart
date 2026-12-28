import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../component/card_tile.dart';
import '../component/error_banner.dart';
import '../component/glyph_button.dart';
import '../component/nav_bar.dart';
import '../component/pull_to_refresh.dart';
import '../component/spinner.dart';
import '../component/state_message.dart';
import '../component/tile_columns.dart';
import '../icon/glyph.dart';
import '../models.dart';
import '../store.dart';
import '../strings.dart';
import '../theme/page_theme.dart';
import '../theme/sizes.dart';
import '../theme/space.dart';

/// Lưới thẻ đã đổi.
class CollectionScreen extends StatelessWidget {
  const CollectionScreen({
    super.key,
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
  Widget build(BuildContext context) => SafeArea(
    bottom: false,
    child: ListenableBuilder(
      listenable: store,
      builder: (context, _) {
        final cards = store.cards;
        final error = store.error;
        return Column(
          children: [
            NavBar(
              title: strings.title,
              closes: true,
              backLabel: strings.close,
              onBack: onClose,
              // Trình đọc màn hình không kéo để làm mới được.
              trailing: cards != null && MediaQuery.accessibleNavigationOf(context)
                  ? GlyphButton(glyph: Glyph.reload, label: strings.reload, onTap: store.load)
                  : null,
            ),
            if (cards != null && error != null) _banner(error),
            Expanded(
              child: PullToRefresh(
                // Chưa có gì thì vòng xoay nằm giữa màn.
                refreshing: cards != null && store.loading,
                label: strings.loading,
                onRefresh: store.load,
                child: LayoutBuilder(builder: (context, box) => _list(context, box, cards, error)),
              ),
            ),
          ],
        );
      },
    ),
  );

  Widget _banner(LoadError error) => ConstrainedBox(
    constraints: const BoxConstraints(maxWidth: Sizes.content),
    child: Padding(
      padding: const EdgeInsets.symmetric(horizontal: Space.l, vertical: Space.xs),
      child: ErrorBanner(
        text: error == LoadError.offline ? strings.offline : strings.failed,
        action: strings.retry,
        onAction: store.load,
      ),
    ),
  );

  Widget _list(BuildContext context, BoxConstraints box, List<OwnedCard>? cards, LoadError? error) {
    if (cards == null || cards.isEmpty) {
      final Widget child;
      if (cards != null) {
        child = StateMessage(title: strings.emptyTitle, body: strings.emptyBody);
      } else if (error != null) {
        final offline = error == LoadError.offline;
        child = StateMessage(
          title: offline ? strings.offline : strings.failed,
          body: offline ? strings.offlineBody : strings.failedBody,
          action: strings.retry,
          onAction: store.load,
        );
      } else {
        child = Spinner(label: strings.loading);
      }
      // Cuộn được để kéo làm mới và để chữ to không bị cắt.
      return SingleChildScrollView(
        child: ConstrainedBox(
          constraints: BoxConstraints(minHeight: box.maxHeight, minWidth: box.maxWidth),
          child: Center(child: child),
        ),
      );
    }

    final padding = MediaQuery.paddingOf(context);
    final inner = box.maxWidth - padding.horizontal;
    // Trên màn rộng lề giãn ra, nội dung không quá [Sizes.content].
    final side = Space.l + math.max(0.0, (inner - Sizes.content) / 2);
    final width = inner - side * 2;
    final columns = tileColumns(width, MediaQuery.textScalerOf(context).scale(10) / 10);
    final tile = columns == 1
        ? math.min(Sizes.maxTile, width)
        : (width - Space.m * (columns - 1)) / columns;
    return ListView.builder(
      padding: EdgeInsets.fromLTRB(
        side + padding.left,
        Space.xs,
        side + padding.right,
        Space.l + padding.bottom,
      ),
      // Dòng đầu là số thẻ.
      itemCount: 1 + (cards.length + columns - 1) ~/ columns,
      itemBuilder: (context, index) {
        if (index == 0) {
          return Padding(
            padding: const EdgeInsets.only(bottom: Space.m),
            child: Text(
              strings.count(cards.length),
              style: TextStyle(color: PageTheme.of(context).muted),
            ),
          );
        }
        final start = (index - 1) * columns;
        return Padding(
          padding: const EdgeInsets.only(bottom: Space.m),
          child: _row(cards, start, columns, tile),
        );
      },
    );
  }

  /// Các ô cùng hàng cao bằng nhau; hàng cuối thiếu ô thì chừa trống.
  Widget _row(List<OwnedCard> cards, int start, int columns, double width) {
    Widget tile(OwnedCard card) => CardTile(
      key: ValueKey('card-${card.id}'),
      card: card,
      strings: strings,
      width: width,
      wide: columns == 1,
      onTap: () => onOpen(card),
      imageProvider: imageProvider,
    );
    if (columns == 1) {
      return Center(child: SizedBox(width: width, child: tile(cards[start])));
    }
    return IntrinsicHeight(
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          for (var i = 0; i < columns; i++) ...[
            if (i > 0) const SizedBox(width: Space.m),
            Expanded(
              child: start + i < cards.length ? tile(cards[start + i]) : const SizedBox.shrink(),
            ),
          ],
        ],
      ),
    );
  }
}
