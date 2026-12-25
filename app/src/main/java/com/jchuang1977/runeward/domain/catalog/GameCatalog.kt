package com.jchuang1977.runeward.domain.catalog

import com.jchuang1977.runeward.domain.model.CardDef
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.FoeDef
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.FoeMove
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import kotlin.math.roundToInt

object GameCatalog {
    const val ACTS = 3
    const val FLOORS = 8
    const val LANES = 4
    const val MAX_HAND_SIZE = 10
    const val MAX_POTIONS = 3
    const val MAX_ASCENSION = 10
    const val ETERNAL_VAULT_BLOCK_CAP = 35
    const val RELIC_PRICE = 150
    const val POTION_PRICE = 50
    const val REMOVE_PRICE = 75
    const val MIN_DECK_SIZE_FOR_REMOVE = 5

    val CARDS: Map<String, CardDef> = linkedMapOf(
        // Classic 24 cards
        "strike" to CardDef("strike", cost = 1, type = CardType.ATK, rare = 0, dmg = 6),
        "guard" to CardDef("guard", cost = 1, type = CardType.SKL, rare = 0, blk = 5),
        "ember" to CardDef("ember", cost = 1, type = CardType.ATK, rare = 0, dmg = 4, burn = 2),
        "cleave" to CardDef("cleave", cost = 1, type = CardType.ATK, rare = 1, dmg = 7, aoe = true),
        "twin" to CardDef("twin", cost = 1, type = CardType.ATK, rare = 1, dmg = 4, hits = 2),
        "bash" to CardDef("bash", cost = 2, type = CardType.ATK, rare = 1, dmg = 9, expo = 2),
        "jab" to CardDef("jab", cost = 0, type = CardType.ATK, rare = 1, dmg = 4),
        "brace" to CardDef("brace", cost = 2, type = CardType.SKL, rare = 1, blk = 12),
        "sidestep" to CardDef("sidestep", cost = 1, type = CardType.SKL, rare = 1, blk = 6, draw = 1),
        "insight" to CardDef("insight", cost = 1, type = CardType.SKL, rare = 2, draw = 3),
        "surge" to CardDef("surge", cost = 0, type = CardType.SKL, rare = 2, en = 2, exhaust = true),
        "hex" to CardDef("hex", cost = 1, type = CardType.SKL, rare = 1, weak = 2, aoe = true),
        "inferno" to CardDef("inferno", cost = 2, type = CardType.ATK, rare = 2, dmg = 6, burn = 3, aoe = true),
        "kindle" to CardDef("kindle", cost = 1, type = CardType.SKL, rare = 1, burn = 6),
        "bulwark" to CardDef("bulwark", cost = 1, type = CardType.POW, rare = 2, fort = 4),
        "rage" to CardDef("rage", cost = 1, type = CardType.POW, rare = 2, might = 2),
        "flurry" to CardDef("flurry", cost = 1, type = CardType.ATK, rare = 2, dmg = 2, hits = 4),
        "smite" to CardDef("smite", cost = 2, type = CardType.ATK, rare = 2, dmg = 16, retain = true),
        "mend" to CardDef("mend", cost = 1, type = CardType.SKL, rare = 2, heal = 7, exhaust = true),
        "riposte" to CardDef("riposte", cost = 1, type = CardType.ATK, rare = 1, dmg = 5, blk = 5),
        "blight" to CardDef("blight", cost = 1, type = CardType.ATK, rare = 1, dmg = 3, weak = 1, expo = 1),
        "reckless" to CardDef("reckless", cost = 0, type = CardType.ATK, rare = 1, dmg = 9, selfDmg = 3),
        "pyre" to CardDef("pyre", cost = 2, type = CardType.POW, rare = 2, pyre = 2),
        "rally" to CardDef("rally", cost = 0, type = CardType.SKL, rare = 1, blk = 3, draw = 1),
        // Phase 1: 8 Build-Around Synergy & Combo Engine Cards
        "shieldslam" to CardDef("shieldslam", cost = 1, type = CardType.ATK, rare = 2, dmgFromBlock = true, retain = true),
        "detonate" to CardDef("detonate", cost = 1, type = CardType.SKL, rare = 2, doubleBurn = true, exhaust = true),
        "bloodpact" to CardDef("bloodpact", cost = 1, type = CardType.POW, rare = 2, bloodPact = 1, innate = true),
        "bloodlet" to CardDef("bloodlet", cost = 0, type = CardType.SKL, rare = 1, selfDmg = 3, en = 2, draw = 1),
        "momentum" to CardDef("momentum", cost = 1, type = CardType.POW, rare = 2, momentumBlk = 4, innate = true),
        "catalyst" to CardDef("catalyst", cost = 1, type = CardType.ATK, rare = 1, dmg = 5, burnBonusDmg = 6),
        "aegis" to CardDef("aegis", cost = 2, type = CardType.SKL, rare = 2, blk = 10, retainBlock = true, retain = true),
        "execute" to CardDef("execute", cost = 2, type = CardType.ATK, rare = 2, dmg = 14, executeDouble = true),
        // Phase 3: 6 Hero-Class Signature Cards
        "phantomstep" to CardDef(
            "phantomstep", cost = 0, type = CardType.ATK, rare = 1, dmg = 4, draw = 1,
            retain = true, heroClass = HeroClass.SHADOW_ROGUE
        ),
        "backstab" to CardDef(
            "backstab", cost = 0, type = CardType.ATK, rare = 2, dmg = 11,
            innate = true, exhaust = true, heroClass = HeroClass.SHADOW_ROGUE
        ),
        "envenom" to CardDef(
            "envenom", cost = 1, type = CardType.POW, rare = 2, envenom = 1,
            heroClass = HeroClass.SHADOW_ROGUE
        ),
        "starfall" to CardDef(
            "starfall", cost = 2, type = CardType.ATK, rare = 2, dmg = 10, draw = 2, aoe = true,
            retain = true, heroClass = HeroClass.ARCANE_SEER
        ),
        "chronoshift" to CardDef(
            "chronoshift", cost = 1, type = CardType.SKL, rare = 2, blk = 8, en = 1,
            retainBlock = true, exhaust = true, heroClass = HeroClass.ARCANE_SEER
        ),
        "arcaneflow" to CardDef(
            "arcaneflow", cost = 1, type = CardType.POW, rare = 2, arcaneFlow = 1,
            innate = true, heroClass = HeroClass.ARCANE_SEER
        ),
        // Phase 2: 2 Curse Cards (unplayable deck clutter)
        "burnscar" to CardDef(
            "burnscar", cost = -1, type = CardType.CURSE, rare = 0,
            unplayable = true, endTurnBurnSelf = 2
        ),
        "doubt" to CardDef(
            "doubt", cost = -1, type = CardType.CURSE, rare = 0,
            unplayable = true
        )
    )

