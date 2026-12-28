package com.khangtm.pokepoke.rewards.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Chữ bên trong chỉ phóng tới [maxScale] lần: cho thanh trên và nhãn nhỏ trên hình. */
@Composable
internal fun ClampedText(maxScale: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    if (density.fontScale <= maxScale) {
        content()
    } else {
        CompositionLocalProvider(LocalDensity provides Density(density.density, maxScale), content = content)
    }
}
