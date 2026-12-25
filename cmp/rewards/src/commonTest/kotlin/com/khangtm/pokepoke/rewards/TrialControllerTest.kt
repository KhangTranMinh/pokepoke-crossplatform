package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class TrialControllerTest {
    private val calls = mutableListOf<Triple<String, String, String?>>()
    private var cancelled = 0
    private var closed = 0

    private val callbacks = object : HostCallbacks {
        override fun onClose() {
            closed++
        }

        override fun onOpenTopup() = Unit
        override fun onCreditChanged(balance: Int) = Unit
        override fun onScreenViewed(screen: String) = Unit
    }

    private fun api(respond: suspend () -> HostResponse) = object : HostApi {
        override suspend fun send(method: String, path: String, body: String?): HostResponse {
            calls += Triple(method, path, body)
            return respond()
        }
    }

    private val hanging = api {
        try {
            awaitCancellation()
        } finally {
            cancelled++
        }
    }

    private fun TestScope.pageScope() = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())

    private fun TestScope.stateAfterLoad(hostApi: HostApi): FeaturesState {
        val controller = TrialController(hostApi, pageScope())
        controller.loadFeatures()
        return controller.features.value
    }

    @Test
    fun `calls v1 features and shows the status`() = runTest {
        assertEquals(FeaturesState.Status(200), stateAfterLoad(api { HostResponse(200, "{}") }))
        assertEquals(listOf(Triple<String, String, String?>("GET", "v1/features", null)), calls)
    }

    @Test
    fun `http error status is shown like any status`() = runTest {
        assertEquals(FeaturesState.Status(503), stateAfterLoad(api { HostResponse(503, null) }))
    }

    @Test
    fun `no network shows offline`() = runTest {
        assertEquals(FeaturesState.Offline, stateAfterLoad(api { throw HostNetworkException() }))
    }

    @Test
    fun `unexpected host error shows failed`() = runTest {
        assertEquals(FeaturesState.Failed, stateAfterLoad(api { throw IllegalArgumentException("path") }))
    }

    @Test
    fun `second tap while loading does not send again`() = runTest {
        val scope = pageScope()
        val controller = TrialController(hanging, scope)

        controller.loadFeatures()
        controller.loadFeatures()

        assertEquals(1, calls.size)
        assertEquals(FeaturesState.Loading, controller.features.value)
        scope.cancel()
    }

    @Test
    fun `close cancels the running request and tells the host`() = runTest {
        val controller = TrialController(hanging, pageScope())
        controller.loadFeatures()

        controller.close(callbacks)

        assertEquals(1, cancelled)
        assertEquals(1, closed)
    }

    @Test
    fun `leaving the page cancels the running request`() = runTest {
        val scope = pageScope()
        TrialController(hanging, scope).loadFeatures()

        scope.cancel()

        assertTrue(cancelled == 1)
    }
}
