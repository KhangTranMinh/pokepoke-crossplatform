package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals

class RewardsStringsTest {
    @Test
    fun `language follows the host config and falls back to english`() {
        assertEquals("Kho quà", RewardsStrings.of("vi").shopTitle)
        assertEquals("Rewards", RewardsStrings.of("en").shopTitle)
        assertEquals("Rewards", RewardsStrings.of("fr").shopTitle)
        assertEquals("Giá 475 credit, giá gốc 500 credit", RewardsStrings.of("vi").priceSpoken(475, 500))
        assertEquals("Price 1 credit", RewardsStrings.of("en").priceSpoken(1, 1))
    }

    @Test
    fun `every theme id has its own accent and unknown ids use the default`() {
        val themes = listOf(null, "fire", "water", "grass", "electric", "psychic", "dragon")

        for (dark in listOf(false, true)) {
            assertEquals(themes.size, themes.map { rewardsColors(dark, it).accent }.toSet().size)
            assertEquals(rewardsColors(dark, null), rewardsColors(dark, "ghost"))
        }
    }
}
