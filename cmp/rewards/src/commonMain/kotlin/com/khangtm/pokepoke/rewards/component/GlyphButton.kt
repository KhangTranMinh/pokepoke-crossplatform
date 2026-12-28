package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.icon.GlyphIcon
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.colors

/** Nút chỉ có hình, 48 × 48. [badge] vẽ đè ở góc, số của nó phải nằm sẵn trong [spoken]. */
@Composable
internal fun GlyphButton(
    glyph: Glyph,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    badge: Int = 0,
) {
    Box(
        modifier.size(Sizes.touch).pressable(enabled, onClick).semantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        GlyphIcon(glyph, if (enabled) colors.text else colors.muted.copy(alpha = 0.4f))
        if (badge > 0) CountBadge(badge, Modifier.align(Alignment.TopEnd))
    }
}
