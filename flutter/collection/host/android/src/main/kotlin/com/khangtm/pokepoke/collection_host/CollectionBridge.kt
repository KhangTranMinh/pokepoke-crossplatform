package com.khangtm.pokepoke.collection_host

import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

internal const val CHANNEL_NAME = "com.khangtm.pokepoke/collection/v2"

/** Phía native của kênh (docs/host-api.md). [scope] bị hủy thì mọi request đang chạy bị hủy. */
internal class CollectionBridge(
    private val scope: CoroutineScope,
    private val hostApi: CollectionHostApi,
    private val config: () -> CollectionConfig,
    private val callbacks: () -> CollectionCallbacks,
    private val onCanGoBack: (Boolean) -> Unit,
) : MethodChannel.MethodCallHandler {

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "ready" -> result.success(config().toMap())
            "send" -> send(call, result)
            "close" -> {
                callbacks().onClose()
                result.success(null)
            }
            "screenViewed" -> {
                call.string("screen")?.let { callbacks().onScreenViewed(it) }
                result.success(null)
            }
            "canGoBack" -> {
                onCanGoBack(call.argument<Boolean>("value") == true)
                result.success(null)
            }
            else -> result.notImplemented()
        }
    }

    private fun send(call: MethodCall, result: MethodChannel.Result) {
        val method = call.string("method")
        val path = call.string("path")
        if (method == null || path == null) {
            result.error("failure", "Malformed send", null)
            return
        }
        val body = call.string("body")
        scope.launch {
            val response = try {
                hostApi.send(method, path, body)
            } catch (e: CollectionNetworkException) {
                result.error("network", null, null)
                return@launch
            } catch (e: CancellationException) {
                // Trang đóng thì thôi; app chính tự hủy request thì trang vẫn cần câu trả lời.
                currentCoroutineContext().ensureActive()
                result.error("failure", "Cancelled", null)
                return@launch
            } catch (e: Exception) {
                result.error("failure", e.javaClass.simpleName, null)
                return@launch
            }
            result.success(mapOf("status" to response.status, "body" to response.body))
        }
    }

    private fun MethodCall.string(key: String): String? =
        (arguments as? Map<*, *>)?.get(key) as? String
}

internal fun CollectionConfig.toMap(): Map<String, Any?> = mapOf(
    "language" to language,
    "darkTheme" to darkTheme,
    "colors" to colors.toMap(),
    "startPath" to startPath,
    "showBadge" to showBadge,
)
