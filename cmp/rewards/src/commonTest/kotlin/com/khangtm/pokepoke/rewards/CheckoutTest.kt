package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private fun receiptJson(vararg lines: Pair<Int, Int>, balance: Int = 45) =
    """{"orderId":31,"items":[${lines.joinToString(",") { """{"rewardId":${it.first},"finalPrice":${it.second}}""" }}],""" +
        """"totalFinalPrice":${lines.sumOf { it.second }},"creditBalance":$balance}"""

private fun refusal(code: String, extra: String = """"rewardIds":[1]""", status: Int = 409) =
    HostResponse(status, """{"error":{"code":"$code",$extra}}""")

private val TWO = cartJson(rewardJson(1, price = 500, finalPrice = 475), rewardJson(2), total = 600, finalTotal = 575)

class CheckoutTest {
    private val host = FakeHost()
    private val callbacks = FakeCallbacks()
    private var ids = 0

    private val RewardsStore.value get() = state.value
    private val posts get() = host.requests.filter { it.method == "POST" }

    private fun TestScope.cart(json: String = TWO): RewardsStore =
        RewardsStore(host, callbacks, Screen.CART, pageScope(), newCheckoutId = { "id-${++ids}" }).also {
            it.onShown()
            host.last.reply(json)
        }

    private fun TestScope.confirmed(json: String = TWO): RewardsStore = cart(json).also {
        it.startCheckout()
        it.confirmCheckout()
    }

    @Test
    fun `confirm step shows the redeemable items and sends nothing`() = runTest {
        val store = cart(
            cartJson(
                rewardJson(1), rewardJson(2, stock = 0), rewardJson(3, owned = true), rewardJson(4, available = false),
                total = 100,
            ),
        )

        store.startCheckout()

        assertEquals(listOf(1), assertIs<Checkout.Confirm>(store.value.checkout).items.map { it.id })
        assertEquals(1, host.requests.size)
        store.dismissCheckout()
        assertNull(store.value.checkout)
    }

    @Test
    fun `nothing redeemable or a pending change keeps checkout closed`() = runTest {
        val empty = cart(cartJson(rewardJson(1, stock = 0)))
        empty.startCheckout()
        assertNull(empty.value.checkout)

        val pending = cart()
        pending.remove(2)
        pending.startCheckout()
        assertNull(pending.value.checkout)
    }

    @Test
    fun `sends only redeemable items with the prices the user saw`() = runTest {
        confirmed(cartJson(rewardJson(1, price = 500, finalPrice = 475), rewardJson(2, stock = 0), total = 500))

        assertEquals("POST v1/me/checkout", host.sent.last())
        assertEquals("""{"checkoutId":"id-1","items":[{"rewardId":1,"finalPrice":475}]}""", host.last.body)
    }

    @Test
    fun `the default checkout id is a new uuid each time`() = runTest {
        val store = RewardsStore(host, callbacks, Screen.CART, pageScope())
        store.onShown()
        host.last.reply(TWO)
        fun send(): String {
            store.startCheckout()
            store.confirmCheckout()
            return assertIs<Checkout.Sending>(store.value.checkout).order.checkoutId
        }

        val first = send()
        host.last.reply(refusal("price_changed"))
        host.last.reply(TWO)
        host.last.reply(shopJson())

        assertTrue(Regex("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[0-9a-f]{4}-[0-9a-f]{12}").matches(first))
        assertNotEquals(first, send())
    }

    @Test
    fun `double tap sends one request and the cart is frozen meanwhile`() = runTest {
        val store = cart()
        store.startCheckout()
        store.add(3)
        store.remove(1)
        store.confirmCheckout()
        store.confirmCheckout()
        store.startCheckout()
        store.retryCheckout()
        store.add(3)
        store.remove(1)
        store.dismissCheckout()

        assertIs<Checkout.Sending>(store.value.checkout)
        assertEquals(listOf("GET v1/me/cart", "POST v1/me/checkout"), host.sent)
    }

    @Test
    fun `success shows the cards and reports the new balance`() = runTest {
        val store = confirmed()

        host.last.reply(receiptJson(1 to 475, 2 to 100))

        val done = assertIs<Checkout.Done>(store.value.checkout)
        assertEquals(listOf("Card 1", "Card 2"), done.cards.map { it.name })
        assertEquals(575, done.totalFinalPrice)
        assertEquals(45, store.value.balance)
        assertEquals("credit 45", callbacks.events.last())
        // Giỏ cũ bị bỏ và tải lại.
        assertNull(store.value.cart.data)
        assertEquals("GET v1/me/cart", host.sent.last())
        host.last.reply(cartJson(balance = 45))
        assertEquals("GET v1/rewards", host.sent.last())
        host.last.reply(shopJson(rewardJson(1, owned = true), balance = 45))
        store.dismissCheckout()
        assertNull(store.value.checkout)
        assertEquals(1, callbacks.events.count { it == "credit 45" })
    }

