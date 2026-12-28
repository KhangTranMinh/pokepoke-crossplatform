package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.Rarity
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Nhãn độ hiếm trên góc ảnh; thẻ thường không có nhãn. Trình đọc màn hình nghe độ hiếm cùng tên thẻ. */
@Composable
internal fun RarityChip(rarity: Rarity, strings: RewardsStrings, modifier: Modifier = Modifier) {
    if (rarity == Rarity.COMMON) return
    val ultra = rarity == Rarity.ULTRA_RARE
    ClampedText(maxScale = 1.4f) {
        PokeText(
            strings.rarity(rarity),
            modifier
                .background(if (ultra) colors.accent else colors.surface, Shapes.chip)
                .padding(horizontal = Space.s, vertical = 3.dp)
                .clearAndSetSemantics {},
            Type.chip,
            if (ultra) colors.onAccent else colors.text,
        )
    }
}
