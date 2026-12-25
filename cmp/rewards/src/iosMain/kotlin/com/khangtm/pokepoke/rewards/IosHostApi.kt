package com.khangtm.pokepoke.rewards

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine

// Swift cài đặt IosHostApi thay cho HostApi: `suspend` xuất sang Swift không báo được việc hủy,
// nên không hủy được request đang chạy (docs/host-api.md, mục iOS).

interface IosHostApi {
    /** Gọi đúng một hàm của [completion] khi xong. Trả về handle để trang hủy request. */
    fun send(method: String, path: String, body: String?, completion: HostCompletion): HostRequest
}

interface HostRequest {
    fun cancel()
}

class HostCompletion internal constructor(private val continuation: CancellableContinuation<HostResponse>) {
    fun success(status: Int, body: String?) {
        if (continuation.isActive) continuation.resume(HostResponse(status, body))
    }

    fun networkError() {
        if (continuation.isActive) continuation.resumeWithException(HostNetworkException())
    }

    fun failure(message: String) {
        if (continuation.isActive) continuation.resumeWithException(IllegalStateException(message))
    }
}

internal fun IosHostApi.asHostApi(): HostApi {
    val ios = this
    return object : HostApi {
        override suspend fun send(method: String, path: String, body: String?): HostResponse =
            suspendCancellableCoroutine { continuation ->
                val request = ios.send(method, path, body, HostCompletion(continuation))
                continuation.invokeOnCancellation { request.cancel() }
            }
    }
}
