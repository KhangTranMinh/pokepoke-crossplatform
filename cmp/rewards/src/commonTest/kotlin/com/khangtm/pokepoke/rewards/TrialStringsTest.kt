package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals

class TrialStringsTest {
    @Test
    fun `language follows the host config and falls back to english`() {
        assertEquals("Đóng", TrialStrings.of("vi").close)
        assertEquals("Close", TrialStrings.of("en").close)
        assertEquals("Close", TrialStrings.of("fr").close)
    }

    @Test
    fun `start path maps to the analytics screen name`() {
        assertEquals("rewards", screenName("rewards"))
        assertEquals("cart", screenName("rewards/cart"))
    }
}
