package com.khangtm.pokepoke.rewards.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { rewardsColors(dark = false, themeId = null) }

internal val colors: RewardsColors
    @Composable get() = LocalColors.current

@Composable
internal fun RewardsTheme(dark: Boolean, themeId: String?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColors provides rewardsColors(dark, themeId), content = content)
}
