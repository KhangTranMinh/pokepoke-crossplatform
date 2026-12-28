package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.colors

/** Nền nổi: màu surface, viền 1 dp. */
@Composable
internal fun Modifier.cardSurface(shape: Shape = Shapes.card, border: Color = colors.outline): Modifier =
    clip(shape).background(colors.surface).border(1.dp, border, shape)
