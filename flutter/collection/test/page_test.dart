import 'dart:async';
import 'dart:io';

import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/component/card_back.dart';
import 'package:pokepoke_collection/src/component/glyph_button.dart';
import 'package:pokepoke_collection/src/component/poke_button.dart';
import 'package:pokepoke_collection/src/component/spinner.dart';
import 'package:pokepoke_collection/src/component/tile_columns.dart';
import 'package:pokepoke_collection/src/host.dart';
import 'package:pokepoke_collection/src/theme/page_colors.dart';
import 'package:pokepoke_collection/src/theme/page_theme.dart';
import 'package:pokepoke_collection/src/icon/glyph.dart';
import 'package:pokepoke_collection/src/page.dart';
import 'package:pokepoke_collection/src/screen/card_screen.dart';
import 'package:pokepoke_collection/src/version.dart';

import 'fakes.dart';

Future<void> open(WidgetTester tester, FakeHost host, {TargetPlatform platform = TargetPlatform.android}) async {
  await tester.pumpWidget(CollectionApp(host: host, imageProvider: PendingImage.new, platform: platform));
  await tester.pump();
  await tester.pump();
}

/// Đợi hết hiệu ứng. Không dùng pumpAndSettle: vòng xoay chạy mãi.
Future<void> settle(WidgetTester tester) async {
  for (var i = 0; i < 20; i++) {
    await tester.pump(const Duration(milliseconds: 100));
  }
}

/// TalkBack / VoiceOver đang bật.
void screenReader(WidgetTester tester) {
  tester.platformDispatcher.accessibilityFeaturesTestValue = const FakeAccessibilityFeatures(accessibleNavigation: true);
  addTearDown(tester.platformDispatcher.clearAccessibilityFeaturesTestValue);
}

HostResponse ok(int count) => HostResponse(200, collectionJson(count));