    @Test
    fun `back and close follow the checkout step`() = runTest {
        val store = cart()
        store.startCheckout()
        assertTrue(store.back())
        assertNull(store.value.checkout)
        assertEquals(Screen.CART, store.value.screen)

        store.startCheckout()
        store.confirmCheckout()
        assertTrue(store.back())
        assertIs<Checkout.Sending>(store.value.checkout)

        host.last.offline()
        assertFalse(store.back())
        store.close()
        assertEquals("close", callbacks.events.last())
    }

    @Test
    fun `an unclear answer keeps the order and retry sends the same id and items`() = runTest {
        val unclear: List<FakeHost.Request.() -> Unit> = listOf(
            { offline() },
            { reply(HostResponse(500, null)) },
            { reply(HostResponse(502, "<html>")) },
            { reply("oops") },
            { reply("""{"items":[]}""") },
            { reply(HostResponse(408, null)) },
            { response.completeExceptionally(IllegalStateException("host")) },
        )
        val store = confirmed()
        val body = host.last.body

        unclear.forEach { answer ->
            host.last.answer()
            assertIs<Checkout.Unknown>(store.value.checkout)
            // Không bỏ được đơn chưa rõ, không đổi được giỏ.
            store.dismissCheckout()
            store.startCheckout()
            store.confirmCheckout()
            store.remove(1)
            assertIs<Checkout.Unknown>(store.value.checkout)
            store.retryCheckout()
            store.retryCheckout()
            assertEquals(body, host.last.body)
        }

        assertEquals(unclear.size + 1, posts.size)
        assertEquals(1, ids)
    }

    @Test
    fun `offline is told apart in the unknown state`() = runTest {
        val store = confirmed()

        host.last.offline()

        assertTrue(assertIs<Checkout.Unknown>(store.value.checkout).offline)
    }

    @Test
    fun `resend gets the old order with the current balance`() = runTest {
        val store = confirmed()
        host.last.offline()
        // Quay lại app: giỏ tải lại, đơn chưa rõ vẫn còn.
        store.reload()
        host.last.reply(cartJson(balance = 45))
        store.retryCheckout()

        host.last.reply(receiptJson(1 to 475, 2 to 100, balance = 20))

        assertEquals(575, assertIs<Checkout.Done>(store.value.checkout).totalFinalPrice)
        assertEquals(20, store.value.balance)
        assertEquals("credit 20", callbacks.events.last())
    }

