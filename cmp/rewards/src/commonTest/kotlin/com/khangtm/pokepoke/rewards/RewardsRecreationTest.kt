package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.Composition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.retain.LocalRetainedValuesStore
import androidx.compose.runtime.retain.ManagedRetainedValuesStore
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

/** Chạy `rememberRewardsStore` trong composition thật (không giao diện), như khi Android tạo lại màn hình. */
class RewardsRecreationTest {
    private class NoApplier : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) = Unit
        override fun insertBottomUp(index: Int, instance: Unit) = Unit
        override fun remove(index: Int, count: Int) = Unit
        override fun move(from: Int, to: Int, count: Int) = Unit
        override fun onClear() = Unit
    }

    private val retained = ManagedRetainedValuesStore().apply { onContentEnteredComposition() }

    private fun TestScope.compose(
        host: HostApi,
        callbacks: HostCallbacks,
        registry: SaveableStateRegistry = SaveableStateRegistry(null) { true },
        values: ManagedRetainedValuesStore = retained,
        onStore: (RewardsStore) -> Unit,
    ): Composition {
        val composition = Composition(NoApplier(), Recomposer(backgroundScope.coroutineContext))
        composition.setContent {
            CompositionLocalProvider(
                LocalRetainedValuesStore provides values,
                LocalSaveableStateRegistry provides registry,
            ) {
                onStore(rememberRewardsStore(host, callbacks, Screen.SHOP) { pageScope() })
            }
        }
        return composition
    }

    @Test
    fun `recreation keeps the state and the running request and uses the new host objects`() = runTest {
        val host = FakeHost()
        val oldCallbacks = FakeCallbacks()
        val newCallbacks = FakeCallbacks()
        var first: RewardsStore? = null
        var second: RewardsStore? = null
        val composition = compose(host, oldCallbacks) { first = it }
        assertNotNull(first).onShown()

        retained.onContentExitComposition()
        composition.dispose()
        compose(host, newCallbacks) { second = it }
        retained.onContentEnteredComposition()

        assertSame(first, second)
        assertNotNull(second).onShown()
        assertEquals(1, host.requests.size)
        host.last.reply(shopJson(rewardJson(1)))
        assertNotNull(second.state.value.shop.data)
        // Màn không báo lại; số dư báo qua callbacks mới.
        assertEquals(listOf("screen rewards"), oldCallbacks.events)
        assertEquals(listOf("credit 520"), newCallbacks.events)
    }

    @Test
    fun `removing the page for good cancels the running request`() = runTest {
        val host = FakeHost()
        var store: RewardsStore? = null
        val composition = compose(host, FakeCallbacks()) { store = it }
        assertNotNull(store).onShown()

        composition.dispose()

        assertTrue(host.last.cancelled)
    }

    @Test
    fun `recreation mid checkout keeps the order and finishes it`() = runTest {
        val host = FakeHost()
        var first: RewardsStore? = null
        var second: RewardsStore? = null
        val composition = compose(host, FakeCallbacks()) { first = it }
        assertNotNull(first).openCart()
        first.onShown()
        host.last.reply(cartJson(rewardJson(1), total = 100))
        first.startCheckout()
        first.confirmCheckout()

        retained.onContentExitComposition()
        composition.dispose()
        compose(host, FakeCallbacks()) { second = it }
        retained.onContentEnteredComposition()

        assertSame(first, second)
        assertIs<Checkout.Sending>(second!!.state.value.checkout)
        second.confirmCheckout()
        assertEquals(2, host.requests.size)
        assertFalse(host.last.cancelled)
        host.last.reply(
            """{"orderId":1,"items":[{"rewardId":1,"finalPrice":100}],"totalFinalPrice":100,"creditBalance":420}""",
        )
        assertIs<Checkout.Done>(second.state.value.checkout)
    }

    @Test
    fun `process death mid checkout restores the order with the same id`() = runTest {
        val host = FakeHost()
        var store: RewardsStore? = null
        val registry = SaveableStateRegistry(null) { true }
        val composition = compose(host, FakeCallbacks(), registry) { store = it }
        assertNotNull(store).openCart()
        store.onShown()
        host.last.reply(cartJson(rewardJson(1), total = 100))
        store.startCheckout()
        store.confirmCheckout()
        val body = host.last.body
        testScheduler.runCurrent()
        val saved = registry.performSave()
        composition.dispose()

        // Tiến trình mới: không còn gì được retain, chỉ còn state đã lưu.
        var restored: RewardsStore? = null
        compose(host, FakeCallbacks(), SaveableStateRegistry(saved) { true }, ManagedRetainedValuesStore()) {
            restored = it
        }

        assertIs<Checkout.Unknown>(assertNotNull(restored).state.value.checkout)
        restored.retryCheckout()
        assertEquals(body, host.last.body)
    }
}
