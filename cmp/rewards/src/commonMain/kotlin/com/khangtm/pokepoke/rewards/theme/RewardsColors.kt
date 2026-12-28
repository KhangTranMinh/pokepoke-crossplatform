package com.khangtm.pokepoke.rewards.theme

import androidx.compose.ui.graphics.Color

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
    /** Chỉ cho credit, không đổi theo theme. */
    val gold: Color,
    val error: Color,
)
