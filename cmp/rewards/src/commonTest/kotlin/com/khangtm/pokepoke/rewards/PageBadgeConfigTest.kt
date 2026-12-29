package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PageBadgeConfigTest {
    @Test
    fun `the badge is off unless the host asks for it`() {
        assertFalse(HostConfig("en", colors = testColors, startPath = "rewards").showBadge)
    }

    @Test
    fun `the version comes from the build`() {
        assertTrue(Regex("""\d+\.\d+\.\d+""").matches(LIBRARY_VERSION), LIBRARY_VERSION)
    }
}
