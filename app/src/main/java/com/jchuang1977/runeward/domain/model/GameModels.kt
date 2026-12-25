package com.jchuang1977.runeward.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Difficulty(val factor: Double) {
    EASY(0.78),
    NORMAL(0.88),
    HARD(1.02)
}

@Serializable
enum class HeroClass {
    EMBER_KNIGHT,
    SHADOW_ROGUE,
    ARCANE_SEER
}

@Serializable
enum class CardType {
    ATK,
    SKL,
    POW,
    CURSE
}

@Serializable
data class CardDef(
    val id: String,
    val cost: Int,
    val type: CardType,
    val rare: Int,
    val dmg: Int = 0,
    val hits: Int = 1,
    val blk: Int = 0,
    val draw: Int = 0,
    val en: Int = 0,
    val burn: Int = 0,
    val weak: Int = 0,
    val expo: Int = 0,
    val heal: Int = 0,
    val might: Int = 0,
    val fort: Int = 0,
    val pyre: Int = 0,
    val selfDmg: Int = 0,
    val aoe: Boolean = false,
    val exhaust: Boolean = false,
    // Phase 1 build-around synergy mechanics
    val dmgFromBlock: Boolean = false,
    val doubleBurn: Boolean = false,
    val triggerBurn: Boolean = false,
    val bloodPact: Int = 0,
    val momentumBlk: Int = 0,
    val burnBonusDmg: Int = 0,
    val retainBlock: Boolean = false,
    val executeDouble: Boolean = false,
    // Phase 2 & 3 keywords & hero class engines
    val innate: Boolean = false,
    val retain: Boolean = false,
    val unplayable: Boolean = false,
    val endTurnBurnSelf: Int = 0,
    val envenom: Int = 0,
    val arcaneFlow: Int = 0,
    val heroClass: HeroClass? = null
)

@Serializable
data class CardInstance(
    val uid: Long,
    val id: String,
    val upgraded: Boolean = false
)

@Serializable
enum class RelicId {
    WHETSTONE,
    OAK,
    LANTERN,
    SATCHEL,
    PHOENIX,
    COAL,
    THORN,
    CROWN,
    IDOL,
    HEXSTONE,
    // Phase 2 Boss Relics
    OATHBREAKER,
    GREED_CHALICE,
    ETERNAL_VAULT
}

@Serializable
enum class PotionId {
    FIRE,
    BLOCK,
    MIGHT,
    SWIFT,
    VITAL
}

@Serializable
enum class EventId {
    BLOOD_ALTAR,
    CURSED_RELIQUARY,
    WANDERING_ALCHEMIST,
    ANCIENT_SPRING,
    EMBER_FORGE,
    SUNKEN_VAULT,
    VOID_MIRROR,
    SHADOW_BARGAIN
}

@Serializable
enum class AchievementId {
    FIRST_VICTORY,
    MINIMALIST,
    UNTOUCHABLE_BOSS,
    ONE_PUNCH,
    ENDLESS_WALKER,
    DAILY_CONQUEROR,
    ASCENSION_5,
    ALL_HEROES,
    SLAYER_100,
    CURSE_BREAKER
}

@Serializable
enum class FoeKind {
    SLIME,
    RAIDER,
    BATS,
    CULTIST,
    KNIGHT,
    WITCH,
    GOLEM,
    WRAITH,
    DRAKE,
    SENTINEL,
    KING,
    HAG,
    TITAN
}

@Serializable
sealed interface FoeMove {
    @Serializable
    data class Attack(val damage: Int, val hits: Int = 1) : FoeMove

    @Serializable
    data class Block(val amount: Int) : FoeMove

    @Serializable
    data class Buff(val might: Int) : FoeMove

    @Serializable
    data class Weak(val stacks: Int) : FoeMove

    @Serializable
    data class Burn(val stacks: Int) : FoeMove
}

data class FoeDef(
    val kind: FoeKind,
    val baseHp: Int,
    val moves: List<FoeMove>,
    val isBoss: Boolean = false
)

@Serializable
enum class NodeKind {
    FIGHT,
    ELITE,
    REST,
    SHOP,
    CHEST,
    EVENT,
    BOSS
}

@Serializable
data class MapNode(
    val floor: Int,
    val lane: Float,
    val kind: NodeKind,
    val next: List<Int> = emptyList()
)

