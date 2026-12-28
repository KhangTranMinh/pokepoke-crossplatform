import 'dart:math' as math;

import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:pokepoke_collection/src/theme/page_colors.dart';
import 'package:pokepoke_collection/src/theme/page_palette.dart';

// background surface inset text muted outline accent onAccent container onContainer gold error.
// Bảng này giống hệt test của bản CMP (RewardsColorsTest.kt): sửa thì sửa cả hai.
const table = [
  'fire light FDF8F7 FFFFFF FAEFEB 2D2121 5B4845 EFCBBF B3421A FFFFFF FFE3D7 3A1204 A87200 BA1A1A',
  'water light F7FAFC FFFFFF ECF2F7 1E242D 424D59 C0D5E5 0B6B9E FFFFFF D3ECFA 001E30 A87200 BA1A1A',
  'grass light F7FAF7 FFFFFF EDF2EC 1F2422 444E47 C3D6C3 2E7031 FFFFFF D6F0D6 06210A A87200 BA1A1A',
  'electric light FAF9F6 FFFFFF F3F0EA 262220 4F4A43 D9CFBC 7A5900 FFFFFF FFEDB3 251A00 A87200 BA1A1A',
  'psychic light FDF8FA FFFFFF F9EEF2 2C1F28 594550 EBC6D4 A8326E FFFFFF FFE0ED 3B0520 A87200 BA1A1A',
  'dragon light F8F8FC FFFFFF EEEFF9 21212E 46475B C7CAE9 4B46A8 FFFFFF E6E4FF 100C4A A87200 BA1A1A',
  'default light FFF8F6 FFFFFF FCEAE5 231917 53433F D8C2BC B8401F FFFFFF FFDBD1 3B0900 A87200 BA1A1A',
  'fire dark 181516 221B1B 2A201E E9DAD9 D5BEBA 48322C FF9B73 101216 5C2109 FFE3D7 FFC72C FFB4AB',
  'water dark 141619 191E22 1C242A D7DFE8 B8C7D3 293C47 6CC7F5 101216 003A59 D3ECFA FFC72C FFB4AB',
  'grass dark 151617 1A1F1C 1E2520 DAE1DB BCC9BE 2E3E30 86D489 101216 17421A D6F0D6 FFC72C FFB4AB',
  'electric dark 171616 201E19 28241C E6E0D6 D1C7B5 463C26 F6C945 101216 473500 FFEDB3 FFC72C FFB4AB',
  'psychic dark 171518 211A1F 291F25 E7D9E2 D3BCC8 46303C F590C1 101216 5E1A3D FFE0ED FFC72C FFB4AB',
  'dragon dark 15151A 1C1C23 21212B DDDCEA C3C1D5 36354A B0ABFF 101216 2C2870 E6E4FF FFC72C FFB4AB',
  'default dark 1A110F 271D1B 322825 F1DFDA D8C2BC 53433F FFB5A0 5F1500 8F2A0B FFDBD1 FFC72C FFB4AB',
];

const themes = ['default', 'fire', 'water', 'grass', 'electric', 'psychic', 'dragon'];

List<Color> all(PageColors c) => [
  c.background, c.surface, c.inset, c.text, c.muted, c.outline,
  c.accent, c.onAccent, c.container, c.onContainer, c.gold, c.error,
];

String hex(Color color) => color.toARGB32().toRadixString(16).toUpperCase().substring(2);

double contrast(Color front, Color back) {
  final a = front.computeLuminance(), b = back.computeLuminance();
  return (math.max(a, b) + 0.05) / (math.min(a, b) + 0.05);
}

void main() {
  test('every theme has the colours of the host app', () {
    final actual = [
      for (final dark in [false, true])
        for (final theme in themes)
          '$theme ${dark ? 'dark' : 'light'} ${all(pageColors(dark: dark, themeId: theme)).map(hex).join(' ')}',
    ];
    expect(actual..sort(), [...table]..sort());
  });

  test('no or unknown theme id is the default', () {
    for (final dark in [false, true]) {
      expect(pageColors(dark: dark), same(pageColors(dark: dark, themeId: 'default')));
      expect(pageColors(dark: dark, themeId: 'ghost'), same(pageColors(dark: dark)));
    }
  });

  test('text has enough contrast and so do icons in every theme', () {
    for (final dark in [false, true]) {
      for (final theme in themes) {
        final c = pageColors(dark: dark, themeId: theme);
        void check(double minimum, Color front, Color back, String what) =>
            expect(contrast(front, back), greaterThanOrEqualTo(minimum), reason: '$what $theme dark=$dark');
        for (final ground in [c.background, c.surface, c.inset]) {
          check(4.5, c.text, ground, 'text');
          check(4.5, c.muted, ground, 'muted');
          check(3, c.gold, ground, 'gold');
        }
        check(4.5, c.error, c.background, 'error');
        check(4.5, c.error, c.surface, 'error');
        check(4.5, c.accent, c.surface, 'accent');
        check(4.5, c.onAccent, c.accent, 'onAccent');
        check(4.5, c.onContainer, c.container, 'onContainer');
      }
    }
  });
}
