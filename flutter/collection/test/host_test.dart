import 'dart:math' as math;

import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/host.dart';
import 'package:pokepoke_collection/src/theme/fallback_colors.dart';
import 'package:pokepoke_collection/src/theme/page_colors.dart';

const colorMap = {
  'background': 0x101010,
  'surface': 0x101011,
  'inset': 0x101012,
  'text': 0x101013,
  'muted': 0x101014,
  'outline': 0x101015,
  'accent': 0x101016,
  'onAccent': 0x101017,
  'container': 0x101018,
  'onContainer': 0x101019,
  'gold': 0x10101A,
  'error': 0x10101B,
};

List<Color> roles(PageColors c) => [
  c.background,
  c.surface,
  c.inset,
  c.text,
  c.muted,
  c.outline,
  c.accent,
  c.onAccent,
  c.container,
  c.onContainer,
  c.gold,
  c.error,
];

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  const channel = MethodChannel(channelName);
  const codec = StandardMethodCodec();
  final messenger = TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
  final calls = <MethodCall>[];
  Object? Function(MethodCall) native = (_) => null;

  setUp(() {
    calls.clear();
    messenger.setMockMethodCallHandler(channel, (call) async {
      calls.add(call);
      return native(call);
    });
  });
  tearDown(() => messenger.setMockMethodCallHandler(channel, null));

  Future<void> fromNative(String method, [Object? arguments]) => messenger.handlePlatformMessage(
    channelName,
    codec.encodeMethodCall(MethodCall(method, arguments)),
    (_) {},
  );

  test('the channel name carries the protocol version', () {
    expect(channelName, 'com.khangtm.pokepoke/collection/v2');
  });

  test('ready reads the config and listens for back and config', () async {
    native = (_) => {'language': 'vi', 'darkTheme': true, 'colors': colorMap, 'startPath': 'collection'};
    final configs = <HostConfig>[];
    var backs = 0;
    final config = await ChannelHost().ready(onConfig: configs.add, onBack: () => backs++);
    expect((config.language, config.darkTheme), ('vi', true));
    expect(roles(config.colors), [for (final rgb in colorMap.values) Color(0xFF000000 | rgb)]);
    await fromNative('back');
    await fromNative('config', {'language': 'en', 'darkTheme': false});
    expect(backs, 1);
    expect(configs.single.language, 'en');
    // Không có màu: bộ dự phòng.
    expect(configs.single.colors, same(fallbackLight));
  });

  test('a malformed or missing config falls back to defaults', () async {
    for (final answer in <Object? Function(MethodCall)>[
      (_) => 'nope',
      (_) => {'language': 3, 'darkTheme': 'yes', 'colors': 1, 'startPath': false},
      (_) => throw PlatformException(code: 'failure'),
    ]) {
      native = answer;
      final config = await ChannelHost().ready(onConfig: (_) {}, onBack: () {});
      expect((config.language, config.darkTheme, config.startPath), ('en', false, 'collection'));
      expect(config.colors, same(fallbackLight));
    }
  });

  test('the badge is off unless the host sends true', () async {
    for (final (value, expected) in <(Object?, bool)>[(true, true), (false, false), (null, false), ('true', false), (1, false)]) {
      native = (_) => {'language': 'en', 'showBadge': value};
      final config = await ChannelHost().ready(onConfig: (_) {}, onBack: () {});
      expect(config.showBadge, expected, reason: '$value');
    }
    native = (_) => {'language': 'en'};
    expect((await ChannelHost().ready(onConfig: (_) {}, onBack: () {})).showBadge, isFalse);
  });

  test('every colour role of the host reaches the page, opaque', () async {
    native = (_) => {'colors': {...colorMap, 'accent': 0x7F123456}};
    final config = await ChannelHost().ready(onConfig: (_) {}, onBack: () {});
    expect(config.colors.accent, const Color(0xFF123456));
    expect(config.colors.gold, Color(0xFF000000 | colorMap['gold']!));
  });

  test('one missing or malformed role falls back to the whole neutral set for the theme', () async {
    for (final dark in [false, true]) {
      for (final role in colorMap.keys) {
        for (final colors in [
          {...colorMap}..remove(role),
          {...colorMap, role: '#FF0000'},
        ]) {
          native = (_) => {'darkTheme': dark, 'colors': colors};
          final config = await ChannelHost().ready(onConfig: (_) {}, onBack: () {});
          expect(config.colors, same(dark ? fallbackDark : fallbackLight), reason: '$role $colors');
        }
      }
    }
  });

  test('the fallback colours are readable', () {
    double contrast(Color front, Color back) {
      final a = front.computeLuminance(), b = back.computeLuminance();
      return (math.max(a, b) + 0.05) / (math.min(a, b) + 0.05);
    }

    for (final c in [fallbackLight, fallbackDark]) {
      for (final ground in [c.background, c.surface, c.inset]) {
        expect(contrast(c.text, ground), greaterThanOrEqualTo(4.5));
        expect(contrast(c.muted, ground), greaterThanOrEqualTo(4.5));
        expect(contrast(c.gold, ground), greaterThanOrEqualTo(3));
      }
      expect(contrast(c.accent, c.surface), greaterThanOrEqualTo(4.5));
      expect(contrast(c.onAccent, c.accent), greaterThanOrEqualTo(4.5));
      expect(contrast(c.onContainer, c.container), greaterThanOrEqualTo(4.5));
      expect(contrast(c.error, c.surface), greaterThanOrEqualTo(4.5));
    }
  });

  test('send passes the request and returns status and body', () async {
    native = (_) => {'status': 404, 'body': null};
    final response = await ChannelHost().send('GET', 'v1/me/rewards', null);
    expect((response.status, response.body), (404, null));
    expect(calls.single.arguments, {'method': 'GET', 'path': 'v1/me/rewards', 'body': null});
  });

  test('a network error is told apart from other errors', () async {
    native = (_) => throw PlatformException(code: 'network');
    await expectLater(ChannelHost().send('GET', 'p', null), throwsA(isA<HostNetworkException>()));
    native = (_) => throw PlatformException(code: 'failure');
    await expectLater(ChannelHost().send('GET', 'p', null), throwsA(isA<PlatformException>()));
  });

  test('a malformed answer is an error', () async {
    for (final answer in [null, 'ok', <String, Object?>{}, {'status': '200'}, {'status': 200, 'body': 5}]) {
      native = (_) => answer;
      await expectLater(ChannelHost().send('GET', 'p', null), throwsFormatException, reason: '$answer');
    }
  });

  test('one way messages never throw', () async {
    native = (_) => throw PlatformException(code: 'failure');
    ChannelHost()
      ..close()
      ..screenViewed('collection')
      ..canGoBack(true);
    await pumpEventQueue();
    expect(calls.map((c) => c.method), ['close', 'screenViewed', 'canGoBack']);
    expect(calls.last.arguments, {'value': true});
  });
}
