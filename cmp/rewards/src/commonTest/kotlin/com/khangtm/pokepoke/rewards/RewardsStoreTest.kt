package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class RewardsStoreTest {
    private val host = FakeHost()
    private val callbacks = FakeCallbacks()

    private fun TestScope.store(screen: Screen = Screen.SHOP) = RewardsStore(host, callbacks, screen, pageScope())

    private fun TestScope.shownShop(vararg items: String): RewardsStore = store().also {
        it.onShown()
        host.last.reply(shopJson(*items))
    }

    private val RewardsStore.value get() = state.value

    private val RewardsStore.first get() = value.shop.data!!.items.first()

    @Test
    fun `start path picks the screen and unknown paths open the shop`() {
        assertEquals(Screen.SHOP, startScreen("rewards"))
        assertEquals(Screen.CART, startScreen("rewards/cart"))
        assertEquals(Screen.SHOP, startScreen("rewards/checkout"))
        assertEquals(Screen.SHOP, startScreen(""))
    }

    @Test
    fun `back goes from the cart to the shop and then leaves the page`() = runTest {
        val store = store(Screen.CART)

        assertTrue(store.back())
        assertEquals(Screen.SHOP, store.value.screen)
        assertFalse(store.back())
    }

    @Test
    fun `shown screen loads and shows what the server says`() = runTest {
        val store = store()

        store.onShown()

        assertTrue(store.value.shop.loading)
        assertEquals(listOf("GET v1/rewards"), host.sent)
        host.last.reply(shopJson(rewardJson(1), balance = 40))
        assertFalse(store.value.shop.loading)
        assertEquals(1, store.first.id)
        assertEquals(40, store.value.balance)
    }

    @Test
    fun `empty list is data and not an error`() = runTest {
        val store = shownShop()

        assertEquals(emptyList(), store.value.shop.data!!.items)
        assertNull(store.value.shop.error)
    }

    @Test
    fun `offline then retry`() = runTest {
        val store = store()
        store.onShown()
        host.last.offline()
        assertEquals(LoadError.OFFLINE, store.value.shop.error)

        store.reload()

        assertNull(store.value.shop.error)
        host.last.reply(shopJson(rewardJson(1)))
        assertEquals(1, store.first.id)
    }

    @Test
    fun `server errors and unreadable bodies show an error and keep old data`() = runTest {
        val store = shownShop(rewardJson(1))

        store.reload()
        host.last.reply(HostResponse(500, null))
        assertEquals(LoadError.FAILED, store.value.shop.error)
        assertEquals(1, store.first.id)

        store.reload()
        host.last.reply("oops")
        assertEquals(LoadError.FAILED, store.value.shop.error)
    }

    @Test
    fun `an error thrown by the host shows as failed`() = runTest {
        val store = store()
        store.onShown()

        host.last.response.completeExceptionally(IllegalStateException("path"))

        assertEquals(LoadError.FAILED, store.value.shop.error)
    }

    @Test
    fun `answers the host handles flash no error`() = runTest {
        val store = store()
        val handled = listOf(
            errorResponse(401, "unauthorized"),
            errorResponse(403, "feature_disabled"),
            errorResponse(426, "update_required"),
        )

        store.onShown()
        handled.forEach {
            host.last.reply(it)
            assertNull(store.value.shop.error)
            store.reload()
        }
        host.last.reply(shopJson(rewardJson(1)))
        store.add(1)
        host.last.reply(handled[1])

        assertNull(store.value.notice)
        assertNull(store.value.shop.error)
        assertEquals(emptySet(), store.value.pending)
    }

    @Test
    fun `screen is reported once while it stays shown`() = runTest {
        val store = shownShop()

        store.onShown()
        store.openCart()
        store.onShown()
        store.onShown()
        store.back()
        store.onShown()

        assertEquals(
            listOf("screen rewards", "screen cart", "screen rewards"),
            callbacks.events.filter { it.startsWith("screen") },
        )
    }

    @Test
    fun `balance is reported only when it changes`() = runTest {
        val store = shownShop()
        store.reload()
        host.last.reply(shopJson(balance = 520))
        store.reload()
        host.last.reply(HostResponse(500, null))
        store.reload()
        host.last.reply(shopJson(balance = 45))

        assertEquals(listOf("credit 520", "credit 45"), callbacks.events.filter { it.startsWith("credit") })
    }

    @Test
    fun `adding uses the cart the server returns and its totals`() = runTest {
        val store = shownShop(rewardJson(1, price = 500), rewardJson(2, inCart = true))

        store.add(1)
        assertEquals(setOf(1), store.value.pending)
        assertEquals("PUT v1/me/cart/items/1", host.sent.last())
        assertFalse(store.first.inCart)
        host.last.reply(
            cartJson(rewardJson(1, price = 500, finalPrice = 475, stock = 1), total = 999, finalTotal = 7, balance = 3),
        )

        assertEquals(emptySet(), store.value.pending)
        assertEquals(999, store.value.cart.data!!.totalPrice)
        assertEquals(7, store.value.cart.data!!.totalFinalPrice)
        assertEquals(3, store.value.balance)
        assertEquals(475, store.first.finalPrice)
        assertEquals(1, store.first.stock)
        assertTrue(store.first.inCart)
        // Server không còn món 2 trong giỏ.
        assertFalse(store.value.shop.data!!.items[1].inCart)
        assertEquals(1, store.value.cartCount)
    }

    @Test
    fun `quick taps send one change per reward`() = runTest {
        val store = shownShop(rewardJson(1))

        store.add(1)
        store.add(1)
        store.remove(1)

        assertEquals(listOf("GET v1/rewards", "PUT v1/me/cart/items/1"), host.sent)
    }

    @Test
    fun `changes of two rewards run one after the other so the last answer is the newest`() = runTest {
        val store = shownShop(rewardJson(1), rewardJson(2))

        store.add(1)
        store.add(2)

        assertEquals(2, host.requests.size)
        assertEquals(setOf(1, 2), store.value.pending)
        host.last.reply(cartJson(rewardJson(1)))
        assertEquals("PUT v1/me/cart/items/2", host.sent.last())
        host.last.reply(cartJson(rewardJson(2), rewardJson(1)))
        assertEquals(listOf(true, true), store.value.shop.data!!.items.map { it.inCart })
    }

    @Test
    fun `a slow refresh cannot overwrite a newer change`() = runTest {
        val store = shownShop(rewardJson(1))
        store.reload()
        val refresh = host.last

        store.add(1)
        assertEquals(2, host.requests.size)
        refresh.reply(shopJson(rewardJson(1)))
        host.last.reply(cartJson(rewardJson(1)))

        assertTrue(store.first.inCart)
    }

    @Test
    fun `removing updates the cart from the answer`() = runTest {
        val store = store(Screen.CART)
        store.onShown()
        host.last.reply(cartJson(rewardJson(1), total = 100))

        store.remove(1)
        assertEquals("DELETE v1/me/cart/items/1", host.sent.last())
        host.last.reply(cartJson())

        assertEquals(emptyList(), store.value.cart.data!!.items)
        assertEquals(0, store.value.cart.data!!.totalPrice)
    }

    @Test
    fun `sold out reward can be added`() = runTest {
        val store = shownShop(rewardJson(1, stock = 0))

        store.add(1)

        assertEquals("PUT v1/me/cart/items/1", host.sent.last())
    }

    @Test
    fun `full cart and offline changes leave the cart as it was`() = runTest {
        val store = shownShop(rewardJson(1))

        store.add(1)
        host.last.reply(errorResponse(409, "cart_full"))
        assertEquals(Notice.CART_FULL, store.value.notice)
        assertFalse(store.first.inCart)

        store.add(1)
        assertNull(store.value.notice)
        host.last.offline()
        assertEquals(Notice.OFFLINE, store.value.notice)

        store.add(1)
        host.last.reply(HostResponse(500, null))
        assertEquals(Notice.FAILED, store.value.notice)
        store.dismissNotice()
        assertNull(store.value.notice)
    }

    @Test
    fun `owned and missing rewards say so and reload the list`() = runTest {
        val store = shownShop(rewardJson(1))

        store.add(1)
        host.last.reply(errorResponse(409, "reward_owned"))
        assertEquals(Notice.OWNED, store.value.notice)
        assertEquals("GET v1/rewards", host.sent.last())
        host.last.reply(shopJson(rewardJson(1, owned = true)))
        assertEquals(RewardStatus.OWNED, store.first.status)

        store.add(1)
        host.last.reply(errorResponse(404, "not_found"))
        assertEquals(Notice.NOT_FOUND, store.value.notice)
        assertEquals("GET v1/rewards", host.sent.last())
    }

    @Test
    fun `pull to refresh shows progress until the answer`() = runTest {
        val store = shownShop(rewardJson(1))

        store.pullToRefresh()
        assertTrue(store.value.refreshing)
        store.pullToRefresh()
        assertEquals(2, host.requests.size)
        host.last.offline()

        assertFalse(store.value.refreshing)
        assertEquals(1, store.first.id)
    }

    @Test
    fun `close cancels every running and waiting request and tells the host`() = runTest {
        val store = shownShop(rewardJson(1), rewardJson(2))
        store.add(1)
        store.add(2)
        store.reload()

        store.close()

        assertTrue(host.requests[1].cancelled)
        assertEquals(2, host.requests.size)
        assertEquals(emptySet(), store.value.pending)
        assertFalse(store.value.shop.loading)
        assertEquals("close", callbacks.events.last())
    }

    @Test
    fun `top up is the host's job`() = runTest {
        store().openTopup()

        assertEquals(listOf("topup"), callbacks.events)
    }
}
