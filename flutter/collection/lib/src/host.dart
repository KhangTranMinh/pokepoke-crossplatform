import 'package:flutter/services.dart';

import 'theme/fallback_colors.dart';
import 'theme/page_colors.dart';

// Hợp đồng với app chính: docs/host-api.md, mục "Trang Flutter". Đổi ở đó trước, rồi mới sửa
// file này và hai lớp bọc trong host/.

const channelName = 'com.khangtm.pokepoke/collection/v2';

class HostResponse {
  const HostResponse(this.status, this.body);

  final int status;
  final String? body;
}

/// Không có mạng. Mọi lỗi khác của [Host.send] là lỗi chung.
class HostNetworkException implements Exception {}

class HostConfig {
  const HostConfig({
    this.language = 'en',
    this.darkTheme = false,
    this.colors = fallbackLight,
    this.startPath = 'collection',
    this.showBadge = false,
  });

  /// Sai kiểu hay thiếu thì lấy mặc định.
  factory HostConfig.from(Object? value) {
    final map = value is Map ? value : const {};
    final language = map['language'];
    final darkTheme = map['darkTheme'] == true;
    final startPath = map['startPath'];
    return HostConfig(
      language: language == 'vi' ? 'vi' : 'en',
      darkTheme: darkTheme,
      colors: PageColors.tryParse(map['colors']) ?? (darkTheme ? fallbackDark : fallbackLight),
      startPath: startPath is String ? startPath : 'collection',
      showBadge: map['showBadge'] == true,
    );
  }

  final String language;
  final bool darkTheme;
  final PageColors colors;
  final String startPath;

  /// Vẽ nhãn công nghệ cho người test; app chính tắt ở prod.
  final bool showBadge;
}

/// Những gì trang cần ở app chính.
abstract class Host {
  /// Gọi một lần khi mở trang; [onConfig] và [onBack] là việc app chính báo về sau đó.
  Future<HostConfig> ready({
    required void Function(HostConfig config) onConfig,
    required VoidCallback onBack,
  });

  Future<HostResponse> send(String method, String path, String? body);

  void close();

  void screenViewed(String screen);

  /// Đang xem một thẻ: back hệ thống phải đóng thẻ trước.
  void canGoBack(bool value);
}

class ChannelHost implements Host {
  ChannelHost([this._channel = const MethodChannel(channelName)]);

  final MethodChannel _channel;

  @override
  Future<HostConfig> ready({
    required void Function(HostConfig config) onConfig,
    required VoidCallback onBack,
  }) async {
    _channel.setMethodCallHandler((call) async {
      switch (call.method) {
        case 'back':
          onBack();
        case 'config':
          onConfig(HostConfig.from(call.arguments));
        default:
          throw MissingPluginException();
      }
    });
    try {
      return HostConfig.from(await _channel.invokeMethod<Object?>('ready'));
    } on Exception {
      return const HostConfig();
    }
  }

  @override
  Future<HostResponse> send(String method, String path, String? body) async {
    final Object? answer;
    try {
      answer = await _channel.invokeMethod<Object?>('send', {
        'method': method,
        'path': path,
        'body': body,
      });
    } on PlatformException catch (e) {
      if (e.code == 'network') throw HostNetworkException();
      rethrow;
    }
    if (answer case {'status': final int status}) {
      final responseBody = answer['body'];
      if (responseBody is String?) return HostResponse(status, responseBody);
    }
    throw const FormatException('Malformed send answer');
  }

  @override
  void close() => _notify('close');

  @override
  void screenViewed(String screen) => _notify('screenViewed', {'screen': screen});

  @override
  void canGoBack(bool value) => _notify('canGoBack', {'value': value});

  void _notify(String method, [Object? arguments]) {
    // Báo một chiều: app chính không trả lời được thì trang cũng không làm gì hơn.
    _channel.invokeMethod<void>(method, arguments).catchError((Object _) {});
  }
}
