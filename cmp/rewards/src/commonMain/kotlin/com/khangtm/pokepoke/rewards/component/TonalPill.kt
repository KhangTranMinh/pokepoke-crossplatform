package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Nút phụ nhỏ nền tonal; vùng chạm vẫn cao 48 dp. */
@Composable
internal fun TonalPill(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.defaultMinSize(minWidth = Sizes.touch, minHeight = Sizes.touch).pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PokeText(
            text,
            Modifier.background(colors.container, Shapes.pill).padding(horizontal = Space.l, vertical = 9.dp),
            Type.strong,
            colors.onContainer,
        )
    }
}
