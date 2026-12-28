package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

@Composable
internal fun PokeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Type.body,
    color: Color = colors.text,
) {
    BasicText(text, modifier, style.copy(color = color))
}
