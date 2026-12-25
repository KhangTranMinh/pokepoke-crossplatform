package com.khangtm.pokepoke.rewards

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

internal fun rewardJson(
    id: Int,
    price: Int = 100,
    finalPrice: Int = price,
    stock: Int = 3,
    available: Boolean = true,
    owned: Boolean = false,
    inCart: Boolean = false,
    rarity: String = "common",
) = """{"id":$id,"name":"Card $id","rarity":"$rarity","imageUrl":"https://x/$id.png","price":$price,""" +
    """"finalPrice":$finalPrice,"stock":$stock,"available":$available,"owned":$owned,"inCart":$inCart}"""

internal fun shopJson(vararg items: String, balance: Int = 520, discount: Int = 0) =
    """{"items":[${items.joinToString(",")}],"discountPercent":$discount,"creditBalance":$balance}"""

internal fun cartJson(vararg items: String, total: Int = 0, finalTotal: Int = total, balance: Int = 520) =
    """{"items":[${items.joinToString(",") { """{"reward":$it,"addedAt":"2027-01-10T08:00:00Z"}""" }}],""" +
        """"totalPrice":$total,"totalFinalPrice":$finalTotal,"discountPercent":0,"creditBalance":$balance}"""

internal fun ok(body: String) = HostResponse(200, body)

internal fun errorResponse(status: Int, code: String) = HostResponse(status, """{"error":{"code":"$code"}}""")

/** App chính giả: mỗi request chờ tới khi test trả lời. */
internal class FakeHost : HostApi {
    class Request(val method: String, val path: String, val body: String? = null) {
        val response = CompletableDeferred<HostResponse>()
        var cancelled = false

        fun reply(response: HostResponse) {
            this.response.complete(response)
        }

        fun reply(body: String) = reply(ok(body))

        fun offline() {
            response.completeExceptionally(HostNetworkException())
        }
    }

    val requests = mutableListOf<Request>()
    val sent get() = requests.map { "${it.method} ${it.path}" }
    val last get() = requests.last()

    override suspend fun send(method: String, path: String, body: String?): HostResponse {
        val request = Request(method, path, body)
        requests += request
        try {
            return request.response.await()
        } finally {
            if (!request.response.isCompleted) request.cancelled = true
        }
    }
}

internal class FakeCallbacks : HostCallbacks {
    val events = mutableListOf<String>()

    override fun onClose() {
        events += "close"
    }

    override fun onOpenTopup() {
        events += "topup"
    }

    override fun onCreditChanged(balance: Int) {
        events += "credit $balance"
    }

    override fun onScreenViewed(screen: String) {
        events += "screen $screen"
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.pageScope() = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + SupervisorJob())
