package com.shengeng.wanxiangqi.strategy

/**
 * 经济策略：决定本回合最多能花多少金币。
 *
 * 思路（冲前二而非保证名次）：
 * - 健康时保 50 金利息线，只买阵容内高权重棋子；
 * - 血量低（<=35）或后期（回合>=25）提前启动梭哈，避免早早出局；
 * - 连败时更克制刷新，靠经济翻盘；连胜时可适度提前升级保连胜。
 */
object EconomyPolicy {

    fun spendableGold(state: GameState): Int {
        val reserve = when {
            state.health <= 20 -> 0                 // 残血梭哈
            state.health <= 35 -> 10
            state.round >= 25 -> 20                 // 后期把钱换战力
            state.round >= 18 -> 30
            state.loseStreak >= 3 -> 50             // 连败保利息
            else -> 50
        }
        return (state.gold - reserve).coerceAtLeast(0)
    }

    /** 是否值得本回合花钱升级：人口差会让高费核心刷不出来。 */
    fun shouldLevelUp(state: GameState): Boolean {
        if (state.gold < 4) return false
        return when {
            state.level < 6 && state.round >= 10 -> state.gold >= 30
            state.level < 7 && state.round >= 16 -> state.gold >= 40
            state.level < 8 && state.round >= 22 -> state.gold >= 30
            state.level < 9 && state.round >= 28 -> state.gold >= 20
            else -> false
        }
    }

    fun shouldRefresh(state: GameState, bestShopScore: Int): Boolean {
        if (state.gold < 2) return false
        if (bestShopScore >= ShopScorer.BUY_THRESHOLD) return false // 先买再刷
        return spendableGold(state) >= 10 || state.health <= 35
    }
}
