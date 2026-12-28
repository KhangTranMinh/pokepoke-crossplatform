package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khangtm.pokepoke.rewards.theme.colors

private val height = 16.dp

/** Né góc bo của màn hình (iPhone bán kính khoảng 55) và vẫn cách xa vạch giữa. */
private val stripStart = 32.dp
private val edgeStart = 4.dp

/**
 * Nhãn cho người test biết trang viết bằng gì. Không bấm được (không có pointer input), trình đọc màn hình
 * không thấy, nằm đè nên không đổi bố cục. Inset dưới còn trống (vạch Home, thanh cử chỉ) thì nằm giữa dải đó;
 * [buttons] (inset là thanh nút) hay không có inset thì nằm ngay trên, và trên cả thanh dưới của trang
 * ([pinnedBar], px, đã gồm inset).
 */
@Composable
internal fun BoxScope.PageBadge(text: String, insets: WindowInsets, buttons: Boolean, pinnedBar: () -> Int) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val inset = with(density) { insets.getBottom(this).toDp() }
    val strip = !buttons && inset >= height
    val start = if (strip) {
        stripStart
    } else {
        val side = if (direction == LayoutDirection.Ltr) {
            insets.getLeft(density, direction)
        } else {
            insets.getRight(density, direction)
        }
        edgeStart + with(density) { side.toDp() }
    }
    val bottom = if (strip) (inset - height) / 2 else maxOf(inset, with(density) { pinnedBar().toDp() })
    Box(
        Modifier
            .align(Alignment.BottomStart)
            .padding(start = start, bottom = bottom)
            .clearAndSetSemantics { testTag = text }
            .height(height)
            .background(colors.surface.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Cỡ chữ không theo cài đặt của máy.
        ClampedText(maxScale = 1f) {
            BasicText(
                text,
                style = TextStyle(
                    color = colors.text.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 14.sp,
                ),
                maxLines = 1,
            )
        }
    }
}
