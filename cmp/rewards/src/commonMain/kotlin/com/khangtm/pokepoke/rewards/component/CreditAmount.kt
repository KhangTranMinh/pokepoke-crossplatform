package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.icon.GlyphIcon
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Credit: Poké Ball vàng và số; giá gốc gạch ngang. Trình đọc màn hình đọc [spoken] (có chữ credit). */
@Composable
internal fun CreditAmount(
    amount: Int,
    spoken: String,
    modifier: Modifier = Modifier,
    original: Int? = null,
    style: TextStyle = Type.strong,
) {
    FlowRow(
        modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            GlyphIcon(Glyph.BALL, colors.gold, size = 16.dp)
            PokeText("$amount", style = style)
        }
        if (original != null && original != amount) {
            PokeText(
                "$original",
                style = Type.caption.copy(textDecoration = TextDecoration.LineThrough),
                color = colors.muted,
            )
        }
    }
}
