package com.shengeng.wanxiangqi.strategy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DecisionEngineTest {

    private val comp = Comp(
        "test",
        listOf(
            HeroWeight("后羿", cost = 3, weight = 10, core = true),
            HeroWeight("廉颇", cost = 1, weight = 6),
        )
    )
    private val engine = DecisionEngine(comp)

    @Test
    fun `buys core hero when affordable`() {
        val state = GameState(
            gold = 60, level = 7, round = 15, health = 80,
            shop = listOf(ShopCard(0, "后羿", 3), ShopCard(1, "不知火舞", 4)),
        )
        val actions = engine.decide(state)
        assertEquals(listOf(Action.Buy(0, "后羿", 3)), actions)
    }

    @Test
    fun `holds gold to keep interest when shop is useless`() {
        val state = GameState(
            gold = 50, level = 6, round = 12, health = 90,
            shop = listOf(ShopCard(0, "不知火舞", 4)),
        )
        assertEquals(listOf(Action.Hold), engine.decide(state))
    }

    @Test
    fun `low health spends below interest line`() {
        val state = GameState(
            gold = 20, level = 7, round = 20, health = 25,
            shop = listOf(ShopCard(2, "后羿", 3)),
            owned = mapOf("后羿" to 2), // 差一张二星
        )
        val actions = engine.decide(state)
        assertTrue(actions.first() is Action.Buy)
    }

    @Test
    fun `never buys off-comp heroes`() {
        val state = GameState(
            gold = 99, level = 9, round = 30, health = 50,
            shop = listOf(ShopCard(0, "不知火舞", 4), ShopCard(1, null, 0)),
        )
        assertTrue(engine.decide(state).none { it is Action.Buy })
    }
}
