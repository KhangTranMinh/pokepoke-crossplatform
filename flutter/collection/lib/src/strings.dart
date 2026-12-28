import 'models.dart';

// Ngôn ngữ do app chính quyết định, không theo máy.

class Strings {
  const Strings._(this._vi);

  factory Strings(String language) => Strings._(language == 'vi');

  final bool _vi;

  String get title => _vi ? 'Bộ sưu tập' : 'My collection';
  String get back => _vi ? 'Quay lại' : 'Back';
  String get reload => _vi ? 'Tải lại' : 'Reload';
  String get retry => _vi ? 'Thử lại' : 'Try again';
  String get loading => _vi ? 'Đang tải' : 'Loading';
  String get emptyTitle => _vi ? 'Chưa có thẻ nào' : 'No cards yet';
  String get emptyBody =>
      _vi ? 'Thẻ bạn đổi ở Kho quà sẽ nằm ở đây.' : 'Cards you redeem in Rewards show up here.';
  String get offline => _vi ? 'Không có mạng' : "You're offline";
  String get offlineBody =>
      _vi ? 'Kiểm tra kết nối rồi thử lại.' : 'Check your connection and try again.';
  String get failed => _vi ? 'Không tải được' : "Couldn't load your cards";
  String get failedBody => _vi ? 'Thử lại sau giây lát.' : 'Please try again in a moment.';
  String get flip => _vi ? 'Lật thẻ' : 'Flip card';
  String get cardBack => _vi ? 'Mặt sau của thẻ' : 'Back of the card';
  String get closeCard => _vi ? 'Đóng thẻ' : 'Close card';

  String count(int n) => _vi ? '$n thẻ' : (n == 1 ? '1 card' : '$n cards');

  String rarity(Rarity rarity) => switch (rarity) {
    Rarity.common => _vi ? 'Thường' : 'Common',
    Rarity.rare => _vi ? 'Hiếm' : 'Rare',
    Rarity.ultraRare => _vi ? 'Siêu hiếm' : 'Ultra rare',
  };

  /// Theo múi giờ của máy: "Jan 10, 2027" / "10 thg 1, 2027".
  String date(DateTime value) {
    final local = value.toLocal();
    if (_vi) return '${local.day} thg ${local.month}, ${local.year}';
    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
    return '${months[local.month - 1]} ${local.day}, ${local.year}';
  }

  String redeemed(DateTime value) =>
      _vi ? 'Đổi ngày ${date(value)}' : 'Redeemed ${date(value)}';
}
