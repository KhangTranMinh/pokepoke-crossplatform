package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Cao tối thiểu 48 dp, chữ dài thì xuống dòng. */
@Composable
internal fun PokeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.SECONDARY,
    enabled: Boolean = true,
    spoken: String? = null,
) {
    val (background, content) = when {
        kind == ButtonKind.PLAIN -> Color.Transparent to if (enabled) colors.accent else colors.muted
        !enabled -> colors.inset to colors.muted
        kind == ButtonKind.PRIMARY -> colors.accent to colors.onAccent
        else -> Color.Transparent to colors.text
    }
    val outlined = kind == ButtonKind.SECONDARY && enabled
    Box(
        modifier
            .defaultMinSize(minWidth = Sizes.touch, minHeight = Sizes.touch)
            .pressable(enabled, onClick)
            .clip(Shapes.button)
            .background(background)
            .then(if (outlined) Modifier.border(1.dp, colors.outline, Shapes.button) else Modifier)
            .then(if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier)
            .padding(horizontal = Space.s, vertical = Space.s),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = Type.strong.copy(color = content, textAlign = TextAlign.Center))
    }
}
