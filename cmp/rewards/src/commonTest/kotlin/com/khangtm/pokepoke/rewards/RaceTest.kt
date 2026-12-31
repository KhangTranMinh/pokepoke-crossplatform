package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Backend giả có kho chung cho nhiều user: còn hàng, số dư, đơn theo `checkoutId` (docs backend). */
private class Backend(var stock: Int) {
    private val price = 500
    var orders = 0

    inner class User(var balance: Int = 600) : HostApi {
        var owned = false
        /** Server xử lý xong nhưng response không tới. */
        var loseNextAnswer = false
        private val done = mutableMapOf<String, Int>()

        private fun reward() = rewardJson(1, price = price, stock = stock, owned = owned, inCart = !owned)

        private fun cart() = if (owned) {
            cartJson(balance = balance)
        } else {
            cartJson(reward(), total = if (stock > 0) price else 0, balance = balance)
        }

        override suspend fun send(method: String, path: String, body: String?): HostResponse {
            if (path == "v1/me/cart") return ok(cart())
            if (path == "v1/rewards") return ok(shopJson(reward(), balance = balance))
            val json = Json.parseToJsonElement(body!!).jsonObject
            val id = json.getValue("checkoutId").jsonPrimitive.content
            val rewardId = json.getValue("items").jsonArray.single().jsonObject.getValue("rewardId").jsonPrimitive.int
            val order = done[id] ?: when {
                stock == 0 -> return refusal("reward_out_of_stock", rewardId)
                owned -> return refusal("reward_owned", rewardId)
                else -> {
                    stock--
                    balance -= price
                    owned = true
                    (++orders).also { done[id] = it }
                }
            }
            if (loseNextAnswer) {
                loseNextAnswer = false
                throw HostNetworkException()
            }
            return ok(
                """{"orderId":$order,"items":[{"rewardId":1,"finalPrice":$price}],""" +
                    """"totalFinalPrice":$price,"creditBalance":$balance}""",
            )
        }

        private fun refusal(code: String, rewardId: Int) =
            HostResponse(409, """{"error":{"code":"$code","rewardIds":[$rewardId]}}""")
    }
}

class RaceTest {
    private fun TestScope.confirmStep(user: HostApi, callbacks: HostCallbacks) =
        RewardsStore(user, callbacks, Screen.CART, pageScope()).also {
            it.onShown()
            it.startCheckout()
            assertIs<Checkout.Confirm>(it.state.value.checkout)
        }

    @Test
    fun `two people race for the last item`() = runTest {
        val backend = Backend(stock = 1)
        val winner = backend.User()
        val loser = backend.User()
        val loserCallbacks = FakeCallbacks()
        val first = confirmStep(winner, FakeCallbacks())
        val second = confirmStep(loser, loserCallbacks)

        first.confirmCheckout()
        second.confirmCheckout()

        assertIs<Checkout.Done>(first.state.value.checkout)
        assertEquals(100, winner.balance)
        val state = second.state.value
        assertNull(state.checkout)
        assertEquals(RefusalReason.OUT_OF_STOCK, state.refusal?.reason)
        assertEquals(setOf(1), state.refusal?.rewardIds)
        assertEquals(RewardStatus.SOLD_OUT, state.cart.data!!.items.single().status)
        assertFalse(state.canCheckout)
        assertEquals(600, loser.balance)
        assertEquals(listOf("screen cart", "credit 600"), loserCallbacks.events)
        assertEquals(1, backend.orders)
    }

    @Test
    fun `winning the last item with a lost answer charges once`() = runTest {
        val backend = Backend(stock = 1)
        val user = backend.User().apply { loseNextAnswer = true }
        val callbacks = FakeCallbacks()
        val store = confirmStep(user, callbacks)

        store.confirmCheckout()
        assertIs<Checkout.Unknown>(store.state.value.checkout)
        store.retryCheckout()

        assertIs<Checkout.Done>(store.state.value.checkout)
        assertEquals(100, user.balance)
        assertEquals(1, backend.orders)
        assertEquals("credit 100", callbacks.events.last())
    }
}
