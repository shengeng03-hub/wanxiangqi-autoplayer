package com.shengeng.wanxiangqi.strategy

/** 商店里的一张棋子卡（OCR 识别结果）。cost 为购买金币，识别不到时按 0 处理。 */
data class ShopCard(val slot: Int, val heroName: String?, val cost: Int)

/** 一回合开始时从界面读到的状态。未知字段用 null，策略层必须能容忍。 */
data class GameState(
    val gold: Int,
    val level: Int,
    val round: Int,
    val health: Int,
    val shop: List<ShopCard>,
    /** 已持有棋子名 -> 数量（场上+备战席，用于凑星判断） */
    val owned: Map<String, Int> = emptyMap(),
    val benchFull: Boolean = false,
    val winStreak: Int = 0,
    val loseStreak: Int = 0,
)

data class HeroWeight(
    val name: String,
    val cost: Int,
    val weight: Int,
    val core: Boolean = false,
    val aliases: List<String> = emptyList(),
)

data class Comp(val name: String, val heroes: List<HeroWeight>) {
    fun find(heroName: String?): HeroWeight? {
        if (heroName.isNullOrBlank()) return null
        return heroes.firstOrNull { it.name == heroName || heroName in it.aliases }
    }
}

sealed interface Action {
    data class Buy(val slot: Int, val heroName: String, val cost: Int) : Action
    data object Refresh : Action
    data object LevelUp : Action
    data object LockShop : Action
    data object Hold : Action // 本回合什么都不做，保利息
}
