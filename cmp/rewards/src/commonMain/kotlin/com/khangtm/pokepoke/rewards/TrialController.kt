package com.khangtm.pokepoke.rewards

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface FeaturesState {
    data object Idle : FeaturesState
    data object Loading : FeaturesState
    data class Status(val code: Int) : FeaturesState
    data object Offline : FeaturesState
    data object Failed : FeaturesState
}

/** Phần không phải giao diện của màn thử. [scope] bị hủy khi trang rời màn hình, kéo theo request đang chạy. */
internal class TrialController(
    private val hostApi: HostApi,
    private val scope: CoroutineScope,
) {
    private val _features = MutableStateFlow<FeaturesState>(FeaturesState.Idle)
    val features: StateFlow<FeaturesState> = _features.asStateFlow()

    private var request: Job? = null

    fun loadFeatures() {
        if (request?.isActive == true) return
        _features.value = FeaturesState.Loading
        request = scope.launch {
            _features.value = try {
                FeaturesState.Status(hostApi.send("GET", "v1/features", null).status)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HostNetworkException) {
                FeaturesState.Offline
            } catch (e: Exception) {
                FeaturesState.Failed
            }
        }
    }

    fun close(callbacks: HostCallbacks) {
        request?.cancel()
        callbacks.onClose()
    }
}

internal fun screenName(startPath: String): String = if (startPath == "rewards/cart") "cart" else "rewards"
