package com.khangtm.pokepoke.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ModelsTest {
    @Test
    fun `unknown rarity and extra fields do not fail the list`() {
        val item = """{"id":1,"price":100,"rarity":"secret","shiny":{"a":[1]},"name":"Mew"}"""
        val shop = parseShop("""{"items":[$item],"creditBalance":5,"banner":"x"}""")!!

        assertEquals(Rarity.COMMON, shop.items.single().rarity)
        assertEquals(100, shop.items.single().finalPrice)
        assertEquals(0, shop.discountPercent)
    }

    @Test
    fun `a broken item is dropped and the others stay`() {
        val shop = parseShop(shopJson("""{"name":"no id"}""", "7", rewardJson(2)))!!

        assertEquals(listOf(2), shop.items.map { it.id })
    }

    @Test
    fun `an unreadable body is not a list`() {
        assertNull(parseShop(null))
        assertNull(parseShop("<html>"))
        assertNull(parseShop("""{"items":[]}"""))
        assertNull(parseCart(shopJson()))
    }

    @Test
    fun `every card state is told apart`() {
        fun status(json: String) = parseShop(shopJson(json))!!.items.single().status

        assertEquals(RewardStatus.AVAILABLE, status(rewardJson(1)))
        assertEquals(RewardStatus.IN_CART, status(rewardJson(1, inCart = true)))
        assertEquals(RewardStatus.SOLD_OUT, status(rewardJson(1, stock = 0, inCart = true)))
        assertEquals(RewardStatus.UNAVAILABLE, status(rewardJson(1, stock = 0, available = false)))
        assertEquals(RewardStatus.OWNED, status(rewardJson(1, stock = 0, available = false, owned = true)))
    }
}
