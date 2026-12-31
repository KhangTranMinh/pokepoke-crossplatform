import 'dart:convert';

// docs backend. Đọc dễ dãi: field lạ bỏ qua, độ hiếm lạ coi là thường, món thiếu id bị bỏ.

enum Rarity { common, rare, ultraRare }

class OwnedCard {
  const OwnedCard({
    required this.id,
    required this.name,
    required this.rarity,
    required this.imageUrl,
    required this.redeemedAt,
  });

  final int id;
  final String name;
  final Rarity rarity;
  final String? imageUrl;
  final DateTime? redeemedAt;
}

/// Theo thứ tự server trả (mới nhất trước). `null`: body không đọc được.
List<OwnedCard>? parseCollection(String? body) {
  if (body == null) return null;
  final Object? json;
  try {
    json = jsonDecode(body);
  } on FormatException {
    return null;
  }
  if (json case {'items': final List<Object?> items}) {
    return [for (final item in items) ?_parseCard(item)];
  }
  return null;
}

/// `error.code` của docs backend.
String? parseErrorCode(String? body) {
  if (body == null) return null;
  try {
    if (jsonDecode(body) case {'error': {'code': final String code}}) {
      return code;
    }
  } on FormatException {
    return null;
  }
  return null;
}

OwnedCard? _parseCard(Object? item) {
  if (item is! Map) return null;
  final reward = item['reward'];
  if (reward is! Map) return null;
  final id = reward['id'];
  if (id is! int) return null;
  final name = reward['name'];
  final imageUrl = reward['imageUrl'];
  final redeemedAt = item['redeemedAt'];
  return OwnedCard(
    id: id,
    name: name is String ? name : '',
    rarity: switch (reward['rarity']) {
      'rare' => Rarity.rare,
      'ultra_rare' => Rarity.ultraRare,
      _ => Rarity.common,
    },
    imageUrl: imageUrl is String && imageUrl.isNotEmpty ? imageUrl : null,
    redeemedAt: redeemedAt is String ? DateTime.tryParse(redeemedAt) : null,
  );
}
