import 'dart:async';

import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/detail.dart';
import 'package:pokepoke_collection/src/host.dart';
import 'package:pokepoke_collection/src/page.dart';
import 'package:pokepoke_collection/src/widgets.dart';

import 'fakes.dart';

Future<void> open(WidgetTester tester, FakeHost host) async {
  await tester.pumpWidget(CollectionApp(host: host, imageProvider: PendingImage.new));
  await tester.pump();
  await tester.pump();
}

/// Đợi hết hiệu ứng. Không dùng pumpAndSettle: vòng xoay chạy mãi.
Future<void> settle(WidgetTester tester) async {
  for (var i = 0; i < 20; i++) {
    await tester.pump(const Duration(milliseconds: 100));
  }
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

  testWidgets('a reload while loading sends nothing more', (tester) async {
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
    await tester.tap(find.bySemanticsLabel('Close'));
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
    expect(find.byType(CardDetail), findsOneWidget);
    expect(find.text('Ultra rare · Redeemed Jan 20, 2027'), findsOneWidget);
    expect(find.byType(CardBack), findsNothing);
    await tester.tap(find.text('Flip card'));
    await settle(tester);
    expect(find.byType(CardBack), findsOneWidget);
    await tester.tap(find.byType(CardBack));
    await settle(tester);
    expect(find.byType(CardBack), findsNothing);
    await tester.tap(find.bySemanticsLabel('Close card'));
    await settle(tester);
    expect(find.byType(CardDetail), findsNothing);

    await tester.tap(find.text('Blastoise'));
    await settle(tester);
    host.onBack!();
    await settle(tester);
    expect(find.byType(CardDetail), findsNothing);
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
    expect(find.semantics.byLabel('Close'), findsNothing);
    expect(find.semantics.byLabel('Close card'), findsOne);
    semantics.dispose();
  });

  testWidgets('language and theme follow the host, also while open', (tester) async {
    host = FakeHost(config: const HostConfig(language: 'vi', darkTheme: true));
    await open(tester, host);
    expect(find.text('Bộ sưu tập'), findsOneWidget);
    expect(find.text('20 thg 1, 2027'), findsOneWidget);
    Color background() =>
        tester.widgetList<ColoredBox>(find.byType(ColoredBox)).first.color;
    final dark = background();
    host.onConfig!(const HostConfig(language: 'en'));
    await settle(tester);
    expect(find.text('My collection'), findsOneWidget);
    expect(background(), isNot(dark));
    expect(host.requests, hasLength(1));
  });

  testWidgets('narrow screens and large text fit, with fewer columns', (tester) async {
    tester.view.physicalSize = const Size(320, 640);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    await open(tester, host);
    double left(String name) => tester.getTopLeft(find.text(name)).dx;
    expect(left('Blastoise'), greaterThan(left('Charizard')));

    tester.platformDispatcher.textScaleFactorTestValue = 2;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    await settle(tester);
    expect(left('Charizard'), isNot(lessThan(0)));
    await tester.scrollUntilVisible(find.text('Blastoise'), 200, scrollable: find.byType(Scrollable).first);
    await settle(tester);
    await tester.tap(find.text('Blastoise'));
    await settle(tester);
    expect(find.byType(CardDetail), findsOneWidget);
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
