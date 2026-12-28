package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Tổng và nút chính. Dán đáy: chạm hai mép, chừa inset dưới. [inline] (không đủ chỗ): thành một khung
 * cuối danh sách.
 */
@Composable
internal fun BottomBar(inline: Boolean, bottomInset: Dp, content: @Composable ColumnScope.() -> Unit) {
    if (inline) {
        Column(Modifier.fillMaxWidth().cardSurface().padding(Space.m), content = content)
        return
    }
    Column(Modifier.fillMaxWidth().background(colors.surface), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
        Column(
            Modifier
                .widthIn(max = Sizes.content)
                .fillMaxWidth()
                .padding(start = Space.l, end = Space.l, top = Space.m, bottom = bottomInset + Space.m),
            content = content,
        )
    }
}
