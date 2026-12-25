import 'package:flutter/foundation.dart';

import 'host.dart';
import 'models.dart';

const collectionPath = 'v1/me/rewards';

enum LoadError { offline, failed }

class CollectionStore extends ChangeNotifier {
  CollectionStore(this._host);

  final Host _host;

  /// `null` tới khi tải được lần đầu.
  List<OwnedCard>? cards;

  /// Lỗi của lần tải gần nhất.
  LoadError? error;

  bool get loading => _inFlight != null;

  Future<void>? _inFlight;
  bool _disposed = false;

  /// Đang tải thì trả về đúng lần đó, không gửi thêm.
  Future<void> load() {
    final running = _inFlight;
    if (running != null) return running;
    final next = _load();
    _inFlight = next;
    _notify();
    return next.whenComplete(() {
      _inFlight = null;
      _notify();
    });
  }

  Future<void> _load() async {
    error = null;
    final HostResponse response;
    try {
      response = await _host.send('GET', collectionPath, null);
    } on HostNetworkException {
      error = LoadError.offline;
      return;
    } catch (_) {
      error = LoadError.failed;
      return;
    }
    if (_handledByHost(response)) return;
    final parsed = response.status == 200 ? parseCollection(response.body) : null;
    if (parsed == null) {
      error = LoadError.failed;
    } else {
      cards = parsed;
    }
  }

  // App chính đóng trang hoặc che nó đi: không hiện lỗi.
  bool _handledByHost(HostResponse response) =>
      response.status == 401 ||
      response.status == 426 ||
      (response.status == 403 && parseErrorCode(response.body) == 'feature_disabled');

  void _notify() {
    if (!_disposed) notifyListeners();
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}
