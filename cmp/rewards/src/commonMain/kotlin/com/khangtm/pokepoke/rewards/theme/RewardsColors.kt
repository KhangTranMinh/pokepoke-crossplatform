package com.khangtm.pokepoke.rewards.theme

import androidx.compose.ui.graphics.Color
import com.khangtm.pokepoke.rewards.RewardsPageColors

/** Vai màu của trang, cùng tên với bản Flutter (docs/design.md). */
internal data class RewardsColors(
    val background: Color,
    val surface: Color,
    /** Nền sau ảnh thẻ, nút tắt. */
    val inset: Color,
    val text: Color,
    val muted: Color,
    val outline: Color,
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val onContainer: Color,
    /** Chỉ cho credit. */
    val gold: Color,
    val error: Color,
)

private fun opaque(rgb: Int) = Color(0xFF000000.toInt() or rgb)

internal fun RewardsPageColors.toColors() = RewardsColors(
    background = opaque(background),
    surface = opaque(surface),
    inset = opaque(inset),
    text = opaque(text),
    muted = opaque(muted),
    outline = opaque(outline),
    accent = opaque(accent),
    onAccent = opaque(onAccent),
    container = opaque(container),
    onContainer = opaque(onContainer),
    gold = opaque(gold),
    error = opaque(error),
)