    val CARD_POOL: List<String> = CARDS.values.filter { it.rare > 0 && it.type != CardType.CURSE }.map { it.id }

    fun cardPoolForHero(hero: HeroClass): List<String> =
        CARDS.values
            .filter { it.rare > 0 && it.type != CardType.CURSE && (it.heroClass == null || it.heroClass == hero) }
            .map { it.id }

    val STARTER_DECK: List<String> = listOf(
        "strike", "strike", "strike", "strike", "strike",
        "guard", "guard", "guard", "guard",
        "ember"
    )

    fun starterDeckForHero(hero: HeroClass): List<String> = when (hero) {
        HeroClass.EMBER_KNIGHT -> STARTER_DECK
        HeroClass.SHADOW_ROGUE -> listOf(
            "strike", "strike", "strike", "strike",
            "guard", "guard", "guard",
            "jab", "jab", "phantomstep"
        )
        HeroClass.ARCANE_SEER -> listOf(
            "strike", "strike", "strike",
            "guard", "guard", "guard", "guard",
            "ember", "insight", "rally"
        )
    }

    fun starterRelicForHero(hero: HeroClass): RelicId = when (hero) {
        HeroClass.EMBER_KNIGHT -> RelicId.PHOENIX
        HeroClass.SHADOW_ROGUE -> RelicId.SATCHEL
        HeroClass.ARCANE_SEER -> RelicId.LANTERN
    }

    /** Standard non-Boss relic drop pool. */
    val RELIC_POOL: List<RelicId> = listOf(
        RelicId.WHETSTONE,
        RelicId.OAK,
        RelicId.LANTERN,
        RelicId.SATCHEL,
        RelicId.PHOENIX,
        RelicId.COAL,
        RelicId.THORN,
        RelicId.IDOL,
        RelicId.HEXSTONE
    )

    /** High-impact Boss Relics offered as a 3-choice reward after defeating Act Bosses. */
    val BOSS_RELIC_POOL: List<RelicId> = listOf(
        RelicId.CROWN,
        RelicId.OATHBREAKER,
        RelicId.GREED_CHALICE,
        RelicId.ETERNAL_VAULT
    )

    val POTION_POOL: List<PotionId> = PotionId.entries

