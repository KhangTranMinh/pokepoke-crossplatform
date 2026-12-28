import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/host.dart';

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
    expect(channelName, 'com.khangtm.pokepoke/collection/v1');
  });

  test('ready reads the config and listens for back and config', () async {
    native = (_) => {'language': 'vi', 'darkTheme': true, 'themeId': 'fire', 'startPath': 'collection'};
    final configs = <HostConfig>[];
    var backs = 0;
    final config = await ChannelHost().ready(onConfig: configs.add, onBack: () => backs++);
    expect((config.language, config.darkTheme, config.themeId), ('vi', true, 'fire'));
    await fromNative('back');
    await fromNative('config', {'language': 'en', 'darkTheme': false});
    expect(backs, 1);
    expect((configs.single.language, configs.single.themeId), ('en', null));
  });

  test('a malformed or missing config falls back to defaults', () async {
    for (final answer in <Object? Function(MethodCall)>[
      (_) => 'nope',
      (_) => {'language': 3, 'darkTheme': 'yes', 'themeId': 1, 'startPath': false},
      (_) => throw PlatformException(code: 'failure'),
    ]) {
      native = answer;
      final config = await ChannelHost().ready(onConfig: (_) {}, onBack: () {});
      expect((config.language, config.darkTheme, config.themeId, config.startPath), ('en', false, null, 'collection'));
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
