package com.khangtm.pokepoke.rewards.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.khangtm.pokepoke.rewards.RewardsPageColors

private val LocalColors = staticCompositionLocalOf<RewardsColors> { error("No RewardsTheme") }

internal val colors: RewardsColors
    @Composable get() = LocalColors.current

@Composable
internal fun RewardsTheme(hostColors: RewardsPageColors, content: @Composable () -> Unit) {
    val mapped = remember(hostColors) { hostColors.toColors() }
    CompositionLocalProvider(LocalColors provides mapped, content = content)
}
