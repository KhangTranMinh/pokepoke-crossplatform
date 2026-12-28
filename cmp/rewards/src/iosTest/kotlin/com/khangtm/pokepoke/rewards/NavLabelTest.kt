@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package com.khangtm.pokepoke.rewards

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.runComposeUiTest
import com.khangtm.pokepoke.rewards.screen.RewardsActions
import com.khangtm.pokepoke.rewards.screen.RewardsContent
import com.khangtm.pokepoke.rewards.theme.RewardsTheme
import kotlin.test.Test

/** Lời đọc của nút đầu thanh trên. */
class NavLabelTest {
    private val actions = RewardsActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    private val strings = RewardsStrings.of("en")

    @Test
    fun `the shop button is spoken as back`() = check(RewardsState(Screen.SHOP), strings.back, strings.close)

    @Test
    fun `the button of an unknown result is spoken as close`() {
        val order = Order("key", emptyList())
        val state = RewardsState(Screen.CART, checkout = Checkout.Unknown(order, offline = false))
        check(state, strings.close, strings.back)
    }

    private fun check(state: RewardsState, spoken: String, absent: String) = runComposeUiTest {
        setContent { RewardsTheme(false, null) { RewardsContent(state, strings, actions) } }
        onAllNodesWithContentDescription(spoken).assertCountEquals(1)
        onAllNodesWithContentDescription(absent).assertCountEquals(0)
    }
}
