package com.shengeng.wanxiangqi.strategy

/**
 * 每回合决策：先买高分棋子（受可花金币上限约束），
 * 再决定升级或刷新；都没有则保利息 Hold。
 * 调用方执行完 Buy 后应重新截屏识别，再问下一轮决策，
 * 不要凭旧商店状态连点。
 */
class DecisionEngine(private val comp: Comp) {

    fun decide(state: GameState): List<Action> {
        val budget = EconomyPolicy.spendableGold(state)
        val scored = state.shop
            .map { it to ShopScorer.score(it, comp, state.owned) }
            .filter { it.second >= ShopScorer.BUY_THRESHOLD }
            .sortedByDescending { it.second }

        val buys = mutableListOf<Action.Buy>()
        var spent = 0
        for ((card, _) in scored) {
            val cost = if (card.cost > 0) card.cost else comp.find(card.heroName)?.cost ?: 0
            if (cost <= 0) continue
            if (spent + cost > budget && buys.isNotEmpty()) continue
            if (spent + cost > state.gold) continue
            // 残血时允许突破利息线买核心棋子
            if (spent + cost > budget && state.health > 35) continue
            buys += Action.Buy(card.slot, card.heroName!!, cost)
            spent += cost
            if (state.benchFull) break
        }
        if (buys.isNotEmpty()) return buys

        val bestScore = state.shop.maxOfOrNull { ShopScorer.score(it, comp, state.owned) } ?: 0
        return when {
            EconomyPolicy.shouldLevelUp(state) -> listOf(Action.LevelUp)
            EconomyPolicy.shouldRefresh(state, bestScore) -> listOf(Action.Refresh)
            else -> listOf(Action.Hold)
        }
    }
}