    val FOES: Map<FoeKind, FoeDef> = mapOf(
        FoeKind.SLIME to FoeDef(
            FoeKind.SLIME, 20,
            listOf(FoeMove.Attack(6), FoeMove.Attack(4), FoeMove.Weak(1))
        ),
        FoeKind.RAIDER to FoeDef(
            FoeKind.RAIDER, 24,
            listOf(FoeMove.Attack(8), FoeMove.Block(6), FoeMove.Attack(6))
        ),
        FoeKind.BATS to FoeDef(
            FoeKind.BATS, 14,
            listOf(FoeMove.Attack(3, hits = 2))
        ),
        FoeKind.CULTIST to FoeDef(
            FoeKind.CULTIST, 30,
            listOf(FoeMove.Buff(2), FoeMove.Attack(5), FoeMove.Attack(5))
        ),
        FoeKind.KNIGHT to FoeDef(
            FoeKind.KNIGHT, 42,
            listOf(FoeMove.Attack(12), FoeMove.Block(10), FoeMove.Attack(7, hits = 2))
        ),
        FoeKind.WITCH to FoeDef(
            FoeKind.WITCH, 34,
            listOf(FoeMove.Weak(2), FoeMove.Attack(9), FoeMove.Burn(4))
        ),
        FoeKind.GOLEM to FoeDef(
            FoeKind.GOLEM, 58,
            listOf(FoeMove.Block(12), FoeMove.Attack(16))
        ),
        FoeKind.WRAITH to FoeDef(
            FoeKind.WRAITH, 48,
            listOf(FoeMove.Attack(6, hits = 3), FoeMove.Weak(2))
        ),
        FoeKind.DRAKE to FoeDef(
            FoeKind.DRAKE, 72,
            listOf(FoeMove.Burn(5), FoeMove.Attack(18), FoeMove.Block(12))
        ),
        FoeKind.SENTINEL to FoeDef(
            FoeKind.SENTINEL, 64,
            listOf(FoeMove.Block(16), FoeMove.Attack(11), FoeMove.Buff(3))
        ),
        FoeKind.KING to FoeDef(
            FoeKind.KING, 100,
            listOf(FoeMove.Attack(10), FoeMove.Buff(2), FoeMove.Attack(5, hits = 3), FoeMove.Block(14)),
            isBoss = true
        ),
        FoeKind.HAG to FoeDef(
            FoeKind.HAG, 160,
            listOf(FoeMove.Weak(2), FoeMove.Attack(14), FoeMove.Burn(6), FoeMove.Attack(6, hits = 3)),
            isBoss = true
        ),
        FoeKind.TITAN to FoeDef(
            FoeKind.TITAN, 230,
            listOf(
                FoeMove.Block(20),
                FoeMove.Attack(24),
                FoeMove.Buff(3),
                FoeMove.Attack(8, hits = 3),
                FoeMove.Burn(6)
            ),
            isBoss = true
        )
    )

    val ACT_PACKS: List<List<List<FoeKind>>> = listOf(
        listOf(
            listOf(FoeKind.SLIME, FoeKind.SLIME),
            listOf(FoeKind.RAIDER),
            listOf(FoeKind.BATS, FoeKind.BATS, FoeKind.BATS),
            listOf(FoeKind.CULTIST),
            listOf(FoeKind.SLIME, FoeKind.BATS)
        ),
        listOf(
            listOf(FoeKind.KNIGHT),
            listOf(FoeKind.WITCH, FoeKind.BATS),
            listOf(FoeKind.GOLEM),
            listOf(FoeKind.RAIDER, FoeKind.WITCH),
            listOf(FoeKind.CULTIST, FoeKind.CULTIST)
        ),
        listOf(
            listOf(FoeKind.WRAITH, FoeKind.BATS),
            listOf(FoeKind.DRAKE),
            listOf(FoeKind.SENTINEL),
            listOf(FoeKind.WRAITH, FoeKind.WITCH),
            listOf(FoeKind.KNIGHT, FoeKind.KNIGHT)
        )
    )

    val ACT_ELITES: List<List<FoeKind>> = listOf(
        listOf(FoeKind.KNIGHT),
        listOf(FoeKind.GOLEM, FoeKind.WITCH),
        listOf(FoeKind.DRAKE, FoeKind.WRAITH)
    )

    val ACT_BOSSES: List<FoeKind> = listOf(
        FoeKind.KING,
        FoeKind.HAG,
        FoeKind.TITAN
    )

    fun cardDef(id: String): CardDef =
        CARDS[id] ?: error("Unknown card id: $id")

    fun foeDef(kind: FoeKind): FoeDef =
        FOES[kind] ?: error("Unknown foe kind: $kind")

    fun cardPrice(id: String, ascension: Int = 0): Int {
        val base = 40 + cardDef(id).rare * 25
        return if (ascension >= 6) (base * 1.15).roundToInt() else base
    }

    fun relicPrice(ascension: Int = 0): Int =
        if (ascension >= 6) (RELIC_PRICE * 1.15).roundToInt() else RELIC_PRICE

    fun potionPrice(ascension: Int = 0): Int =
        if (ascension >= 6) (POTION_PRICE * 1.15).roundToInt() else POTION_PRICE

    fun removePrice(ascension: Int = 0): Int =
        if (ascension >= 6) (REMOVE_PRICE * 1.15).roundToInt() else REMOVE_PRICE
}
