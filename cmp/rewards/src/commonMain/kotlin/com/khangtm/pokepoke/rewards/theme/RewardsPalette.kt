package com.khangtm.pokepoke.rewards.theme

import androidx.compose.ui.graphics.Color

// Đúng bảng màu của app chính (ui/designsystem: Color.kt, PokeColorScheme.kt), đã tính sẵn cho từng theme.
// Bản Flutter (lib/src/theme/page_palette.dart) phải giống hệt; test ở cả hai bên ghim giá trị.

/** `themeId` (api.md §20) sáng / tối; `null` hoặc lạ → mặc định. */
internal fun rewardsColors(dark: Boolean, themeId: String?): RewardsColors = when (themeId) {
    "fire" -> if (dark) fireDark else fireLight
    "water" -> if (dark) waterDark else waterLight
    "grass" -> if (dark) grassDark else grassLight
    "electric" -> if (dark) electricDark else electricLight
    "psychic" -> if (dark) psychicDark else psychicLight
    "dragon" -> if (dark) dragonDark else dragonLight
    else -> if (dark) defaultDark else defaultLight
}

private val fireLight = palette(
    0xFFFDF8F7, 0xFFFFFFFF, 0xFFFAEFEB, 0xFF2D2121, 0xFF5B4845,
    0xFFEFCBBF, 0xFFB3421A, 0xFFFFFFFF, 0xFFFFE3D7, 0xFF3A1204,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val waterLight = palette(
    0xFFF7FAFC, 0xFFFFFFFF, 0xFFECF2F7, 0xFF1E242D, 0xFF424D59,
    0xFFC0D5E5, 0xFF0B6B9E, 0xFFFFFFFF, 0xFFD3ECFA, 0xFF001E30,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val grassLight = palette(
    0xFFF7FAF7, 0xFFFFFFFF, 0xFFEDF2EC, 0xFF1F2422, 0xFF444E47,
    0xFFC3D6C3, 0xFF2E7031, 0xFFFFFFFF, 0xFFD6F0D6, 0xFF06210A,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val electricLight = palette(
    0xFFFAF9F6, 0xFFFFFFFF, 0xFFF3F0EA, 0xFF262220, 0xFF4F4A43,
    0xFFD9CFBC, 0xFF7A5900, 0xFFFFFFFF, 0xFFFFEDB3, 0xFF251A00,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val psychicLight = palette(
    0xFFFDF8FA, 0xFFFFFFFF, 0xFFF9EEF2, 0xFF2C1F28, 0xFF594550,
    0xFFEBC6D4, 0xFFA8326E, 0xFFFFFFFF, 0xFFFFE0ED, 0xFF3B0520,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val dragonLight = palette(
    0xFFF8F8FC, 0xFFFFFFFF, 0xFFEEEFF9, 0xFF21212E, 0xFF46475B,
    0xFFC7CAE9, 0xFF4B46A8, 0xFFFFFFFF, 0xFFE6E4FF, 0xFF100C4A,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val defaultLight = palette(
    0xFFFFF8F6, 0xFFFFFFFF, 0xFFFCEAE5, 0xFF231917, 0xFF53433F,
    0xFFD8C2BC, 0xFFB8401F, 0xFFFFFFFF, 0xFFFFDBD1, 0xFF3B0900,
    gold = 0xFFA87200, error = 0xFFBA1A1A,
)

private val fireDark = palette(
    0xFF181516, 0xFF221B1B, 0xFF2A201E, 0xFFE9DAD9, 0xFFD5BEBA,
    0xFF48322C, 0xFFFF9B73, 0xFF101216, 0xFF5C2109, 0xFFFFE3D7,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val waterDark = palette(
    0xFF141619, 0xFF191E22, 0xFF1C242A, 0xFFD7DFE8, 0xFFB8C7D3,
    0xFF293C47, 0xFF6CC7F5, 0xFF101216, 0xFF003A59, 0xFFD3ECFA,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val grassDark = palette(
    0xFF151617, 0xFF1A1F1C, 0xFF1E2520, 0xFFDAE1DB, 0xFFBCC9BE,
    0xFF2E3E30, 0xFF86D489, 0xFF101216, 0xFF17421A, 0xFFD6F0D6,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val electricDark = palette(
    0xFF171616, 0xFF201E19, 0xFF28241C, 0xFFE6E0D6, 0xFFD1C7B5,
    0xFF463C26, 0xFFF6C945, 0xFF101216, 0xFF473500, 0xFFFFEDB3,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val psychicDark = palette(
    0xFF171518, 0xFF211A1F, 0xFF291F25, 0xFFE7D9E2, 0xFFD3BCC8,
    0xFF46303C, 0xFFF590C1, 0xFF101216, 0xFF5E1A3D, 0xFFFFE0ED,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val dragonDark = palette(
    0xFF15151A, 0xFF1C1C23, 0xFF21212B, 0xFFDDDCEA, 0xFFC3C1D5,
    0xFF36354A, 0xFFB0ABFF, 0xFF101216, 0xFF2C2870, 0xFFE6E4FF,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private val defaultDark = palette(
    0xFF1A110F, 0xFF271D1B, 0xFF322825, 0xFFF1DFDA, 0xFFD8C2BC,
    0xFF53433F, 0xFFFFB5A0, 0xFF5F1500, 0xFF8F2A0B, 0xFFFFDBD1,
    gold = 0xFFFFC72C, error = 0xFFFFB4AB,
)

private fun palette(
    background: Long,
    surface: Long,
    inset: Long,
    text: Long,
    muted: Long,
    outline: Long,
    accent: Long,
    onAccent: Long,
    container: Long,
    onContainer: Long,
    gold: Long,
    error: Long,
) = RewardsColors(
    Color(background), Color(surface), Color(inset), Color(text), Color(muted), Color(outline),
    Color(accent), Color(onAccent), Color(container), Color(onContainer), Color(gold), Color(error),
)
