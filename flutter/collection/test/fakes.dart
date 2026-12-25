import 'dart:async';
import 'dart:convert';

import 'package:flutter/painting.dart';
import 'package:flutter/widgets.dart';
import 'package:pokepoke_collection/src/host.dart';

class FakeHost implements Host {
  FakeHost({this.config = const HostConfig()});

  final HostConfig config;

  /// Trả lời của lần `send` kế tiếp.
  Future<HostResponse> Function() answer = () async => HostResponse(200, collectionJson(3));

  final requests = <String>[];
  final events = <String>[];
  void Function(HostConfig)? onConfig;
  VoidCallback? onBack;

  @override
  Future<HostConfig> ready({
    required void Function(HostConfig config) onConfig,
    required VoidCallback onBack,
  }) async {
    this.onConfig = onConfig;
    this.onBack = onBack;
    return config;
  }

  @override
  Future<HostResponse> send(String method, String path, String? body) {
    requests.add('$method $path');
    return answer();
  }

  @override
  void close() => events.add('close');

  @override
  void screenViewed(String screen) => events.add('viewed:$screen');

  @override
  void canGoBack(bool value) => events.add('canGoBack:$value');
}

const names = ['Charizard', 'Blastoise', 'Venusaur', 'Pikachu', 'Mewtwo', 'Snorlax'];

/// `count` thẻ, mới nhất trước; thẻ đầu siêu hiếm.
String collectionJson(int count) => jsonEncode({
  'items': [
    for (var i = 0; i < count; i++)
      {
        'reward': {
          'id': 100 - i,
          'name': names[i % names.length],
          'rarity': ['ultra_rare', 'rare', 'common'][i % 3],
          'imageUrl': 'https://example.test/$i.png',
          'price': 500,
          'available': i != 1,
        },
        'redeemedAt': DateTime(2027, 1, 20 - i % 19, 12).toUtc().toIso8601String(),
      },
  ],
});

/// Ảnh không bao giờ tải xong: ô giữ chỗ.
class PendingImage extends ImageProvider<PendingImage> {
  const PendingImage(this.url);

  final String url;

  @override
  Future<PendingImage> obtainKey(ImageConfiguration configuration) => Completer<PendingImage>().future;
}