@Serializable
data class StatBlock(
    val burn: Int = 0,
    val weak: Int = 0,
    val expo: Int = 0,
    val might: Int = 0,
    val fort: Int = 0,
    val pyre: Int = 0,
    val bloodPact: Int = 0,
    val momentum: Int = 0,
    val envenom: Int = 0,
    val arcaneFlow: Int = 0
)

@Serializable
data class FoeState(
    val kind: FoeKind,
    val hp: Int,
    val maxHp: Int,
    val block: Int = 0,
    val step: Int = 0,
    val elite: Boolean = false,
    val dead: Boolean = false,
    val phase2Triggered: Boolean = false,
    val stats: StatBlock = StatBlock()
) {
    val isAlive: Boolean get() = hp > 0
}

@Serializable
enum class FightRewardTier {
    FIGHT,
    ELITE,
    BOSS
}

@Serializable
data class FightState(
    val foes: List<FoeState>,
    val drawPile: List<CardInstance>,
    val hand: List<CardInstance>,
    val discardPile: List<CardInstance>,
    val exhaustPile: List<CardInstance>,
    val energy: Int,
    val maxEnergy: Int,
    val block: Int,
    val playerStats: StatBlock,
    val turn: Int,
    val rewardTier: FightRewardTier,
    val cardsPlayedThisTurn: Int = 0,
    val retainBlock: Boolean = false,
    val tookHpDamage: Boolean = false
)

@Serializable
data class RewardOffer(
    val cards: List<String>,
    val gold: Int,
    val relic: RelicId?,
    val bossRelicChoices: List<RelicId> = emptyList(),
    val potion: PotionId? = null
)

@Serializable
data class ShopState(
    val cards: List<String>,
    val relic: RelicId?,
    val removed: Boolean,
    val potion: PotionId? = null
)

@Serializable
enum class RunPhase {
    MAP,
    FIGHT,
    REWARD,
    REST,
    SHOP,
    EVENT,
    OVER,
    WON
}

@Serializable
enum class MysteryOutcome {
    GOLD,
    HEAL,
    UPGRADE,
    RELIC,
    HURT
}

@Serializable
enum class GameMode {
    STANDARD,
    DAILY
}

@Serializable
data class RunState(
    val diff: Difficulty,
    val heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
    val ascension: Int = 0,
    val mode: GameMode = GameMode.STANDARD,
    val dailyDateKey: String? = null,
    val isEndless: Boolean = false,
    val conqueredAct3: Boolean = false,
    val act: Int,
    val hp: Int,
    val maxHp: Int,
    val gold: Int,
    val deck: List<CardInstance>,
    val relics: List<RelicId>,
    val potions: List<PotionId> = emptyList(),
    val map: List<MapNode>,
    val currentNode: Int,
    val floor: Int,
    val fight: FightState? = null,
    val offer: RewardOffer? = null,
    val shop: ShopState? = null,
    val activeEvent: EventId? = null,
    val phase: RunPhase = RunPhase.MAP,
    val kills: Int = 0,
    val maxSinglePlayDamage: Int = 0,
    val untouchableBossWin: Boolean = false,
    val cursesPurged: Int = 0,
    val lastMystery: MysteryOutcome? = null,
    val lastMysteryRelic: RelicId? = null,
    val lastMysteryCardId: String? = null,
    val seed: UInt,
    val nextUid: Long
)

sealed interface CombatEvent {
    data class CardPlayed(val cardId: String, val type: CardType) : CombatEvent
    data class PotionUsed(val potion: PotionId, val targetIndex: Int? = null) : CombatEvent
    data class FoeDamaged(val foeIndex: Int, val hpLost: Int, val blockAbsorbed: Int) : CombatEvent
    data class PlayerDamaged(val hpLost: Int, val blockAbsorbed: Int) : CombatEvent
    data class PlayerHealed(val amount: Int) : CombatEvent
    data class BlockGained(val amount: Int) : CombatEvent
    data class FoeDefeated(val foeIndex: Int) : CombatEvent
    data object BossPhase2 : CombatEvent
    data object FoeSummoned : CombatEvent
    data object FightWon : CombatEvent
    data class RunEnded(val won: Boolean) : CombatEvent
    data object GoldGained : CombatEvent
    data class MysteryTriggered(
        val outcome: MysteryOutcome,
        val relic: RelicId? = null,
        val upgradedCardId: String? = null
    ) : CombatEvent
}

data class ActionResult(
    val state: RunState,
    val succeeded: Boolean,
    val events: List<CombatEvent> = emptyList()
)
