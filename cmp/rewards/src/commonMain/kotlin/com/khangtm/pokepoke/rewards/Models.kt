package com.khangtm.pokepoke.rewards

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

// Model của api.md §18.1, §18.2. Đọc dễ dãi: field lạ bỏ qua, độ hiếm lạ coi là thường,
// một món hỏng (thiếu id / giá) chỉ bị bỏ, không làm hỏng cả danh sách.

internal enum class Rarity { COMMON, RARE, ULTRA_RARE }

internal data class Reward(
    val id: Int,
    val name: String,
    val rarity: Rarity,
    val imageUrl: String?,
    val price: Int,
    val finalPrice: Int,
    val stock: Int,
    val available: Boolean,
    val owned: Boolean,
    val inCart: Boolean,
)

internal enum class RewardStatus { AVAILABLE, IN_CART, SOLD_OUT, OWNED, UNAVAILABLE }

/** Trạng thái hiện trên thẻ; một món có thể vừa hết hàng vừa đang trong giỏ (xem [Reward.inCart]). */
internal val Reward.status: RewardStatus
    get() = when {
        owned -> RewardStatus.OWNED
        !available -> RewardStatus.UNAVAILABLE
        stock <= 0 -> RewardStatus.SOLD_OUT
        inCart -> RewardStatus.IN_CART
        else -> RewardStatus.AVAILABLE
    }

/** Đổi được: chỉ những món này được server tính vào tổng. Món hết hàng vẫn thêm vào giỏ được. */
internal val Reward.redeemable: Boolean
    get() = available && !owned && stock > 0

internal data class Shop(val items: List<Reward>, val discountPercent: Int, val creditBalance: Int)

internal data class Cart(
    val items: List<Reward>,
    val totalPrice: Int,
    val totalFinalPrice: Int,
    val discountPercent: Int,
    val creditBalance: Int,
)

internal fun parseShop(body: String?): Shop? {
    val json = parseObject(body) ?: return null
    val items = json["items"] as? JsonArray ?: return null
    return Shop(
        items = items.mapNotNull(::parseReward),
        discountPercent = json.int("discountPercent") ?: 0,
        creditBalance = json.int("creditBalance") ?: return null,
    )
}

internal fun parseCart(body: String?): Cart? {
    val json = parseObject(body) ?: return null
    val items = json["items"] as? JsonArray ?: return null
    return Cart(
        items = items.mapNotNull { parseReward((it as? JsonObject)?.get("reward"))?.copy(inCart = true) },
        totalPrice = json.int("totalPrice") ?: return null,
        totalFinalPrice = json.int("totalFinalPrice") ?: return null,
        discountPercent = json.int("discountPercent") ?: 0,
        creditBalance = json.int("creditBalance") ?: return null,
    )
}

/** `error.code` của api.md §7. */
internal fun parseErrorCode(body: String?): String? = (parseObject(body)?.get("error") as? JsonObject)?.string("code")

private fun parseObject(body: String?): JsonObject? = try {
    body?.let { Json.parseToJsonElement(it) as? JsonObject }
} catch (e: SerializationException) {
    null
}

private fun parseReward(element: JsonElement?): Reward? {
    val json = element as? JsonObject ?: return null
    val price = json.int("price") ?: return null
    return Reward(
        id = json.int("id") ?: return null,
        name = json.string("name").orEmpty(),
        rarity = when (json.string("rarity")) {
            "rare" -> Rarity.RARE
            "ultra_rare" -> Rarity.ULTRA_RARE
            else -> Rarity.COMMON
        },
        imageUrl = json.string("imageUrl"),
        price = price,
        finalPrice = json.int("finalPrice") ?: price,
        stock = json.int("stock") ?: 0,
        available = json.boolean("available") ?: true,
        owned = json.boolean("owned") ?: false,
        inCart = json.boolean("inCart") ?: false,
    )
}

private fun JsonObject.primitive(key: String) = this[key] as? JsonPrimitive

private fun JsonObject.int(key: String) = primitive(key)?.intOrNull

private fun JsonObject.boolean(key: String) = primitive(key)?.booleanOrNull

private fun JsonObject.string(key: String) = primitive(key)?.takeIf { it.isString }?.contentOrNull
