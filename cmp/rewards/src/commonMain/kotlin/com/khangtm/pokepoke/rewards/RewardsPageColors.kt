package com.khangtm.pokepoke.rewards

/**
 * Màu của trang, do app chính đưa vào (docs/host-api.md, mục "Màu"). Mỗi giá trị là màu đặc `0xRRGGBB`; byte cao
 * hơn bị bỏ qua. App chính chịu trách nhiệm tương phản.
 */
data class RewardsPageColors(
    val background: Int,
    val surface: Int,
    val inset: Int,
    val text: Int,
    val muted: Int,
    val outline: Int,
    val accent: Int,
    val onAccent: Int,
    val container: Int,
    val onContainer: Int,
    val gold: Int,
    val error: Int,
)
