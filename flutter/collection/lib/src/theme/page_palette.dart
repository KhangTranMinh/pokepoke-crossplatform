import 'package:flutter/widgets.dart';

import 'page_colors.dart';

// Đúng bảng màu của app chính (ui/designsystem: Color.kt, PokeColorScheme.kt), đã tính sẵn cho từng theme.
// Bản CMP (theme/RewardsPalette.kt) phải giống hệt; test ở cả hai bên ghim giá trị.

/// `themeId` (api.md §20) sáng / tối; `null` hoặc lạ → mặc định.
PageColors pageColors({required bool dark, String? themeId}) => switch (themeId) {
  'fire' => dark ? _fireDark : _fireLight,
  'water' => dark ? _waterDark : _waterLight,
  'grass' => dark ? _grassDark : _grassLight,
  'electric' => dark ? _electricDark : _electricLight,
  'psychic' => dark ? _psychicDark : _psychicLight,
  'dragon' => dark ? _dragonDark : _dragonLight,
  _ => dark ? _standardDark : _standardLight,
};

const _fireLight = PageColors(
  background: Color(0xFFFDF8F7),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFFAEFEB),
  text: Color(0xFF2D2121),
  muted: Color(0xFF5B4845),
  outline: Color(0xFFEFCBBF),
  accent: Color(0xFFB3421A),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFFFE3D7),
  onContainer: Color(0xFF3A1204),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _waterLight = PageColors(
  background: Color(0xFFF7FAFC),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFECF2F7),
  text: Color(0xFF1E242D),
  muted: Color(0xFF424D59),
  outline: Color(0xFFC0D5E5),
  accent: Color(0xFF0B6B9E),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFD3ECFA),
  onContainer: Color(0xFF001E30),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _grassLight = PageColors(
  background: Color(0xFFF7FAF7),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFEDF2EC),
  text: Color(0xFF1F2422),
  muted: Color(0xFF444E47),
  outline: Color(0xFFC3D6C3),
  accent: Color(0xFF2E7031),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFD6F0D6),
  onContainer: Color(0xFF06210A),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _electricLight = PageColors(
  background: Color(0xFFFAF9F6),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFF3F0EA),
  text: Color(0xFF262220),
  muted: Color(0xFF4F4A43),
  outline: Color(0xFFD9CFBC),
  accent: Color(0xFF7A5900),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFFFEDB3),
  onContainer: Color(0xFF251A00),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _psychicLight = PageColors(
  background: Color(0xFFFDF8FA),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFF9EEF2),
  text: Color(0xFF2C1F28),
  muted: Color(0xFF594550),
  outline: Color(0xFFEBC6D4),
  accent: Color(0xFFA8326E),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFFFE0ED),
  onContainer: Color(0xFF3B0520),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _dragonLight = PageColors(
  background: Color(0xFFF8F8FC),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFEEEFF9),
  text: Color(0xFF21212E),
  muted: Color(0xFF46475B),
  outline: Color(0xFFC7CAE9),
  accent: Color(0xFF4B46A8),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFE6E4FF),
  onContainer: Color(0xFF100C4A),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _standardLight = PageColors(
  background: Color(0xFFFFF8F6),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFFCEAE5),
  text: Color(0xFF231917),
  muted: Color(0xFF53433F),
  outline: Color(0xFFD8C2BC),
  accent: Color(0xFFB8401F),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFFFDBD1),
  onContainer: Color(0xFF3B0900),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const _fireDark = PageColors(
  background: Color(0xFF181516),
  surface: Color(0xFF221B1B),
  inset: Color(0xFF2A201E),
  text: Color(0xFFE9DAD9),
  muted: Color(0xFFD5BEBA),
  outline: Color(0xFF48322C),
  accent: Color(0xFFFF9B73),
  onAccent: Color(0xFF101216),
  container: Color(0xFF5C2109),
  onContainer: Color(0xFFFFE3D7),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _waterDark = PageColors(
  background: Color(0xFF141619),
  surface: Color(0xFF191E22),
  inset: Color(0xFF1C242A),
  text: Color(0xFFD7DFE8),
  muted: Color(0xFFB8C7D3),
  outline: Color(0xFF293C47),
  accent: Color(0xFF6CC7F5),
  onAccent: Color(0xFF101216),
  container: Color(0xFF003A59),
  onContainer: Color(0xFFD3ECFA),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _grassDark = PageColors(
  background: Color(0xFF151617),
  surface: Color(0xFF1A1F1C),
  inset: Color(0xFF1E2520),
  text: Color(0xFFDAE1DB),
  muted: Color(0xFFBCC9BE),
  outline: Color(0xFF2E3E30),
  accent: Color(0xFF86D489),
  onAccent: Color(0xFF101216),
  container: Color(0xFF17421A),
  onContainer: Color(0xFFD6F0D6),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _electricDark = PageColors(
  background: Color(0xFF171616),
  surface: Color(0xFF201E19),
  inset: Color(0xFF28241C),
  text: Color(0xFFE6E0D6),
  muted: Color(0xFFD1C7B5),
  outline: Color(0xFF463C26),
  accent: Color(0xFFF6C945),
  onAccent: Color(0xFF101216),
  container: Color(0xFF473500),
  onContainer: Color(0xFFFFEDB3),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _psychicDark = PageColors(
  background: Color(0xFF171518),
  surface: Color(0xFF211A1F),
  inset: Color(0xFF291F25),
  text: Color(0xFFE7D9E2),
  muted: Color(0xFFD3BCC8),
  outline: Color(0xFF46303C),
  accent: Color(0xFFF590C1),
  onAccent: Color(0xFF101216),
  container: Color(0xFF5E1A3D),
  onContainer: Color(0xFFFFE0ED),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _dragonDark = PageColors(
  background: Color(0xFF15151A),
  surface: Color(0xFF1C1C23),
  inset: Color(0xFF21212B),
  text: Color(0xFFDDDCEA),
  muted: Color(0xFFC3C1D5),
  outline: Color(0xFF36354A),
  accent: Color(0xFFB0ABFF),
  onAccent: Color(0xFF101216),
  container: Color(0xFF2C2870),
  onContainer: Color(0xFFE6E4FF),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);

const _standardDark = PageColors(
  background: Color(0xFF1A110F),
  surface: Color(0xFF271D1B),
  inset: Color(0xFF322825),
  text: Color(0xFFF1DFDA),
  muted: Color(0xFFD8C2BC),
  outline: Color(0xFF53433F),
  accent: Color(0xFFFFB5A0),
  onAccent: Color(0xFF5F1500),
  container: Color(0xFF8F2A0B),
  onContainer: Color(0xFFFFDBD1),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);
