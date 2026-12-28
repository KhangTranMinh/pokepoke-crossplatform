package com.khangtm.pokepoke.rewards.icon

/**
 * Hình vẽ tay trên lưới 24 × 24, giống bản Flutter (không dùng font icon). Mỗi đường là dãy x, y;
 * [rings] là bán kính vòng tròn quanh tâm, [dots] là tâm các chấm đặc.
 */
internal enum class Glyph(
    val lines: List<FloatArray> = emptyList(),
    val rings: List<Float> = emptyList(),
    val dots: List<Pair<Float, Float>> = emptyList(),
    val stroke: Float = 2.1f,
) {
    ARROW(listOf(floatArrayOf(20f, 12f, 5f, 12f), floatArrayOf(11f, 5f, 4f, 12f, 11f, 19f))),
    CHEVRON(listOf(floatArrayOf(15f, 4f, 7f, 12f, 15f, 20f))),
    CLOSE(listOf(floatArrayOf(5f, 5f, 19f, 19f), floatArrayOf(19f, 5f, 5f, 19f))),
    CART(
        lines = listOf(floatArrayOf(2f, 4f, 5f, 4f, 7.6f, 15f, 18.2f, 15f, 20.5f, 7f, 6.2f, 7f)),
        dots = listOf(9f to 20f, 17f to 20f),
    ),
    BIN(
        listOf(
            floatArrayOf(4f, 7f, 20f, 7f),
            floatArrayOf(9f, 7f, 9f, 4f, 15f, 4f, 15f, 7f),
            floatArrayOf(6f, 7f, 7f, 20f, 17f, 20f, 18f, 7f),
        ),
    ),

    /** Poké Ball: ký hiệu của credit. */
    BALL(
        lines = listOf(floatArrayOf(2.5f, 12f, 8.5f, 12f), floatArrayOf(15.5f, 12f, 21.5f, 12f)),
        rings = listOf(9.5f, 3.4f),
        stroke = 2.2f,
    ),
}
