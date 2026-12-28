package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.colors

/** Danh sách gộp trong một khung, các dòng ngăn bằng kẻ mảnh. */
@Composable
internal fun <T> ItemList(items: List<T>, modifier: Modifier = Modifier, row: @Composable (T) -> Unit) {
    Column(modifier.fillMaxWidth().cardSurface()) {
        items.forEachIndexed { index, item ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
            row(item)
        }
    }
}
