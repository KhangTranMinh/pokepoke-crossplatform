@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

class HostColorsTest {
    private val api = object : HostApi {
        override suspend fun send(method: String, path: String, body: String?) = HostResponse(500, null)
    }
    private val callbacks = object : HostCallbacks {
        override fun onClose() = Unit
        override fun onOpenTopup() = Unit
        override fun onCreditChanged(balance: Int) = Unit
        override fun onScreenViewed(screen: String) = Unit
    }

    @Test
    fun `the page is painted with the colours of the config and follows a new config`() = runComposeUiTest {
        var colors by mutableStateOf(testColors)
        setContent { RewardsPage(api, HostConfig("en", colors, "rewards"), callbacks) }
        assertEquals(Color(0xFFF0E0D0), onRoot().captureToImage().toPixelMap()[1, 1])
        colors = testColors.copy(background = 0x102030)
        waitForIdle()
        assertEquals(Color(0xFF102030), onRoot().captureToImage().toPixelMap()[1, 1])
    }
}
