package com.khangtm.pokepoke.rewards

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.khangtm.pokepoke.rewards.theme.RewardsColors
import com.khangtm.pokepoke.rewards.theme.rewardsColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RewardsColorsTest {
    // background surface inset text muted outline accent onAccent container onContainer gold error.
    // Bảng này giống hệt test của bản Flutter (test/page_colors_test.dart): sửa thì sửa cả hai.
    private val table = """
            fire light FDF8F7 FFFFFF FAEFEB 2D2121 5B4845 EFCBBF B3421A FFFFFF FFE3D7 3A1204 A87200 BA1A1A
            water light F7FAFC FFFFFF ECF2F7 1E242D 424D59 C0D5E5 0B6B9E FFFFFF D3ECFA 001E30 A87200 BA1A1A
            grass light F7FAF7 FFFFFF EDF2EC 1F2422 444E47 C3D6C3 2E7031 FFFFFF D6F0D6 06210A A87200 BA1A1A
            electric light FAF9F6 FFFFFF F3F0EA 262220 4F4A43 D9CFBC 7A5900 FFFFFF FFEDB3 251A00 A87200 BA1A1A
            psychic light FDF8FA FFFFFF F9EEF2 2C1F28 594550 EBC6D4 A8326E FFFFFF FFE0ED 3B0520 A87200 BA1A1A
            dragon light F8F8FC FFFFFF EEEFF9 21212E 46475B C7CAE9 4B46A8 FFFFFF E6E4FF 100C4A A87200 BA1A1A
            default light FFF8F6 FFFFFF FCEAE5 231917 53433F D8C2BC B8401F FFFFFF FFDBD1 3B0900 A87200 BA1A1A
            fire dark 181516 221B1B 2A201E E9DAD9 D5BEBA 48322C FF9B73 101216 5C2109 FFE3D7 FFC72C FFB4AB
            water dark 141619 191E22 1C242A D7DFE8 B8C7D3 293C47 6CC7F5 101216 003A59 D3ECFA FFC72C FFB4AB
            grass dark 151617 1A1F1C 1E2520 DAE1DB BCC9BE 2E3E30 86D489 101216 17421A D6F0D6 FFC72C FFB4AB
            electric dark 171616 201E19 28241C E6E0D6 D1C7B5 463C26 F6C945 101216 473500 FFEDB3 FFC72C FFB4AB
            psychic dark 171518 211A1F 291F25 E7D9E2 D3BCC8 46303C F590C1 101216 5E1A3D FFE0ED FFC72C FFB4AB
            dragon dark 15151A 1C1C23 21212B DDDCEA C3C1D5 36354A B0ABFF 101216 2C2870 E6E4FF FFC72C FFB4AB
            default dark 1A110F 271D1B 322825 F1DFDA D8C2BC 53433F FFB5A0 5F1500 8F2A0B FFDBD1 FFC72C FFB4AB
        """.trimIndent().lines()

    private val themes = listOf("default", "fire", "water", "grass", "electric", "psychic", "dragon")

    private fun RewardsColors.all() = listOf(
        background, surface, inset, text, muted, outline, accent, onAccent, container, onContainer, gold, error,
    )

    private fun hex(color: Color) = color.toArgb().toUInt().toString(16).uppercase().substring(2)

    @Test
    fun `every theme has the colours of the host app`() {
        val actual = listOf(false, true).flatMap { dark ->
            themes.map { theme ->
                val mode = if (dark) "dark" else "light"
                "$theme $mode " + rewardsColors(dark, theme).all().joinToString(" ", transform = ::hex)
            }
        }
        assertEquals(table.sorted(), actual.sorted())
    }

    @Test
    fun `no or unknown theme id is the default`() {
        for (dark in listOf(false, true)) {
            assertEquals(rewardsColors(dark, "default"), rewardsColors(dark, null))
            assertEquals(rewardsColors(dark, "default"), rewardsColors(dark, "ghost"))
        }
    }

    @Test
    fun `text has enough contrast in every theme`() {
        for (dark in listOf(false, true)) {
            for (theme in themes) {
                val c = rewardsColors(dark, theme)
                val at = "$theme dark=$dark"
                for (ground in listOf(c.background, c.surface, c.inset)) {
                    assertContrast(4.5f, c.text, ground, "text $at")
                    assertContrast(4.5f, c.muted, ground, "muted $at")
                    assertContrast(3f, c.gold, ground, "gold $at")
                }
                assertContrast(4.5f, c.error, c.background, "error $at")
                assertContrast(4.5f, c.error, c.surface, "error $at")
                assertContrast(4.5f, c.accent, c.surface, "accent $at")
                assertContrast(4.5f, c.onAccent, c.accent, "onAccent $at")
                assertContrast(4.5f, c.onContainer, c.container, "onContainer $at")
            }
        }
    }

    private fun assertContrast(minimum: Float, front: Color, back: Color, what: String) {
        val (high, low) = listOf(front.luminance(), back.luminance()).sortedDescending()
        val ratio = (high + 0.05f) / (low + 0.05f)
        assertTrue(ratio >= minimum, "$what: $ratio")
    }
}
