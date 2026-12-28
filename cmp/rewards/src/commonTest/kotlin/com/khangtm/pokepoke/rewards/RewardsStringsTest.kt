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
        assertEquals("Tổng 570 credit, giá gốc 600 credit", RewardsStrings.of("vi").totalSpoken(570, 600))
        assertEquals("Left after redeeming: 1 credit", RewardsStrings.of("en").leftAfterSpoken(1))
    }
}
