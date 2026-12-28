package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space

/**
 * Một hàng của lưới. Nhiều cột: các ô cao bằng nhau (ô phải tự giãn theo chiều cao), hàng cuối thiếu ô thì
 * chừa trống. Một cột: ô cao theo nội dung, không đo trước chiều cao (đo ra thiếu, ô bị cắt).
 */
@Composable
internal fun <T> TileRow(items: List<T>, columns: Int, tile: @Composable (T, Modifier) -> Unit) {
    if (columns == 1) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            tile(items.single(), Modifier.widthIn(max = Sizes.maxTile).fillMaxWidth())
        }
        return
    }
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        for (item in items) tile(item, Modifier.weight(1f).fillMaxHeight())
        repeat(columns - items.size) { Spacer(Modifier.weight(1f)) }
    }
}
