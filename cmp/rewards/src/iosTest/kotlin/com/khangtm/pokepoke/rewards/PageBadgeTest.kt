@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class, androidx.compose.ui.InternalComposeUiApi::class)

package com.khangtm.pokepoke.rewards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.khangtm.pokepoke.rewards.component.PageBadge
import com.khangtm.pokepoke.rewards.platform.LocalPagePlatform
import com.khangtm.pokepoke.rewards.platform.PagePlatform
import com.khangtm.pokepoke.rewards.screen.RewardsActions
import com.khangtm.pokepoke.rewards.screen.RewardsContent
import com.khangtm.pokepoke.rewards.theme.RewardsTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PageBadgeTest {
    private val badge = "CMP $LIBRARY_VERSION"
    private val actions = RewardsActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    private val strings = RewardsStrings.of("en")

    private val rewards = listOf(
        Reward(1, "Charizard", Rarity.ULTRA_RARE, null, 500, 475, 3, true, false, true),
        Reward(2, "Pikachu", Rarity.COMMON, null, 100, 95, 3, true, false, true),
    )
    private val cart = RewardsState(
        Screen.CART,
        cart = Loadable(Cart(rewards, 600, 570, 5, 900)),
        balance = 900,
    )
    private val confirm = cart.copy(checkout = Checkout.Confirm(rewards))

    /** [buttons]: inset dưới là thanh nút Android. */
    private data class Bottom(val inset: Int, val platform: PagePlatform, val buttons: Boolean = false)

    private val bottoms = listOf(
        Bottom(34, PagePlatform.IOS),
        Bottom(24, PagePlatform.ANDROID),
        Bottom(48, PagePlatform.ANDROID, buttons = true),
        Bottom(0, PagePlatform.ANDROID),
    )

    @Test
    fun `the badge is hidden unless asked for`() = runSkikoComposeUiTest(Size(390f, 844f), Density(1f)) {
        setContent { RewardsTheme(false, null) { RewardsContent(cart, strings, actions) } }
        onAllNodesWithTag(badge).assertCountEquals(0)
    }

    @Test
    fun `the badge is not read by screen readers`() = runSkikoComposeUiTest(Size(390f, 844f), Density(1f)) {
        setContent { RewardsTheme(false, null) { RewardsContent(cart, strings, actions, showBadge = true) } }
        val node = onNode(hasTestTag(badge)).fetchSemanticsNode()
        assertFalse(SemanticsProperties.Text in node.config)
        assertFalse(SemanticsProperties.ContentDescription in node.config)
        assertEquals(0, node.children.size)
        onAllNodesWithText(badge).assertCountEquals(0)
    }

    @Test
    fun `a touch on the badge reaches what is under it`() = runSkikoComposeUiTest(Size(390f, 844f), Density(1f)) {
        var taps = 0
        setContent {
            RewardsTheme(false, null) {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().clickable { taps++ })
                    PageBadge(badge, WindowInsets(bottom = 34.dp), buttons = false) { 0 }
                }
            }
        }
        val bounds = onNode(hasTestTag(badge)).getBoundsInRoot()
        val centre = Offset((bounds.left + bounds.right).value / 2, (bounds.top + bounds.bottom).value / 2)
        onNode(hasClickAction()).performTouchInput { click(centre) }
        waitForIdle()
        assertEquals(1, taps)
    }

    @Test
    fun `the badge leaves the main button free`() {
        for (bottom in bottoms) {
            for (width in listOf(320, 390)) {
                for (font in listOf(1f, 2f)) {
                    check(cart, strings.checkout, bottom, width, font)
                    check(confirm, strings.redeemFor(570), bottom, width, font)
                }
            }
        }
    }

    private fun check(state: RewardsState, label: String, bottom: Bottom, width: Int, font: Float) {
        val at = "$label $bottom ${width}dp x$font"
        runSkikoComposeUiTest(Size(width.toFloat(), 844f), Density(1f, font)) {
            var show by mutableStateOf(false)
            setContent {
                CompositionLocalProvider(LocalPagePlatform provides bottom.platform) {
                    RewardsTheme(false, null) {
                        RewardsContent(
                            state,
                            strings,
                            actions,
                            showBadge = show,
                            insets = WindowInsets(bottom = bottom.inset.dp),
                            tappable = WindowInsets(bottom = if (bottom.buttons) bottom.inset.dp else 0.dp),
                        )
                    }
                }
            }
            // Bản chỉ để đo của thanh dưới cũng nằm trong cây, nên chỉ lấy node đã được đặt.
            val placed = SemanticsMatcher("is placed") { it.layoutInfo.isPlaced }
            // Thanh không vừa thì nằm cuối danh sách: cuộn hết xuống.
            repeat(4) { onNode(hasScrollAction()).performTouchInput { swipeUp() } }
            val button = onNode(hasText(label) and hasClickAction() and placed)
            val without = button.getBoundsInRoot()
            show = true
            waitForIdle()
            assertEquals(without, button.getBoundsInRoot(), "layout $at")
            val mark = onNode(hasTestTag(badge)).getBoundsInRoot()
            assertEquals(16.dp, mark.height, "height $at")
            assertTrue(mark.bottom <= 844.dp && mark.left >= 0.dp && mark.right <= width.dp, "on screen $mark $at")
            assertFalse(overlaps(mark, without), "$mark over $without $at")
        }
    }

    private fun overlaps(a: DpRect, b: DpRect) =
        a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom
}
