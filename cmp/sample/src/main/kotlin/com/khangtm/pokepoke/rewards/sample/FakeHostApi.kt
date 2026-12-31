package com.khangtm.pokepoke.rewards.sample

import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostNetworkException
import com.khangtm.pokepoke.rewards.HostResponse
import kotlinx.coroutines.delay
import org.json.JSONObject

internal enum class FakeMode {
    NORMAL, EMPTY, OFFLINE, ERROR, CART_FULL, NOT_FOUND, OWNED,

    // Chỉ ảnh hưởng tới checkout.
    SOLD_OUT, UNAVAILABLE, ALREADY_OWNED, PRICE_CHANGED, NO_CREDIT, LOST_ANSWER,
}

private class FakeReward(
    val id: Int,
    val name: String,
    val rarity: String,
    val price: Int,
    val stock: Int,
    val owned: Boolean = false,
    val available: Boolean = true,
)

/** Giả lập app chính và docs backend: trả lời sau 1 giây, không gọi API. Giỏ và đơn còn suốt tiến trình. */
internal object FakeHostApi : HostApi {
    var mode = FakeMode.NORMAL
    var discountPercent = 0

    private val rewards = listOf(
        FakeReward(8, "Charizard", "ultra_rare", 500, stock = 3),
        FakeReward(7, "Pikachu", "common", 100, stock = 12),
        FakeReward(6, "Mewtwo", "rare", 300, stock = 0),
        FakeReward(5, "Blastoise", "rare", 300, stock = 2, owned = true),
        FakeReward(4, "Gardevoir ex Special Illustration Rare, a very long name", "secret", 300, stock = 1),
        FakeReward(3, "Venusaur", "rare", 300, stock = 4),
        FakeReward(2, "Snorlax", "common", 100, stock = 7),
        // Đã tắt trên dashboard: chỉ còn thấy trong giỏ.
        FakeReward(1, "Eevee", "common", 100, stock = 5, available = false),
    )

    private val cart = mutableListOf(1, 5, 6, 7)
    private val redeemed = mutableSetOf<Int>()
    private val orders = mutableMapOf<String, String>()
    private var balance = 520

    override suspend fun send(method: String, path: String, body: String?): HostResponse {
        delay(1_000)
        when (mode) {
            FakeMode.OFFLINE -> throw HostNetworkException()
            FakeMode.ERROR -> return HostResponse(500, null)
            else -> Unit
        }
        val id = path.removePrefix("v1/me/cart/items/").toIntOrNull()
        return when {
            method == "GET" && path == "v1/rewards" -> ok(shopJson())
            method == "GET" && path == "v1/me/cart" -> ok(cartJson())
            method == "PUT" && id != null -> put(id)
            method == "POST" && path == "v1/me/checkout" -> checkout(JSONObject(body.orEmpty()))
            method == "DELETE" && id != null -> {
                cart.remove(id)
                ok(cartJson())
            }
            else -> HostResponse(404, null)
        }
    }

    private fun checkout(request: JSONObject): HostResponse {
        val checkoutId = request.getString("checkoutId")
        val lines = request.getJSONArray("items")
        val ids = (0 until lines.length()).map { lines.getJSONObject(it).getInt("rewardId") }
        orders[checkoutId]?.let { return ok(receipt(it)) }
        val refused = when (mode) {
            FakeMode.SOLD_OUT -> "reward_out_of_stock"
            FakeMode.UNAVAILABLE -> "reward_unavailable"
            FakeMode.ALREADY_OWNED -> "reward_owned"
            FakeMode.PRICE_CHANGED -> "price_changed"
            else -> null
        }
        if (refused != null) return HostResponse(409, """{"error":{"code":"$refused","rewardIds":[${ids.first()}]}}""")
        val bought = ids.map { id -> rewards.first { it.id == id } }
        val total = bought.sumOf(::finalPrice)
        if (mode == FakeMode.NO_CREDIT || total > balance) {
            val left = if (mode == FakeMode.NO_CREDIT) 40 else balance
            return HostResponse(409, """{"error":{"code":"insufficient_credit","balance":$left,"required":$total}}""")
        }
        balance -= total
        redeemed += ids
        cart.removeAll(ids)
        val items = bought.sortedBy { it.id }.joinToString(",") { """{"rewardId":${it.id},"finalPrice":${finalPrice(it)}}""" }
        val order = """"orderId":${orders.size + 1},"items":[$items],"totalFinalPrice":$total"""
        orders[checkoutId] = order
        // Đơn đã tạo nhưng response mất: gửi lại cùng mã thì nhận đúng đơn.
        if (mode == FakeMode.LOST_ANSWER) throw HostNetworkException()
        return ok(receipt(order))
    }

    private fun receipt(order: String) = """{$order,"creditBalance":$balance}"""

    private fun owned(reward: FakeReward) = reward.owned || reward.id in redeemed

    private fun put(id: Int): HostResponse = when {
        id in cart -> ok(cartJson())
        mode == FakeMode.CART_FULL -> error(409, "cart_full")
        mode == FakeMode.NOT_FOUND -> error(404, "not_found")
        mode == FakeMode.OWNED -> error(409, "reward_owned")
        else -> {
            cart.add(0, id)
            ok(cartJson())
        }
    }

    private fun ok(body: String) = HostResponse(200, body)

    private fun error(status: Int, code: String) = HostResponse(status, """{"error":{"code":"$code"}}""")

    private fun finalPrice(reward: FakeReward) = reward.price * (100 - discountPercent) / 100

    private fun json(reward: FakeReward) =
        """{"id":${reward.id},"name":"${reward.name}","rarity":"${reward.rarity}",""" +
            """"imageUrl":"https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${reward.id}.png",""" +
            """"price":${reward.price},"finalPrice":${finalPrice(reward)},"stock":${reward.stock},""" +
            """"available":${reward.available},"owned":${owned(reward)},"inCart":${reward.id in cart}}"""

    private fun shopJson(): String {
        val items = if (mode == FakeMode.EMPTY) emptyList() else rewards.filter { it.available }
        return """{"items":[${items.joinToString(",", transform = ::json)}],""" +
            """"discountPercent":$discountPercent,"creditBalance":$balance}"""
    }

    private fun cartJson(): String {
        val items = if (mode == FakeMode.EMPTY) emptyList() else cart.map { id -> rewards.first { it.id == id } }
        val redeemable = items.filter { it.available && !owned(it) && it.stock > 0 }
        val entries = items.joinToString(",") { """{"reward":${json(it)},"addedAt":"2027-01-10T08:00:00Z"}""" }
        return """{"items":[$entries],"totalPrice":${redeemable.sumOf { it.price }},""" +
            """"totalFinalPrice":${redeemable.sumOf(::finalPrice)},""" +
            """"discountPercent":$discountPercent,"creditBalance":$balance}"""
    }
}
