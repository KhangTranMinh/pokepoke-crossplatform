import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';

import 'component/page_badge.dart';
import 'component/plain_scroll.dart';
import 'host.dart';
import 'models.dart';
import 'screen/card_screen.dart';
import 'screen/collection_screen.dart';
import 'store.dart';
import 'strings.dart';
import 'theme/page_palette.dart';
import 'theme/page_theme.dart';
import 'theme/type.dart';
import 'version.dart';

const screenName = 'collection';

class CollectionApp extends StatefulWidget {
  const CollectionApp({super.key, required this.host, this.imageProvider, this.platform});

  final Host host;

  /// Test thay ảnh mạng.
  final ImageProvider Function(String url)? imageProvider;

  /// Test thay nền tảng; `null`: nơi đang chạy.
  final TargetPlatform? platform;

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
    final colors = pageColors(dark: config.darkTheme, themeId: config.themeId);
    final strings = Strings(config.language);
    return WidgetsApp(
      color: colors.accent,
      debugShowCheckedModeBanner: false,
      // Một màn duy nhất, không cần Navigator: thẻ đang xem là lớp phủ.
      builder: (context, _) => PageTheme(
        colors: colors,
        ios: (widget.platform ?? defaultTargetPlatform) == TargetPlatform.iOS,
        child: DefaultTextStyle(
          style: Type.body.copyWith(color: colors.text),
          child: ScrollConfiguration(
            behavior: const PlainScroll(),
            child: ColoredBox(color: colors.background, child: _content(strings, config.showBadge)),
          ),
        ),
      ),
    );
  }

  Widget _content(Strings strings, bool showBadge) {
    final open = _open;
    return Stack(
      children: [
        // Đang xem một thẻ thì trình đọc màn hình không thấy lưới phía sau.
        ExcludeSemantics(
          excluding: open != null,
          child: CollectionScreen(
            store: _store,
            strings: strings,
            onClose: widget.host.close,
            onOpen: _show,
            imageProvider: widget.imageProvider,
          ),
        ),
        if (open != null)
          Positioned.fill(
            child: CardScreen(
              key: ValueKey(open.id),
              card: open,
              strings: strings,
              onClose: () => _show(null),
              imageProvider: widget.imageProvider,
            ),
          ),
        // Trên mọi màn, kể cả lớp phủ xem thẻ.
        if (showBadge) const PageBadge(text: 'Flutter $libraryVersion'),
      ],
    );
  }
}
