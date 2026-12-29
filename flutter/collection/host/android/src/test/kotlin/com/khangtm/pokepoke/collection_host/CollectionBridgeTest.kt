@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.khangtm.pokepoke.collection_host

import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher

private class FakeResult : MethodChannel.Result {
    val replies = mutableListOf<String>()
    var value: Any? = null

    override fun success(result: Any?) {
        value = result
        replies += "success"
    }

    override fun error(errorCode: String, errorMessage: String?, errorDetails: Any?) {
        replies += "error:$errorCode"
    }

    override fun notImplemented() {
        replies += "notImplemented"
    }
}

private class Host(var send: suspend () -> CollectionHostResponse = { CollectionHostResponse(200, "{}") }) :
    CollectionHostApi, CollectionCallbacks {
    val requests = mutableListOf<Triple<String, String, String?>>()
    val events = mutableListOf<String>()

    override suspend fun send(method: String, path: String, body: String?): CollectionHostResponse {
        requests += Triple(method, path, body)
        return send.invoke()
    }

    override fun onClose() {
        events += "close"
    }

    override fun onScreenViewed(screen: String) {
        events += "viewed:$screen"
    }
}

class CollectionBridgeTest {
    private val colors = CollectionColors(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)
    private val host = Host()
    private val scope = CoroutineScope(Job() + UnconfinedTestDispatcher())
    private val back = mutableListOf<Boolean>()
    private val bridge = CollectionBridge(scope, host, { CollectionConfig("vi", true, colors) }, { host }) { back += it }

    private fun call(method: String, arguments: Any? = null) =
        FakeResult().also { bridge.onMethodCall(MethodCall(method, arguments), it) }

    private fun send() = call("send", mapOf("method" to "GET", "path" to "v1/me/rewards", "body" to null))

    @Test
    fun `ready answers with the config`() {
        assertEquals(
            mapOf("language" to "vi", "darkTheme" to true, "colors" to mapOf(
                "background" to 1, "surface" to 2, "inset" to 3, "text" to 4, "muted" to 5, "outline" to 6,
                "accent" to 7, "onAccent" to 8, "container" to 9, "onContainer" to 10, "gold" to 11, "error" to 12,
            ), "startPath" to "collection", "showBadge" to false),
            call("ready").value,
        )
    }

    @Test
    fun `send passes the request and returns status and body`() {
        val result = send()
        assertEquals(listOf<Triple<String, String, String?>>(Triple("GET", "v1/me/rewards", null)), host.requests)
        assertEquals(mapOf("status" to 200, "body" to "{}"), result.value)
    }

    @Test
    fun `network error is told apart from other errors`() {
        host.send = { throw CollectionNetworkException() }
        assertEquals(listOf("error:network"), send().replies)
        host.send = { throw IllegalArgumentException("not allowed") }
        assertEquals(listOf("error:failure"), send().replies)
        host.send = { throw CancellationException("host gave up") }
        assertEquals(listOf("error:failure"), send().replies)
    }

    @Test
    fun `closing cancels the running request without answering`() {
        val cancelled = CompletableDeferred<Unit>()
        host.send = {
            try {
                awaitCancellation()
            } finally {
                cancelled.complete(Unit)
            }
        }
        val result = send()
        scope.cancel()
        assertTrue(cancelled.isCompleted)
        assertEquals(emptyList(), result.replies)
    }

    @Test
    fun `malformed calls are refused`() {
        assertEquals(listOf("error:failure"), call("send", mapOf("path" to 3)).replies)
        assertEquals(listOf("error:failure"), call("send").replies)
        assertEquals(listOf("notImplemented"), call("openTopup").replies)
        call("screenViewed", "nope")
        assertEquals(emptyList(), host.requests)
        assertEquals(emptyList(), host.events)
    }

    @Test
    fun `callbacks and back state reach the app`() {
        call("screenViewed", mapOf("screen" to "collection"))
        call("close")
        call("canGoBack", mapOf("value" to true))
        call("canGoBack", mapOf("value" to "yes"))
        assertEquals(listOf("viewed:collection", "close"), host.events)
        assertEquals(listOf(true, false), back)
    }
}
