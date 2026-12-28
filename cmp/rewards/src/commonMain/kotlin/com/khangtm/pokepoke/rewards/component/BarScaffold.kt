package com.khangtm.pokepoke.rewards.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints

/** Thanh dưới cao quá phần này của chỗ còn lại (chữ to, xoay ngang) thì nhập vào nội dung cuộn. */
private const val MAX_BAR = 0.4f

/**
 * Nội dung và thanh dưới. Thanh vừa thì dán đáy và `content` nhận `null`; không thì `content` nhận thanh
 * để đặt làm mục cuối, nên không che mất gì.
 */
@Composable
internal fun BarScaffold(
    bar: (@Composable (inline: Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (inlineBar: (@Composable () -> Unit)?) -> Unit,
) {
    val pinned = LocalPinnedBar.current
    DisposableEffect(pinned) { onDispose { pinned?.intValue = 0 } }
    SubcomposeLayout(modifier) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        // Đo thanh trước để biết có vừa không; không vừa thì bản đo này không được đặt.
        val measured = bar?.let { drawn ->
            subcompose("bar") { drawn(false) }.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
        }.orEmpty()
        val barHeight = measured.sumOf { it.height }
        val fits = barHeight <= height * MAX_BAR
        val contentHeight = if (fits) height - barHeight else height
        val inlineBar: (@Composable () -> Unit)? = if (fits || bar == null) null else ({ bar(true) })
        val body = subcompose("content") { content(inlineBar) }
            // Bề rộng để lỏng: nội dung tự giới hạn (tablet), được đặt vào giữa.
            .map { it.measure(Constraints(maxWidth = width, minHeight = contentHeight, maxHeight = contentHeight)) }
        layout(width, height) {
            pinned?.intValue = if (fits) barHeight else 0
            body.forEach { it.place((width - it.width) / 2, 0) }
            if (fits) measured.forEach { it.place(0, contentHeight) }
        }
    }
}
