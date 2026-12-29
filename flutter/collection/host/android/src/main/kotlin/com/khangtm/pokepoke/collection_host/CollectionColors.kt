package com.khangtm.pokepoke.collection_host

// Hợp đồng với app chính: docs/host-api.md, mục "Màu". Đổi ở đó trước.

/** Màu của trang: mỗi vai là màu đặc `0xRRGGBB`, byte cao hơn bị bỏ qua. App chính chịu trách nhiệm tương phản. */
data class CollectionColors(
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

internal fun CollectionColors.toMap(): Map<String, Int> = mapOf(
    "background" to background,
    "surface" to surface,
    "inset" to inset,
    "text" to text,
    "muted" to muted,
    "outline" to outline,
    "accent" to accent,
    "onAccent" to onAccent,
    "container" to container,
    "onContainer" to onContainer,
    "gold" to gold,
    "error" to error,
)
