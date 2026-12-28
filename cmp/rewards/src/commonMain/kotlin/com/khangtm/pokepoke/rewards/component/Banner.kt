package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.colors

/** Dòng báo lỗi trên danh sách, kèm một hành động. */
@Composable
internal fun Banner(text: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier
            .fillMaxWidth()
            .cardSurface(Shapes.banner, colors.error)
            .padding(start = Space.m, end = Space.xs, top = Space.xs, bottom = Space.xs)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        PokeText(text, Modifier.padding(vertical = Space.s))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            PokeButton(action, onAction, kind = ButtonKind.PLAIN)
        }
    }
}
