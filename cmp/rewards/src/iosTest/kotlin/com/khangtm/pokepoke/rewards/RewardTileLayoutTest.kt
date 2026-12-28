@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class, androidx.compose.ui.InternalComposeUiApi::class)

package com.khangtm.pokepoke.rewards

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.khangtm.pokepoke.rewards.screen.RewardsActions
import com.khangtm.pokepoke.rewards.screen.RewardsContent
import com.khangtm.pokepoke.rewards.theme.RewardsTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/** Ô của kho không được cắt tên, giá hay nút ở bất kỳ bề rộng và cỡ chữ nào. */
class RewardTileLayoutTest {
    private fun reward(id: Int, name: String, inCart: Boolean = false, owned: Boolean = false) =
        Reward(id, name, Rarity.ULTRA_RARE, null, 500, 475, 3, true, owned, inCart)

    private val rewards = listOf(
        reward(1, "Gardevoir ex Special Illustration Rare, a very long name"),
        reward(2, "Pikachu", inCart = true),
        reward(3, "Blastoise", owned = true),
    )

    private val actions = RewardsActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})

    @Test
    fun `tiles are whole at 320 dp`() = check(320, 1f)

    @Test
    fun `tiles are whole at 390 dp with large text`() = check(390, 2f)

    @Test
    fun `tiles are whole at 390 dp`() = check(390, 1f)

    @Test
    fun `tiles are whole at 840 dp`() = check(840, 1f)

    private fun check(width: Int, fontScale: Float) {
        for (language in listOf("vi", "en")) {
            val strings = RewardsStrings.of(language)
            val state = RewardsState(Screen.SHOP, shop = Loadable(Shop(rewards, 5, 520)), balance = 520)
            // Màn đủ cao để mọi ô đều được dựng.
            runSkikoComposeUiTest(Size(width.toFloat(), 4000f), Density(1f, fontScale)) {
                setContent { RewardsTheme(false, null) { RewardsContent(state, strings, actions) } }
                for (reward in rewards) {
                    val tag = "reward-${reward.id}"
                    val at = "$tag $language ${width}dp x$fontScale"
                    val inTile = hasAnyAncestor(hasTestTag(tag))
                    val tile = onNode(hasTestTag(tag)).getUnclippedBoundsInRoot()
                    val name = "${reward.name}, ${strings.rarity(reward.rarity)}"
                    assertInside(tile, onNode(inTile and hasContentDescription(name)), "name $at")
                    val price = strings.priceSpoken(reward.finalPrice, reward.price)
                    assertInside(tile, onNode(inTile and hasContentDescription(price)), "price $at")
                    val button = onNode(inTile and hasClickAction())
                    assertInside(tile, button, "button $at")
                    val height = button.getUnclippedBoundsInRoot().height
                    assertTrue(height >= 48.dp, "button height $height $at")
                }
            }
        }
    }

    private fun assertInside(tile: DpRect, node: SemanticsNodeInteraction, what: String) {
        val box = node.getUnclippedBoundsInRoot()
        val inside = box.left >= tile.left && box.top >= tile.top && box.right <= tile.right &&
            box.bottom <= tile.bottom && box.height > 0.dp
        assertTrue(inside, "$what: $box outside $tile")
    }
}