void main() {
  late FakeHost host;
  setUp(() => host = FakeHost());

  testWidgets('loading, then the cards newest first, reported once', (tester) async {
    final response = Completer<HostResponse>();
    host.answer = () => response.future;
    await open(tester, host);
    expect(find.byType(Spinner), findsOneWidget);
    expect(find.text('My collection'), findsOneWidget);
    response.complete(ok(3));
    await settle(tester);
    expect(find.byType(Spinner), findsNothing);
    expect(find.text('3 cards'), findsOneWidget);
    expect(find.text('Jan 20, 2027'), findsOneWidget);
    // Thẻ của quà đã tắt (thẻ thứ hai) vẫn hiện.
    expect(find.text('Blastoise'), findsOneWidget);
    expect(tester.getTopLeft(find.text('Charizard')).dx, lessThan(tester.getTopLeft(find.text('Blastoise')).dx));
    expect(host.requests, ['GET v1/me/rewards']);
    expect(host.events, ['viewed:collection']);
  });

  testWidgets('empty collection', (tester) async {
    host.answer = () async => ok(0);
    await open(tester, host);
    expect(find.text('No cards yet'), findsOneWidget);
    expect(find.text('Try again'), findsNothing);
  });

  testWidgets('offline without content shows retry, which loads', (tester) async {
    host.answer = () async => throw HostNetworkException();
    await open(tester, host);
    expect(find.text("You're offline"), findsOneWidget);
    host.answer = () async => ok(1);
    await tester.tap(find.text('Try again'));
    await settle(tester);
    expect(find.text('Charizard'), findsOneWidget);
    expect(find.text("You're offline"), findsNothing);
  });

  testWidgets('other failures and unreadable answers are one error', (tester) async {
    for (final answer in <Future<HostResponse> Function()>[
      () async => const HostResponse(500, null),
      () async => const HostResponse(200, 'oops'),
      () async => const HostResponse(403, '{"error":{"code":"plan_required"}}'),
      () async => throw const FormatException(),
    ]) {
      host = FakeHost()..answer = answer;
      await tester.pumpWidget(const SizedBox());
      await open(tester, host);
      expect(find.text("Couldn't load your cards"), findsOneWidget);
    }
  });

  testWidgets('401, 426 and feature_disabled are left to the host', (tester) async {
    for (final response in const [
      HostResponse(401, null),
      HostResponse(426, null),
      HostResponse(403, '{"error":{"code":"feature_disabled","feature":"collection"}}'),
    ]) {
      host = FakeHost()..answer = () async => response;
      await tester.pumpWidget(const SizedBox());
      await open(tester, host);
      expect(find.byType(Spinner), findsOneWidget);
      expect(find.text("Couldn't load your cards"), findsNothing);
      expect(find.text('Try again'), findsNothing);
    }
  });

  testWidgets('a failed reload keeps the cards and says so', (tester) async {
    screenReader(tester);
    await open(tester, host);
    host.answer = () async => throw HostNetworkException();
    await tester.tap(find.bySemanticsLabel('Reload'));
    await settle(tester);
    expect(find.text('Charizard'), findsOneWidget);
    expect(find.text("You're offline"), findsOneWidget);
    host.answer = () async => ok(3);
    await tester.tap(find.text('Try again'));
    await settle(tester);
    expect(find.text("You're offline"), findsNothing);
  });

  testWidgets('pulling down reloads once, and only when pulled far enough', (tester) async {
    await open(tester, host);
    await tester.drag(find.byType(ListView), const Offset(0, 60));
    await settle(tester);
    expect(host.requests, hasLength(1));
    await tester.drag(find.byType(ListView), const Offset(0, 400));
    await settle(tester);
    expect(host.requests, hasLength(2));
  });

  testWidgets('pulling down an empty collection reloads it', (tester) async {
    host.answer = () async => ok(0);
    await open(tester, host);
    await tester.drag(find.text('No cards yet'), const Offset(0, 400));
    await settle(tester);
    expect(host.requests, hasLength(2));
  });

  testWidgets('the reload button is there only for screen readers', (tester) async {
    await open(tester, host);
    expect(find.bySemanticsLabel('Reload'), findsNothing);
    screenReader(tester);
    await settle(tester);
    await tester.tap(find.bySemanticsLabel('Reload'));
    await settle(tester);
    expect(host.requests, hasLength(2));
  });

  testWidgets('the back button and title follow the platform', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    for (final platform in [TargetPlatform.android, TargetPlatform.iOS]) {
      final ios = platform == TargetPlatform.iOS;
      host = FakeHost();
      await tester.pumpWidget(const SizedBox());
      await open(tester, host, platform: platform);
      Glyph glyph(String label) => tester
          .widget<GlyphButton>(find.byWidgetPredicate((w) => w is GlyphButton && w.label == label))
          .glyph;
      final middle = tester.getSize(find.byType(CollectionApp)).width / 2;
      final title = find.text('My collection');
      if (ios) {
        expect(tester.getCenter(title).dx, closeTo(middle, 1));
      } else {
        // Ngay sau nút 48.
        expect(tester.getTopLeft(title).dx, 56);
        expect(tester.widget<Text>(title).textAlign, isNull);
      }
      expect(glyph('Back'), ios ? Glyph.chevron : Glyph.arrow);
      await tester.tap(find.text('Charizard'));
      await settle(tester);
      expect(glyph('Close card'), ios ? Glyph.chevron : Glyph.arrow);
    }
  });

  test('two columns on a phone, more when wide, one when very narrow or at large font', () {
    // Bề rộng đã trừ lề 16 hai bên.
    expect([288.0, 328.0, 398.0, 608.0].map((w) => tileColumns(w, 1)), [1, 2, 2, 4]);
    expect(tileColumns(328, 2), 1);
  });

  testWidgets('tiles in a row are as tall as each other', (tester) async {
    host.answer = () async => HostResponse(
      200,
      collectionJson(2).replaceFirst('Charizard', 'Charizard with a very long name that wraps over lines'),
    );
    await open(tester, host);
    double height(int id) => tester.getSize(find.byKey(ValueKey('card-$id'))).height;
    expect(height(99), height(100));
  });

  testWidgets('tiles keep their name and date inside, in one and more columns', (tester) async {
    const name = 'Gardevoir ex Special Illustration Rare, a very long name';
    addTearDown(tester.view.reset);
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    for (final (width, scale) in const [(320.0, 1.0), (390.0, 2.0), (390.0, 1.0), (840.0, 1.0)]) {
      for (final language in ['vi', 'en']) {
        // Đủ cao để mọi ô đều được dựng.
        tester.view.physicalSize = Size(width, 4000);
        tester.view.devicePixelRatio = 1;
        tester.platformDispatcher.textScaleFactorTestValue = scale;
        host = FakeHost(config: HostConfig(language: language))
          ..answer = () async => HostResponse(200, collectionJson(3).replaceFirst('Charizard', name));
        await tester.pumpWidget(const SizedBox());
        await open(tester, host);
        final date = language == 'vi' ? 'thg 1, 2027' : ', 2027';
        for (final id in [100, 99, 98]) {
          final at = '$id $language ${width}x$scale';
          final tile = find.byKey(ValueKey('card-$id'));
          final bounds = tester.getRect(tile);
          final texts = find.descendant(of: tile, matching: find.byType(Text));
          final found = tester.widgetList<Text>(texts).map((t) => t.data!).toList();
          expect(found.any((t) => t.contains(date)), isTrue, reason: 'date $at: $found');
          expect(found, contains(id == 100 ? name : names[100 - id]), reason: 'name $at');
          for (final element in texts.evaluate()) {
            final box = tester.getRect(find.byElementPredicate((e) => e == element));
            expect(bounds.contains(box.topLeft) && box.right <= bounds.right && box.bottom <= bounds.bottom, isTrue,
                reason: '$at: $box outside $bounds');
            expect(box.height, greaterThan(0), reason: at);
          }
        }
        expect(tester.takeException(), isNull);
      }
    }
  });

  testWidgets('the badge is hidden unless the host asks, and follows a config update', (tester) async {
    final badge = find.text('Flutter $libraryVersion');
    host = FakeHost();
    await open(tester, host);
    expect(badge, findsNothing);
    final tile = tester.getRect(find.byKey(const ValueKey('card-100')));
    host.onConfig!(const HostConfig(showBadge: true));
    await settle(tester);
    expect(badge, findsOneWidget);
    // Không đổi bố cục, trình đọc màn hình không thấy.
    expect(tester.getRect(find.byKey(const ValueKey('card-100'))), tile);
    expect(find.semantics.byLabel('Flutter $libraryVersion'), findsNothing);
    await tester.tap(find.text('Charizard'));
    await settle(tester);
    expect(badge, findsOneWidget);
    host.onConfig!(const HostConfig());
    await settle(tester);
    expect(badge, findsNothing);
  });

  testWidgets('the page is painted with the colours of the config and follows a new one', (tester) async {
    PageColors colors(int background, int text) => PageColors.tryParse({
      for (final role in const [
        'background', 'surface', 'inset', 'text', 'muted', 'outline',
        'accent', 'onAccent', 'container', 'onContainer', 'gold', 'error',
      ])
        role: 0x808080,
      'background': background,
      'text': text,
    })!;
    Color ground() => tester.widgetList<ColoredBox>(find.byType(ColoredBox)).first.color;

    host = FakeHost(config: HostConfig(colors: colors(0xF0E0D0, 0x101010)));
    await open(tester, host);
    expect(ground(), const Color(0xFFF0E0D0));
    host.onConfig!(HostConfig(colors: colors(0x102030, 0xEEEEEE)));
    await settle(tester);
    expect(ground(), const Color(0xFF102030));
    expect(PageTheme.of(tester.element(find.text('Charizard'))).text, const Color(0xFFEEEEEE));
  });

  testWidgets('a touch on the badge reaches the card under it', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    host = FakeHost(config: const HostConfig(showBadge: true));
    await open(tester, host);
    final centre = tester.getCenter(find.text('Flutter $libraryVersion'));
    final result = tester.hitTestOnBinding(centre);
    final badge = tester.renderObject(find.text('Flutter $libraryVersion'));
    expect(result.path.map((e) => e.target), isNot(contains(badge)));
    expect(result.path.map((e) => e.target), contains(tester.renderObject(find.byType(ListView))));
  });

  testWidgets('the badge leaves the main button free', (tester) async {
    addTearDown(tester.view.reset);
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    // (inset dưới, mép cử chỉ, nền tảng)
    const bottoms = [
      (34.0, 0.0, TargetPlatform.iOS),
      (24.0, 24.0, TargetPlatform.android),
      (48.0, 0.0, TargetPlatform.android),
      (0.0, 0.0, TargetPlatform.android),
    ];
    for (final (inset, edge, platform) in bottoms) {
      for (final width in [320.0, 390.0]) {
        for (final scale in [1.0, 2.0]) {
          final at = '$inset $platform ${width}x$scale';
          tester.view.physicalSize = Size(width, 844);
          tester.view.devicePixelRatio = 1;
          tester.view.viewPadding = FakeViewPadding(bottom: inset);
          tester.view.padding = FakeViewPadding(bottom: inset);
          tester.view.systemGestureInsets = FakeViewPadding(left: edge, right: edge, bottom: inset);
          tester.platformDispatcher.textScaleFactorTestValue = scale;

          Future<void> free(Finder button) async {
            final badge = find.ancestor(of: find.text('Flutter $libraryVersion'), matching: find.byType(Container));
            final mark = tester.getRect(badge.first);
            expect(mark.height, 16, reason: at);
            expect(mark.left >= 0 && mark.right <= width && mark.bottom <= 844, isTrue, reason: '$mark $at');
            final rect = tester.getRect(button);
            expect(mark.overlaps(rect), isFalse, reason: '$mark over $rect $at');
            if (inset >= 16 && !(platform == TargetPlatform.android && edge == 0)) {
              expect(mark.left, 32, reason: at);
              expect(844 - mark.center.dy, inset / 2, reason: at);
            } else {
              expect(mark.left, 4, reason: at);
              expect(844 - mark.bottom, inset, reason: at);
            }
          }

          Future<void> toEnd() async {
            for (var i = 0; i < 4; i++) {
              await tester.drag(find.byType(Scrollable).first, const Offset(0, -900), warnIfMissed: false);
              await settle(tester);
            }
          }

          // Lưới: màn lỗi có nút thử lại.
          host = FakeHost(config: const HostConfig(showBadge: true))..answer = () async => throw HostNetworkException();
          await tester.pumpWidget(const SizedBox());
          await open(tester, host, platform: platform);
          await free(find.byType(PokeButton));

          // Xem thẻ: nút lật.
          host = FakeHost(config: const HostConfig(showBadge: true));
          await tester.pumpWidget(const SizedBox());
          await open(tester, host, platform: platform);
          await tester.tap(find.text('Charizard'));
          await settle(tester);
          await tester.drag(find.byType(SingleChildScrollView).last, const Offset(0, -900), warnIfMissed: false);
          await settle(tester);
          await free(find.widgetWithText(PokeButton, 'Flip card'));
          if (scale == 1) await toEnd();
          expect(tester.takeException(), isNull, reason: at);
        }
      }
    }
  });

  test('the badge shows the version of pubspec.yaml', () {
    final pubspec = File('pubspec.yaml').readAsLinesSync();
    expect(pubspec, contains('version: $libraryVersion'));
  });

  testWidgets('a reload while loading sends nothing more', (tester) async {
    screenReader(tester);
    await open(tester, host);
    final response = Completer<HostResponse>();
    host.answer = () => response.future;
    await tester.tap(find.bySemanticsLabel('Reload'));
    await tester.tap(find.bySemanticsLabel('Reload'));
    await tester.pump();
    expect(host.requests, hasLength(2));
    response.complete(ok(3));
    await settle(tester);
  });

  testWidgets('coming back to the foreground reloads', (tester) async {
    await open(tester, host);
    for (final state in [
      AppLifecycleState.resumed,
      AppLifecycleState.inactive,
      AppLifecycleState.hidden,
      AppLifecycleState.paused,
      AppLifecycleState.hidden,
      AppLifecycleState.inactive,
      AppLifecycleState.resumed,
    ]) {
      tester.binding.handleAppLifecycleStateChanged(state);
    }
    await settle(tester);
    expect(host.requests, hasLength(2));
  });

  testWidgets('closing the page while loading ignores the late answer', (tester) async {
    final response = Completer<HostResponse>();
    host.answer = () => response.future;
    await open(tester, host);
    await tester.tap(find.bySemanticsLabel('Back'));
    expect(host.events.last, 'close');
    await tester.pumpWidget(const SizedBox());
    response.complete(ok(1));
    await tester.pump();
    expect(tester.takeException(), isNull);
  });

  testWidgets('a card opens, flips and closes by button or system back', (tester) async {
    await open(tester, host);
    await tester.tap(find.text('Charizard'));
    await settle(tester);
    expect(find.byType(CardScreen), findsOneWidget);
    expect(find.text('Redeemed Jan 20, 2027'), findsOneWidget);
    expect(find.text('Ultra rare'), findsWidgets);
    expect(find.byType(CardBack), findsNothing);
    await tester.tap(find.text('Flip card'));
    await settle(tester);
    expect(find.byType(CardBack), findsOneWidget);
    await tester.tap(find.byType(CardBack));
    await settle(tester);
    expect(find.byType(CardBack), findsNothing);
    await tester.tap(find.bySemanticsLabel('Close card'));
    await settle(tester);
    expect(find.byType(CardScreen), findsNothing);

    await tester.tap(find.text('Blastoise'));
    await settle(tester);
    host.onBack!();
    await settle(tester);
    expect(find.byType(CardScreen), findsNothing);
    // Back thừa không báo gì thêm.
    host.onBack!();
    expect(host.events.skip(1), ['canGoBack:true', 'canGoBack:false', 'canGoBack:true', 'canGoBack:false']);
  });

  testWidgets('with reduced motion the card flips at once, without shine', (tester) async {
    tester.platformDispatcher.accessibilityFeaturesTestValue = const FakeAccessibilityFeatures(reduceMotion: true);
    addTearDown(tester.platformDispatcher.clearAccessibilityFeaturesTestValue);
    await open(tester, host);
    await tester.tap(find.text('Charizard'));
    await tester.pump();
    expect(find.byType(ShaderMask), findsNothing);
    await tester.tap(find.text('Flip card'));
    await tester.pump();
    expect(find.byType(CardBack), findsOneWidget);
    expect(tester.hasRunningAnimations, isFalse);
  });

  testWidgets('a rare card shines once', (tester) async {
    await open(tester, host);
    await tester.tap(find.text('Charizard'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 500));
    expect(find.byType(ShaderMask), findsOneWidget);
    await settle(tester);
    expect(find.byType(ShaderMask), findsNothing);
  });

  testWidgets('the screen reader hears each card as one button and not the grid behind a card', (tester) async {
    final semantics = tester.ensureSemantics();
    await open(tester, host);
    const label = 'Charizard, Ultra rare, Redeemed Jan 20, 2027';
    expect(
      tester.getSemantics(find.bySemanticsLabel(label)),
      isSemantics(isButton: true, hasTapAction: true, label: label),
    );
    await tester.tap(find.text('Charizard'));
    await settle(tester);
    expect(find.semantics.byLabel(label), findsNothing);
    expect(find.semantics.byLabel('Back'), findsNothing);
    expect(find.semantics.byLabel('Close card'), findsOne);
    expect(find.semantics.byLabel('Charizard, Ultra rare'), findsOne);
    semantics.dispose();
  });

  testWidgets('language follows the host, also while open', (tester) async {
    host = FakeHost(config: const HostConfig(language: 'vi'));
    await open(tester, host);
    expect(find.text('Bộ sưu tập'), findsOneWidget);
    expect(find.text('20 thg 1, 2027'), findsOneWidget);
    host.onConfig!(const HostConfig(language: 'en'));
    await settle(tester);
    expect(find.text('My collection'), findsOneWidget);
    expect(host.requests, hasLength(1));
  });

  testWidgets('narrow screens and large text fit, with fewer columns', (tester) async {
    tester.view.physicalSize = const Size(320, 640);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    await open(tester, host);
    double left(String name) => tester.getTopLeft(find.text(name)).dx;
    // 320 là rất hẹp: một cột.
    expect(left('Blastoise'), left('Charizard'));

    tester.platformDispatcher.textScaleFactorTestValue = 2;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    await settle(tester);
    expect(left('Charizard'), isNot(lessThan(0)));
    await tester.scrollUntilVisible(find.text('Blastoise'), 200, scrollable: find.byType(Scrollable).first);
    await settle(tester);
    await tester.tap(find.text('Blastoise'));
    await settle(tester);
    expect(find.byType(CardScreen), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('every state fits with large text on a narrow screen', (tester) async {
    tester.view.physicalSize = const Size(320, 480);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    tester.platformDispatcher.textScaleFactorTestValue = 3;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    for (final answer in <Future<HostResponse> Function()>[
      () async => ok(0),
      () async => throw HostNetworkException(),
      () async => const HostResponse(500, null),
    ]) {
      host = FakeHost(config: const HostConfig(language: 'vi'))..answer = answer;
      await tester.pumpWidget(const SizedBox());
      await open(tester, host);
      expect(tester.takeException(), isNull);
    }
  });
}