    @Test
    fun `rate limited is definite the first time but not on a resend`() = runTest {
        val store = confirmed()
        host.last.reply(refusal("rate_limited", """"message":"slow"""", status = 429))
        assertNull(store.value.checkout)
        assertEquals(RefusalReason.OTHER, store.value.refusal?.reason)
        host.last.reply(TWO)
        host.last.reply(shopJson())

        store.startCheckout()
        store.confirmCheckout()
        host.last.offline()
        store.retryCheckout()
        host.last.reply(refusal("rate_limited", """"message":"slow"""", status = 429))

        assertIs<Checkout.Unknown>(store.value.checkout)
    }

    @Test
    fun `answers the host handles leave no error`() = runTest {
        val store = confirmed()
        host.last.reply(errorResponse(401, "unauthorized"))
        assertNull(store.value.checkout)
        assertNull(store.value.refusal)

        store.startCheckout()
        store.confirmCheckout()
        host.last.offline()
        store.retryCheckout()
        host.last.reply(errorResponse(403, "feature_disabled"))
        assertIs<Checkout.Unknown>(store.value.checkout)
    }

    private fun TestScope.refused(response: HostResponse): RewardsStore {
        val store = confirmed()
        host.last.reply(response)

        assertNull(store.value.checkout)
        assertTrue(store.value.cartStale)
        assertFalse(store.value.canCheckout)
        store.startCheckout()
        assertNull(store.value.checkout)
        assertEquals("GET v1/me/cart", host.sent.last())
        return store
    }

    /** Sau khi giỏ mới về, lần xác nhận tiếp theo dùng mã mới. */
    private fun RewardsStore.confirmAgain(cart: String) {
        host.last.reply(cart)
        host.last.reply(shopJson())
        startCheckout()
        assertNull(value.refusal)
        confirmCheckout()
        assertTrue(host.last.body!!.contains("\"id-2\""))
    }

    @Test
    fun `sold out marks every item listed and reloads the cart`() = runTest {
        val store = refused(refusal("reward_out_of_stock", """"rewardIds":[1,2]"""))

        val refusal = store.value.refusal!!
        assertEquals(RefusalReason.OUT_OF_STOCK, refusal.reason)
        assertEquals(setOf(1, 2), refusal.rewardIds)
        assertEquals(listOf("Card 1", "Card 2"), refusal.names)
        host.last.reply(cartJson(rewardJson(1, stock = 0), rewardJson(2, stock = 0)))
        assertEquals("GET v1/rewards", host.sent.last())
        assertFalse(store.value.canCheckout)
        store.dismissRefusal()
        assertNull(store.value.refusal)
    }

    @Test
    fun `unavailable reward is marked`() = runTest {
        val store = refused(refusal("reward_unavailable"))

        assertEquals(RefusalReason.UNAVAILABLE, store.value.refusal?.reason)
        assertEquals(setOf(1), store.value.refusal?.rewardIds)
        store.confirmAgain(cartJson(rewardJson(1, available = false), rewardJson(2), total = 100))
        assertFalse(host.last.body!!.contains("\"rewardId\":1"))
    }

    @Test
    fun `owned reward is marked`() = runTest {
        val store = refused(refusal("reward_owned", """"rewardIds":[2]"""))

        assertEquals(RefusalReason.OWNED, store.value.refusal?.reason)
        assertEquals(listOf("Card 2"), store.value.refusal?.names)
        store.confirmAgain(cartJson(rewardJson(1), rewardJson(2, owned = true), total = 100))
    }

    @Test
    fun `changed price even cheaper shows the new price and asks again`() = runTest {
        val store = refused(refusal("price_changed"))

        assertEquals(RefusalReason.PRICE_CHANGED, store.value.refusal?.reason)
        host.last.reply(cartJson(rewardJson(1, price = 400), rewardJson(2), total = 500))
        host.last.reply(shopJson())
        // Không tự gửi lại.
        assertEquals(1, posts.size)
        store.startCheckout()
        assertEquals(listOf(400, 100), assertIs<Checkout.Confirm>(store.value.checkout).items.map { it.finalPrice })
        store.confirmCheckout()
        assertEquals(
            """{"checkoutId":"id-2","items":[{"rewardId":1,"finalPrice":400},{"rewardId":2,"finalPrice":100}]}""",
            host.last.body,
        )
    }

    @Test
    fun `not enough credit carries balance and whole total and offers top up`() = runTest {
        val store = refused(refusal("insufficient_credit", """"balance":40,"required":575"""))

        val refusal = store.value.refusal!!
        assertEquals(RefusalReason.INSUFFICIENT_CREDIT, refusal.reason)
        assertEquals(40, refusal.balance)
        assertEquals(575, refusal.required)
        assertEquals(40, store.value.balance)
        store.openTopup()
        assertEquals("topup", callbacks.events.last())
        store.confirmAgain(TWO)
    }

    @Test
    fun `a failed reload after a refusal keeps checkout closed until the cart arrives`() = runTest {
        val store = refused(refusal("price_changed"))
        host.last.offline()
        host.last.reply(shopJson())
        assertFalse(store.value.canCheckout)

        store.reload()
        host.last.reply(TWO)

        assertTrue(store.value.canCheckout)
    }

    @Test
    fun `a cart that changes under the confirm step closes it`() = runTest {
        val store = cart()
        store.startCheckout()
        store.reload()
        host.last.reply(TWO)
        assertIs<Checkout.Confirm>(store.value.checkout)

        store.reload()
        host.last.reply(cartJson(rewardJson(1, price = 450), rewardJson(2), total = 550))

        assertNull(store.value.checkout)
        assertEquals(Notice.CART_CHANGED, store.value.notice)
        assertTrue(posts.isEmpty())
    }

    @Test
    fun `a saved order comes back as unknown and resends the same request`() = runTest {
        val first = confirmed()
        val body = host.last.body
        val saved = encodeOrder(assertIs<Checkout.Sending>(first.value.checkout).order)

        val store = RewardsStore(host, callbacks, Screen.SHOP, pageScope(), decodeOrder(saved))

        assertEquals(Screen.CART, store.value.screen)
        assertEquals("Card 1", assertIs<Checkout.Unknown>(store.value.checkout).order.items.first().name)
        store.retryCheckout()
        assertEquals(body, host.last.body)
        assertNull(decodeOrder(null))
        assertNull(decodeOrder("{}"))
    }

    @Test
    fun `refusal texts name the items and say nothing was charged`() {
        val en = RewardsStrings.of("en")
        val vi = RewardsStrings.of("vi")
        RefusalReason.entries.forEach {
            assertTrue("Nothing was charged." in en.refusal(Refusal(it)))
            assertTrue("chưa bị trừ" in vi.refusal(Refusal(it)))
        }
        val many = Refusal(RefusalReason.OUT_OF_STOCK, names = listOf("A", "B", "C", "D", "E"))
        assertTrue("A, B, C and 2 more" in en.refusal(many))
        val poor = Refusal(RefusalReason.INSUFFICIENT_CREDIT, balance = 40, required = 575)
        assertTrue("cần 575 credit, bạn có 40 credit" in vi.refusal(poor))
    }
}
