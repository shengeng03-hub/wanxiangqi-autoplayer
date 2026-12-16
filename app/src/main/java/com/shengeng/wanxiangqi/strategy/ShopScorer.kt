package com.shengeng.wanxiangqi.strategy

/** 给商店棋子打分：阵容权重 + 凑星进度 + 核心加成 - 费用惩罚。 */
object ShopScorer {
    const val BUY_THRESHOLD = 6

    fun score(card: ShopCard, comp: Comp, owned: Map<String, Int>): Int {
        val hero = comp.find(card.heroName) ?: return Int.MIN_VALUE / 2 // 非阵容棋子不买
        var score = hero.weight
        if (hero.core) score += 3
        val have = owned[hero.name] ?: 0
        score += when {
            have % 3 == 2 -> 8   // 差一张二星/三星，优先拿
            have % 3 == 1 -> 3
            else -> 0
        }
        score -= (card.cost - hero.cost).coerceAtLeast(0) // OCR 费用异常时降权
        return score
    }
}
