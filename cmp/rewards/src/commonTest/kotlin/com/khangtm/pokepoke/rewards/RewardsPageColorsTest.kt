package com.khangtm.pokepoke.rewards

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.khangtm.pokepoke.rewards.theme.toColors
import kotlin.test.Test
import kotlin.test.assertEquals

class RewardsPageColorsTest {
    @Test
    fun `every role of the host reaches the same role of the page`() {
        val c = testColors.toColors()
        val page = listOf(
            c.background, c.surface, c.inset, c.text, c.muted, c.outline,
            c.accent, c.onAccent, c.container, c.onContainer, c.gold, c.error,
        )
        val host = with(testColors) {
            listOf(background, surface, inset, text, muted, outline, accent, onAccent, container, onContainer, gold, error)
        }
        assertEquals(host.map { 0xFF000000.toInt() or it }, page.map(Color::toArgb))
    }

    @Test
    fun `colours are opaque whatever the high byte says`() {
        assertEquals(Color(0xFF123456), testColors.copy(accent = 0x00123456).toColors().accent)
    }
}
