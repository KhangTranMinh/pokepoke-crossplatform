package com.khangtm.pokepoke.rewards.sample

import com.khangtm.pokepoke.rewards.RewardsPageColors

// Vài bộ màu để chạy app mẫu. Thư viện không có bảng màu nào: app thật đưa màu của mình (docs/host-api.md).

/** Mặc định và Fire của app chính. */
internal fun sampleColors(fire: Boolean, dark: Boolean): RewardsPageColors = when {
    fire -> if (dark) fireDark else fireLight
    else -> if (dark) defaultDark else defaultLight
}

private val defaultLight = RewardsPageColors(
    background = 0xFEF8F8,
    surface = 0xFFFFFF,
    inset = 0xFCEDED,
    text = 0x2F1F23,
    muted = 0x5E4548,
    outline = 0xF4C5C4,
    accent = 0xBE1E37,
    onAccent = 0xFFFFFF,
    container = 0xFFDADC,
    onContainer = 0x400010,
    gold = 0xA87200,
    error = 0xBA1A1A,
)

private val defaultDark = RewardsPageColors(
    background = 0x181516,
    surface = 0x221A1B,
    inset = 0x2A1F1F,
    text = 0xE9D8DA,
    muted = 0xD5BBBB,
    outline = 0x492F2E,
    accent = 0xFF8A80,
    onAccent = 0x4A0808,
    container = 0x7F1420,
    onContainer = 0xFFDADC,
    gold = 0xFFC72C,
    error = 0xFFB4AB,
)

private val fireLight = RewardsPageColors(
    background = 0xFDF9F7,
    surface = 0xFFFFFF,
    inset = 0xFAEFEB,
    text = 0x2D2120,
    muted = 0x5A4844,
    outline = 0xEECCBD,
    accent = 0xB24700,
    onAccent = 0xFFFFFF,
    container = 0xFFE4C7,
    onContainer = 0x331400,
    gold = 0xA87200,
    error = 0xBA1A1A,
)

private val fireDark = RewardsPageColors(
    background = 0x181516,
    surface = 0x211C19,
    inset = 0x29211C,
    text = 0xE8DBD6,
    muted = 0xD4C0B5,
    outline = 0x483526,
    accent = 0xFFA552,
    onAccent = 0x101216,
    container = 0x5A2C00,
    onContainer = 0xFFE4C7,
    gold = 0xFFC72C,
    error = 0xFFB4AB,
)
