package com.khangtm.pokepoke.rewards.sample

import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostNetworkException
import com.khangtm.pokepoke.rewards.HostResponse
import kotlinx.coroutines.delay

internal enum class FakeMode { NORMAL, EMPTY, OFFLINE, ERROR, CART_FULL, NOT_FOUND, OWNED }

private class FakeReward(
    val id: Int,
    val name: String,
    val rarity: String,
    val price: Int,
    val stock: Int,
    val owned: Boolean = false,
    val available: Boolean = true,
)

/** Giả lập app chính và api.md §18: trả lời sau 1 giây, không gọi API. Giỏ còn suốt tiến trình. */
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
            method == "DELETE" && id != null -> {
                cart.remove(id)
                ok(cartJson())
            }
            else -> HostResponse(404, null)
        }
    }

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
            """"available":${reward.available},"owned":${reward.owned},"inCart":${reward.id in cart}}"""

    private fun shopJson(): String {
        val items = if (mode == FakeMode.EMPTY) emptyList() else rewards.filter { it.available }
        return """{"items":[${items.joinToString(",", transform = ::json)}],""" +
            """"discountPercent":$discountPercent,"creditBalance":520}"""
    }

    private fun cartJson(): String {
        val items = if (mode == FakeMode.EMPTY) emptyList() else cart.map { id -> rewards.first { it.id == id } }
        val redeemable = items.filter { it.available && !it.owned && it.stock > 0 }
        val entries = items.joinToString(",") { """{"reward":${json(it)},"addedAt":"2027-01-10T08:00:00Z"}""" }
        return """{"items":[$entries],"totalPrice":${redeemable.sumOf { it.price }},""" +
            """"totalFinalPrice":${redeemable.sumOf(::finalPrice)},""" +
            """"discountPercent":$discountPercent,"creditBalance":520}"""
    }
}
