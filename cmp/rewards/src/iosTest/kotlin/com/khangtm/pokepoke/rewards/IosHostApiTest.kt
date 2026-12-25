package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class IosHostApiTest {
    private var cancels = 0

    private fun host(onSend: (HostCompletion) -> Unit) = object : IosHostApi {
        override fun send(method: String, path: String, body: String?, completion: HostCompletion): HostRequest {
            onSend(completion)
            return object : HostRequest {
                override fun cancel() {
                    cancels++
                }
            }
        }
    }.asHostApi()

    @Test
    fun `success returns the response once`() = runTest {
        val api = host {
            it.success(404, "x")
            it.success(200, null)
        }

        assertEquals(HostResponse(404, "x"), api.send("GET", "v1/features", null))
        assertEquals(0, cancels)
    }

    @Test
    fun `network error throws HostNetworkException`() = runTest {
        val api = host { it.networkError() }

        assertFailsWith<HostNetworkException> { api.send("GET", "v1/features", null) }
    }

    @Test
    fun `failure throws`() = runTest {
        val api = host { it.failure("path") }

        assertFailsWith<IllegalStateException> { api.send("GET", "v1/nope", null) }
    }

    @Test
    fun `cancelling the caller cancels the host request and ignores a late result`() = runTest {
        var completion: HostCompletion? = null
        val api = host { completion = it }
        val job = launch { api.send("GET", "v1/features", null) }
        runCurrent()

        job.cancel()
        runCurrent()
        completion?.success(200, null)

        assertEquals(1, cancels)
    }
}
