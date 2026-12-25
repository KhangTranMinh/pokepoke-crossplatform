import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/models.dart';
import 'package:pokepoke_collection/src/strings.dart';

void main() {
  test('parses cards in server order and ignores unknown fields', () {
    final cards = parseCollection('''
      {"items":[
        {"reward":{"id":9,"name":"Mew","rarity":"ultra_rare","imageUrl":"https://x/a.png","available":false,"new":1},
         "redeemedAt":"2027-01-10T08:05:00Z","extra":{}},
        {"reward":{"id":7,"name":"Eevee","rarity":"mythic","imageUrl":""},"redeemedAt":"yesterday"}
      ],"next":null}''')!;
    expect(cards.map((c) => c.id), [9, 7]);
    expect(cards[0].rarity, Rarity.ultraRare);
    expect(cards[0].redeemedAt, DateTime.utc(2027, 1, 10, 8, 5));
    expect(cards[1].rarity, Rarity.common);
    expect(cards[1].imageUrl, isNull);
    expect(cards[1].redeemedAt, isNull);
  });

  test('a broken item is dropped, not the list', () {
    final cards = parseCollection(
      '{"items":[1,null,{},{"reward":{"name":"no id"}},{"reward":{"id":"3"}},{"reward":{"id":3,"name":4}}]}',
    )!;
    expect(cards.single.id, 3);
    expect(cards.single.name, '');
  });

  test('an unreadable body is null', () {
    for (final body in [null, '', 'oops', '[]', '{}', '{"items":{}}']) {
      expect(parseCollection(body), isNull, reason: '$body');
    }
  });

  test('reads the error code', () {
    expect(parseErrorCode('{"error":{"code":"feature_disabled"}}'), 'feature_disabled');
    expect(parseErrorCode('{"error":"x"}'), isNull);
    expect(parseErrorCode('<html>'), isNull);
    expect(parseErrorCode(null), isNull);
  });

  test('formats dates and counts in the language of the host', () {
    final date = DateTime(2027, 1, 10, 12);
    expect(Strings('en').date(date), 'Jan 10, 2027');
    expect(Strings('vi').date(date), '10 thg 1, 2027');
    expect(Strings('fr').date(DateTime(2027, 12, 1)), 'Dec 1, 2027');
    expect(Strings('en').redeemed(date), 'Redeemed Jan 10, 2027');
    expect(Strings('vi').redeemed(date), 'Đổi ngày 10 thg 1, 2027');
    expect(Strings('en').count(1), '1 card');
    expect(Strings('en').count(2), '2 cards');
    expect(Strings('vi').count(2), '2 thẻ');
  });
}
