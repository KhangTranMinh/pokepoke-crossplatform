package com.khangtm.pokepoke.rewards.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Chỉ để nhìn: chỗ dùng phải tự đặt chữ cho trình đọc màn hình. */
@Composable
internal fun GlyphIcon(glyph: Glyph, color: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Canvas(modifier.size(size)) {
        scale(this.size.width / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(glyph.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            for (line in glyph.lines) {
                val path = Path().apply {
                    moveTo(line[0], line[1])
                    for (i in 2 until line.size step 2) lineTo(line[i], line[i + 1])
                }
                drawPath(path, color, style = stroke)
            }
            for (radius in glyph.rings) drawCircle(color, radius, Offset(12f, 12f), style = stroke)
            for ((x, y) in glyph.dots) drawCircle(color, 1.4f, Offset(x, y))
        }
    }
}
