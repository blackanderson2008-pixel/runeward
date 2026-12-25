package com.jchuang1977.runeward.domain.engine

import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.catalog.GameCatalog.ACTS
import com.jchuang1977.runeward.domain.catalog.GameCatalog.ACT_BOSSES
import com.jchuang1977.runeward.domain.catalog.GameCatalog.ACT_ELITES
import com.jchuang1977.runeward.domain.catalog.GameCatalog.ACT_PACKS
import com.jchuang1977.runeward.domain.catalog.GameCatalog.BOSS_RELIC_POOL
import com.jchuang1977.runeward.domain.catalog.GameCatalog.ETERNAL_VAULT_BLOCK_CAP
import com.jchuang1977.runeward.domain.catalog.GameCatalog.FLOORS
import com.jchuang1977.runeward.domain.catalog.GameCatalog.LANES
import com.jchuang1977.runeward.domain.catalog.GameCatalog.MAX_ASCENSION
import com.jchuang1977.runeward.domain.catalog.GameCatalog.MAX_HAND_SIZE
import com.jchuang1977.runeward.domain.catalog.GameCatalog.MAX_POTIONS
import com.jchuang1977.runeward.domain.catalog.GameCatalog.MIN_DECK_SIZE_FOR_REMOVE
import com.jchuang1977.runeward.domain.catalog.GameCatalog.POTION_POOL
import com.jchuang1977.runeward.domain.catalog.GameCatalog.RELIC_POOL
import com.jchuang1977.runeward.domain.catalog.GameCatalog.cardDef
import com.jchuang1977.runeward.domain.catalog.GameCatalog.cardPoolForHero
import com.jchuang1977.runeward.domain.catalog.GameCatalog.cardPrice
import com.jchuang1977.runeward.domain.catalog.GameCatalog.foeDef
import com.jchuang1977.runeward.domain.catalog.GameCatalog.potionPrice
import com.jchuang1977.runeward.domain.catalog.GameCatalog.relicPrice
import com.jchuang1977.runeward.domain.catalog.GameCatalog.removePrice
import com.jchuang1977.runeward.domain.catalog.GameCatalog.starterDeckForHero
import com.jchuang1977.runeward.domain.catalog.GameCatalog.starterRelicForHero
import com.jchuang1977.runeward.domain.model.ActionResult
import com.jchuang1977.runeward.domain.model.CardDef
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.CombatEvent
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.EventId
import com.jchuang1977.runeward.domain.model.FightRewardTier
import com.jchuang1977.runeward.domain.model.FightState
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.FoeMove
import com.jchuang1977.runeward.domain.model.FoeState
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.MapNode
import com.jchuang1977.runeward.domain.model.NodeKind
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RewardOffer
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.domain.model.ShopState
import com.jchuang1977.runeward.domain.model.StatBlock
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure, immutable Runeward game engine supporting:
 * - 3 Hero Classes, 40 cards (Innate/Retain/Curse/Synergy), 13 relics (incl. Boss Relic 3-Choice)
 * - 5 tactical potions, 8 branching tarot events, 13 foes with 3 signature Boss mechanics
 * - Ascension Lv.0-10, Daily Seed Trial, Endless Ascension Act 4+, and Achievement triggers.
 */
object RunewardEngine {

    fun effectiveCard(card: CardInstance): CardDef {
        val base = cardDef(card.id)
        if (!card.upgraded || base.type == CardType.CURSE) return base

        when (base.id) {
            "shieldslam" -> return base.copy(blk = 4)
            "detonate" -> return base.copy(triggerBurn = true)
            "bloodpact" -> return base.copy(bloodPact = 2)
            "bloodlet" -> return base.copy(draw = 2)
            "momentum" -> return base.copy(momentumBlk = 7)
            "catalyst" -> return base.copy(dmg = 7, burnBonusDmg = 9)
            "aegis" -> return base.copy(blk = 14)
            "execute" -> return base.copy(dmg = 19)
            "phantomstep" -> return base.copy(dmg = 7)
            "backstab" -> return base.copy(dmg = 16)
            "envenom" -> return base.copy(envenom = 2)
            "starfall" -> return base.copy(dmg = 14)
            "chronoshift" -> return base.copy(blk = 12, en = 2)
            "arcaneflow" -> return base.copy(arcaneFlow = 2)
        }

        fun scale(v: Int): Int = if (v > 0) ceil(v * 1.35).toInt() else 0
        fun plusOne(v: Int): Int = if (v > 0) v + 1 else 0

        val anyPrimary = base.dmg > 0 || base.blk > 0 || base.burn > 0 || base.heal > 0 ||
            base.might > 0 || base.fort > 0 || base.pyre > 0 || base.weak > 0 || base.expo > 0

        return base.copy(
            dmg = scale(base.dmg),
            blk = scale(base.blk),
            burn = scale(base.burn),
            heal = scale(base.heal),
            might = scale(base.might),
            fort = scale(base.fort),
            pyre = scale(base.pyre),
            weak = plusOne(base.weak),
            expo = plusOne(base.expo),
            draw = if (!anyPrimary && base.draw > 0) base.draw + 1 else base.draw,
            en = if (!anyPrimary && base.en > 0) base.en + 1 else base.en
        )
    }

    fun makeMap(rng: Mulberry32Rng, ascension: Int = 0): List<MapNode> {
        val nodes = mutableListOf<MutableMapNode>()
        val indexByCoord = mutableMapOf<String, Int>()
        val eliteChance = if (ascension >= 1) 0.22 else 0.13

        fun getOrCreate(floor: Int, lane: Int): Int {
            val key = "$floor,$lane"
            return indexByCoord.getOrPut(key) {
                val x = rng.nextDouble()
                val kind = when {
                    floor == FLOORS - 2 -> NodeKind.REST
                    floor == FLOORS - 1 -> NodeKind.BOSS
                    floor >= 2 -> when {
                        x < eliteChance -> NodeKind.ELITE
                        x < eliteChance + 0.14 -> NodeKind.REST
                        x < eliteChance + 0.26 -> NodeKind.SHOP
                        x < eliteChance + 0.37 -> NodeKind.EVENT
                        x < eliteChance + 0.43 -> NodeKind.CHEST
                        else -> NodeKind.FIGHT
                    }
                    floor == 1 && x < 0.25 -> NodeKind.EVENT
                    else -> NodeKind.FIGHT
                }
                val id = nodes.size
                nodes.add(
                    MutableMapNode(
                        floor = floor,
                        lane = if (floor == FLOORS - 1) 1.5f else lane.toFloat(),
                        kind = kind
                    )
                )
                id
            }
        }

        for (path in 0 until 3) {
            var lane = when (path) {
                0 -> 0
                1 -> LANES - 1
                else -> rng.nextInt(LANES)
            }
            var prev = getOrCreate(0, lane)
            for (floor in 1 until FLOORS) {
                if (floor < FLOORS - 1) {
                    lane = (lane + rng.nextInt(3) - 1).coerceIn(0, LANES - 1)
                }
                val nextNode = if (floor == FLOORS - 1) getOrCreate(floor, 0) else getOrCreate(floor, lane)
                if (nextNode !in nodes[prev].next) {
                    nodes[prev].next.add(nextNode)
                }
                prev = nextNode
            }
        }

        return nodes.map { MapNode(it.floor, it.lane, it.kind, it.next.toList()) }
    }

    fun dailySeedForDate(dateKey: String): UInt {
        var h = 2166136261u
        for (ch in dateKey) {
            h = (h xor ch.code.toUInt()) * 16777619u
        }
        return if (h == 0u) 0x52554e45u else h
    }

    fun createRun(
        seed: UInt,
        diff: Difficulty = Difficulty.NORMAL,
        mode: GameMode = GameMode.STANDARD,
        dailyDateKey: String? = null,
        heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
        ascension: Int = 0
    ): RunState {
        val asc = ascension.coerceIn(0, MAX_ASCENSION)
        val rng = Mulberry32Rng(seed)
        val map = makeMap(rng, asc)
        var uid = 1L
        val starter = starterDeckForHero(heroClass)
            .map { id -> CardInstance(uid = uid++, id = id, upgraded = false) }
            .toMutableList()
        if (asc >= 3) {
            starter.add(CardInstance(uid = uid++, id = "doubt", upgraded = false))
        }
        val startingHp = if (asc >= 7) 72 else 80
        val startingGold = if (asc >= 9) 60 else 99
        val startRelics = listOf(starterRelicForHero(heroClass))
        return RunState(
            diff = diff,
            heroClass = heroClass,
            ascension = asc,
            mode = mode,
            dailyDateKey = dailyDateKey,
            isEndless = false,
            conqueredAct3 = false,
            act = 0,
            hp = startingHp,
            maxHp = startingHp,
            gold = startingGold,
            deck = starter,
            relics = startRelics,
            potions = emptyList(),
            map = map,
            currentNode = -1,
            floor = -1,
            fight = null,
            offer = null,
            shop = null,
            activeEvent = null,
            phase = RunPhase.MAP,
            kills = 0,
            lastMystery = null,
            seed = rng.seed,
            nextUid = uid
        )
    }

    fun calculateScore(run: RunState): Int =
        run.act * 600 +
            max(0, run.floor) * 60 +
            run.kills * 20 +
            run.gold +
            run.ascension * 150 +
            if (run.phase == RunPhase.WON || run.conqueredAct3) 5000 + run.hp * 30 else 0

    fun availableChoices(run: RunState): List<Int> =
        if (run.currentNode < 0) {
            run.map.mapIndexedNotNull { idx, node -> if (node.floor == 0) idx else null }
        } else {
            run.map[run.currentNode].next
        }

    fun intent(foe: FoeState): FoeMove {
        val moves = foeDef(foe.kind).moves
        return moves[foe.step % moves.size]
    }

    fun hitFor(base: Int, from: StatBlock, to: StatBlock): Int {
        var dmg = (base + from.might).toDouble()
        if (from.weak > 0) dmg *= 0.75
        if (to.expo > 0) dmg *= 1.5
        return max(0, floor(dmg).toInt())
    }

    fun previewFoeAttackDamage(run: RunState, foe: FoeState, move: FoeMove.Attack): Int {
        val fight = run.fight ?: return move.damage
        val boost = if (foe.elite) 1.25 else 1.0
        val ascAtkMult = (if (run.ascension >= 2 && !foeDef(foe.kind).isBoss) 1.10 else 1.0) *
            (if (run.ascension >= 10) 1.10 else 1.0)
        val scaled = (move.damage * boost * run.diff.factor * (1.0 + run.act * 0.04) * ascAtkMult).roundToInt()
        return hitFor(scaled, foe.stats, fight.playerStats)
    }

    fun previewFoeBlock(foe: FoeState, move: FoeMove.Block): Int {
        val boost = if (foe.elite) 1.25 else 1.0
        return (move.amount * boost).roundToInt()
    }

    fun previewCardDamage(fight: FightState, card: CardInstance, targetIndex: Int?): Int {
        val def = effectiveCard(card)
        if (def.unplayable) return 0
        val targetFoe = targetIndex?.let { fight.foes.getOrNull(it) }?.takeIf { it.isAlive }
        val targetStats = targetFoe?.stats ?: StatBlock()
        if (def.dmgFromBlock) {
            val baseBlockDmg = fight.block + def.blk
            return hitFor(baseBlockDmg, fight.playerStats, targetStats)
        }
        if (def.dmg <= 0) return 0
        var base = def.dmg
        if (def.burnBonusDmg > 0 && targetFoe != null && targetFoe.stats.burn > 0) {
            base += def.burnBonusDmg
        }
        if (def.executeDouble && targetFoe != null &&
            (targetFoe.hp * 2 <= targetFoe.maxHp || targetFoe.stats.expo > 0)
        ) {
            base *= 2
        }
        return hitFor(base, fight.playerStats, targetStats)
    }

    fun previewCardBurn(relics: List<RelicId>, card: CardInstance): Int {
        val def = effectiveCard(card)
        if (def.burn <= 0) return 0
        return def.burn + if (RelicId.COAL in relics) 1 else 0
    }

    fun needsTarget(card: CardInstance): Boolean {
        val def = cardDef(card.id)
        if (def.unplayable) return false
        return !def.aoe && (
            def.dmg > 0 || def.burn > 0 || def.weak > 0 || def.expo > 0 ||
                def.dmgFromBlock || def.doubleBurn || def.burnBonusDmg > 0
            )
    }

    fun enterNode(run: RunState, nodeIndex: Int): ActionResult {
        if (run.phase != RunPhase.MAP || nodeIndex !in availableChoices(run)) {
            return ActionResult(run, succeeded = false)
        }
        val rng = Mulberry32Rng(run.seed)
        val node = run.map[nodeIndex]
        val stepped = run.copy(
            currentNode = nodeIndex,
            floor = node.floor,
            lastMystery = null,
            lastMysteryRelic = null,
            lastMysteryCardId = null,
            activeEvent = null
        )

        return when (node.kind) {
            NodeKind.FIGHT, NodeKind.ELITE, NodeKind.BOSS -> {
                val tier = when (node.kind) {
                    NodeKind.BOSS -> FightRewardTier.BOSS
                    NodeKind.ELITE -> FightRewardTier.ELITE
                    else -> FightRewardTier.FIGHT
                }
                val actCycle = stepped.act % ACTS
                val kinds = when (node.kind) {
                    NodeKind.BOSS -> listOf(ACT_BOSSES[actCycle])
                    NodeKind.ELITE -> ACT_ELITES[actCycle]
                    else -> rng.pick(ACT_PACKS[actCycle])
                }
                val events = mutableListOf<CombatEvent>()
                val nextRun = startFightInternal(stepped, kinds, tier, rng, events)
                ActionResult(nextRun.copy(seed = rng.seed), succeeded = true, events = events)
            }
            NodeKind.REST -> {
                ActionResult(stepped.copy(phase = RunPhase.REST, seed = rng.seed), succeeded = true)
            }
            NodeKind.SHOP -> {
                val pool = cardPoolForHero(stepped.heroClass)
                val shopCards = List(3) { rng.pick(pool) }
                val relic = pickUnownedRelic(stepped.relics, rng)
                val potion = rng.pick(POTION_POOL)
                ActionResult(
                    stepped.copy(
                        shop = ShopState(cards = shopCards, relic = relic, removed = false, potion = potion),
                        phase = RunPhase.SHOP,
                        seed = rng.seed
                    ),
                    succeeded = true
                )
            }
            NodeKind.CHEST -> {
                val gold = 25 + floor(rng.nextDouble() * 30).toInt()
                val relic = pickUnownedRelic(stepped.relics, rng)
                val potion = rng.pick(POTION_POOL)
                ActionResult(
                    stepped.copy(
                        offer = RewardOffer(cards = emptyList(), gold = gold, relic = relic, potion = potion),
                        phase = RunPhase.REWARD,
                        seed = rng.seed
                    ),
                    succeeded = true
                )
            }
            NodeKind.EVENT -> {
                val eventId = rng.pick(EventId.entries)
                ActionResult(
                    stepped.copy(
                        activeEvent = eventId,
                        phase = RunPhase.EVENT,
                        seed = rng.seed
                    ),
                    succeeded = true
                )
            }
        }
    }

    fun startFight(run: RunState, kinds: List<FoeKind>, tier: FightRewardTier): ActionResult {
        val rng = Mulberry32Rng(run.seed)
        val events = mutableListOf<CombatEvent>()
        val next = startFightInternal(run, kinds, tier, rng, events)
        return ActionResult(next.copy(seed = rng.seed), succeeded = true, events = events)
    }

    private fun startFightInternal(
        run: RunState,
        kinds: List<FoeKind>,
        tier: FightRewardTier,
        rng: Mulberry32Rng,
        events: MutableList<CombatEvent>
    ): RunState {
        val ascHpMult = (if (run.ascension >= 5) 1.12 else 1.0) *
            (if (run.ascension >= 10 && tier == FightRewardTier.BOSS) 1.15 else 1.0)
        val scale = run.diff.factor * (1.0 + run.act * 0.06) * ascHpMult
        val greedMight = if (RelicId.GREED_CHALICE in run.relics) 1 else 0
        val bossAscMight = if (run.ascension >= 8 && tier == FightRewardTier.BOSS) 1 else 0

        val foes = kinds.mapIndexed { j, kind ->
            val def = foeDef(kind)
            val eliteMult = if (tier == FightRewardTier.ELITE) 1.5 else 1.0
            val variance = 0.92 + rng.nextDouble() * 0.16
            val hp = (def.baseHp * scale * eliteMult * variance).roundToInt().coerceAtLeast(1)
            val step = if (tier == FightRewardTier.BOSS) 0 else (j + rng.nextInt(3)) % def.moves.size
            FoeState(
                kind = kind,
                hp = hp,
                maxHp = hp,
                block = 0,
                step = step,
                elite = tier == FightRewardTier.ELITE,
                dead = false,
                phase2Triggered = false,
                stats = StatBlock(
                    weak = if (RelicId.HEXSTONE in run.relics) 1 else 0,
                    might = greedMight + bossAscMight
                )
            )
        }

        // Innate cards are placed at the top (end) of drawPile so they are guaranteed in Turn 1 hand
        val shuffled = rng.shuffle(run.deck)
        val (innates, regulars) = shuffled.partition { effectiveCard(it).innate }
        val orderedDraw = regulars + innates

        val bonusEnergy = (if (RelicId.CROWN in run.relics) 1 else 0) +
            (if (RelicId.OATHBREAKER in run.relics) 1 else 0) +
            (if (RelicId.GREED_CHALICE in run.relics) 1 else 0)
        val baseMaxEnergy = 3 + bonusEnergy
        val startMight = (if (RelicId.WHETSTONE in run.relics) 1 else 0) +
            (if (RelicId.OATHBREAKER in run.relics) 1 else 0)

        val fight = FightState(
            foes = foes,
            drawPile = orderedDraw,
            hand = emptyList(),
            discardPile = emptyList(),
            exhaustPile = emptyList(),
            energy = baseMaxEnergy,
            maxEnergy = baseMaxEnergy,
            block = if (RelicId.OAK in run.relics) 8 else 0,
            playerStats = StatBlock(might = startMight),
            turn = 0,
            rewardTier = tier,
            cardsPlayedThisTurn = 0,
            retainBlock = false,
            tookHpDamage = false
        )
        return beginTurn(run.copy(fight = fight, phase = RunPhase.FIGHT), rng, events)
    }

    private fun drawCards(
        fight: FightState,
        count: Int,
        rng: Mulberry32Rng
    ): FightState {
        val draw = fight.drawPile.toMutableList()
        val hand = fight.hand.toMutableList()
        val disc = fight.discardPile.toMutableList()

        repeat(count) {
            if (hand.size >= MAX_HAND_SIZE) return@repeat
            if (draw.isEmpty()) {
                if (disc.isEmpty()) return@repeat
                draw.addAll(rng.shuffle(disc))
                disc.clear()
            }
            hand.add(draw.removeAt(draw.lastIndex))
        }
        return fight.copy(drawPile = draw, hand = hand, discardPile = disc)
    }

    private fun beginTurn(
        run: RunState,
        rng: Mulberry32Rng,
        events: MutableList<CombatEvent>
    ): RunState {
        var fight = run.fight ?: return run
        var hp = run.hp
        var tookDmg = fight.tookHpDamage
        val nextTurn = fight.turn + 1

        var blk = when {
            nextTurn == 1 -> fight.block
            fight.retainBlock -> fight.block
            RelicId.ETERNAL_VAULT in run.relics -> min(ETERNAL_VAULT_BLOCK_CAP, fight.block)
            else -> 0
        }
        blk += fight.playerStats.fort
        if (fight.playerStats.arcaneFlow > 0) {
            blk += fight.playerStats.arcaneFlow * 3
        }
        var me = fight.playerStats

        if (me.burn > 0) {
            val lost = min(hp, me.burn)
            hp = max(0, hp - me.burn)
            me = me.copy(burn = me.burn - 1)
            if (lost > 0) {
                tookDmg = true
                events.add(CombatEvent.PlayerDamaged(hpLost = lost, blockAbsorbed = 0))
            }
        }

        val foes = if (me.pyre > 0) {
            fight.foes.map { foe ->
                if (foe.isAlive) foe.copy(stats = foe.stats.copy(burn = foe.stats.burn + me.pyre)) else foe
            }
        } else {
            fight.foes
        }

        val bonusEnergy = (if (RelicId.CROWN in run.relics) 1 else 0) +
            (if (RelicId.OATHBREAKER in run.relics) 1 else 0) +
            (if (RelicId.GREED_CHALICE in run.relics) 1 else 0)
        val maxEnergy = 3 + bonusEnergy
        val turnEnergy = maxEnergy + if (nextTurn == 1 && RelicId.LANTERN in run.relics) 1 else 0
        val drawCount = 5 +
            (if (nextTurn == 1 && RelicId.SATCHEL in run.relics) 2 else 0) +
            me.arcaneFlow

        fight = fight.copy(
            foes = foes,
            turn = nextTurn,
            block = blk,
            playerStats = me,
            energy = turnEnergy,
            maxEnergy = maxEnergy,
            cardsPlayedThisTurn = 0,
            retainBlock = false,
            tookHpDamage = tookDmg
        )
        fight = drawCards(fight, drawCount, rng)

        return if (hp <= 0) {
            events.add(CombatEvent.RunEnded(won = false))
            run.copy(hp = 0, fight = fight, phase = RunPhase.OVER)
        } else {
            run.copy(hp = hp, fight = fight)
        }
    }

    fun playCard(run: RunState, handIndex: Int, targetIndex: Int = 0): ActionResult {
        val fight = run.fight
        if (fight == null || run.phase != RunPhase.FIGHT) {
            return ActionResult(run, succeeded = false)
        }
        val card = fight.hand.getOrNull(handIndex) ?: return ActionResult(run, succeeded = false)
        val def = effectiveCard(card)
        if (def.unplayable || def.type == CardType.CURSE) {
            return ActionResult(run, succeeded = false)
        }
        val liveIndices = fight.foes.mapIndexedNotNull { idx, foe -> if (foe.isAlive) idx else null }
        if (def.cost > fight.energy || liveIndices.isEmpty()) {
            return ActionResult(run, succeeded = false)
        }
        val resolvedTarget = if (fight.foes.getOrNull(targetIndex)?.isAlive == true) {
            targetIndex
        } else {
            liveIndices.first()
        }

        val rng = Mulberry32Rng(run.seed)
        val events = mutableListOf<CombatEvent>()
        events.add(CombatEvent.CardPlayed(card.id, def.type))

        var energy = fight.energy - def.cost
        val hand = fight.hand.toMutableList().apply { removeAt(handIndex) }
        val foes = fight.foes.toMutableList()
        val targets = if (def.aoe) liveIndices else listOf(resolvedTarget)
        val coalBonus = if (RelicId.COAL in run.relics) 1 else 0
        var me = fight.playerStats
        var tookDmg = fight.tookHpDamage
        var totalPlayDamage = 0

        var blk = fight.block
        if (def.blk > 0) {
            blk += def.blk
            events.add(CombatEvent.BlockGained(def.blk))
        }

        var extraDraw = def.draw
        for (idx in targets) {
            var foe = foes[idx]

            if (def.dmgFromBlock && foe.isAlive) {
                val raw = hitFor(blk, me, foe.stats)
                val absorbed = min(foe.block, raw)
                val hpDmg = raw - absorbed
                val actualHpLost = min(foe.hp, hpDmg)
                totalPlayDamage += raw
                foe = foe.copy(block = foe.block - absorbed, hp = max(0, foe.hp - hpDmg))
                events.add(CombatEvent.FoeDamaged(idx, actualHpLost, absorbed))
            }

            if (def.dmg > 0) {
                val targetHadBurn = foe.stats.burn > 0
                var baseDmg = def.dmg
                if (def.burnBonusDmg > 0 && targetHadBurn) {
                    baseDmg += def.burnBonusDmg
                    extraDraw += 1
                }
                if (def.executeDouble && (foe.hp * 2 <= foe.maxHp || foe.stats.expo > 0)) {
                    baseDmg *= 2
                }
                repeat(def.hits) {
                    if (foe.isAlive) {
                        val raw = hitFor(baseDmg, me, foe.stats)
                        val absorbed = min(foe.block, raw)
                        val hpDmg = raw - absorbed
                        val actualHpLost = min(foe.hp, hpDmg)
                        totalPlayDamage += raw
                        foe = foe.copy(
                            block = foe.block - absorbed,
                            hp = max(0, foe.hp - hpDmg)
                        )
                        events.add(CombatEvent.FoeDamaged(idx, actualHpLost, absorbed))
                    }
                }
            }

            // Rogue Envenom engine: every Attack card applies extra Burn & grants Block
            if (def.type == CardType.ATK && me.envenom > 0 && foe.isAlive) {
                foe = foe.copy(stats = foe.stats.copy(burn = foe.stats.burn + me.envenom + coalBonus))
                blk += me.envenom
            }

            if (def.doubleBurn && foe.isAlive && foe.stats.burn > 0) {
                val doubled = foe.stats.burn * 2
                foe = foe.copy(stats = foe.stats.copy(burn = doubled))
                if (def.triggerBurn) {
                    val absorbed = min(foe.block, doubled)
                    val hpDmg = doubled - absorbed
                    val actualHpLost = min(foe.hp, hpDmg)
                    totalPlayDamage += doubled
                    foe = foe.copy(block = foe.block - absorbed, hp = max(0, foe.hp - hpDmg))
                    events.add(CombatEvent.FoeDamaged(idx, actualHpLost, absorbed))
                }
            }

            if (def.burn > 0 && foe.isAlive) {
                foe = foe.copy(stats = foe.stats.copy(burn = foe.stats.burn + def.burn + coalBonus))
            }
            if (def.weak > 0) {
                foe = foe.copy(stats = foe.stats.copy(weak = foe.stats.weak + def.weak))
            }
            if (def.expo > 0) {
                foe = foe.copy(stats = foe.stats.copy(expo = foe.stats.expo + def.expo))
            }

            // Act 2 Boss Special Mechanic: The Twin Hag awakens at <= 50% HP!
            if (foe.kind == FoeKind.HAG && foe.isAlive && !foe.phase2Triggered && foe.hp * 2 <= foe.maxHp) {
                foe = foe.copy(
                    phase2Triggered = true,
                    block = foe.block + 16,
                    stats = foe.stats.copy(might = foe.stats.might + 2, weak = 0)
                )
                events.add(CombatEvent.BossPhase2)
            }

            foes[idx] = foe
        }

        var hp = run.hp
        if (def.heal > 0) {
            val healed = min(run.maxHp - hp, def.heal)
            hp += healed
            if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
        }
        if (def.selfDmg > 0) {
            val nextHp = max(1, hp - def.selfDmg)
            val lost = hp - nextHp
            hp = nextHp
            if (lost > 0) {
                tookDmg = true
                events.add(CombatEvent.PlayerDamaged(hpLost = lost, blockAbsorbed = 0))
            }
            if (me.bloodPact > 0) {
                me = me.copy(might = me.might + me.bloodPact)
                extraDraw += 1
            }
        }

        if (def.might > 0) me = me.copy(might = me.might + def.might)
        if (def.fort > 0) me = me.copy(fort = me.fort + def.fort)
        if (def.pyre > 0) me = me.copy(pyre = me.pyre + def.pyre)
        if (def.bloodPact > 0) me = me.copy(bloodPact = me.bloodPact + def.bloodPact)
        if (def.momentumBlk > 0) me = me.copy(momentum = me.momentum + def.momentumBlk)
        if (def.envenom > 0) me = me.copy(envenom = me.envenom + def.envenom)
        if (def.arcaneFlow > 0) me = me.copy(arcaneFlow = me.arcaneFlow + def.arcaneFlow)
        if (def.en > 0) energy += def.en

        val nextPlayedCount = fight.cardsPlayedThisTurn + 1
        if (me.momentum > 0 && nextPlayedCount % 3 == 0) {
            energy += 1
            blk += me.momentum
            events.add(CombatEvent.BlockGained(me.momentum))
        }

        val discard = fight.discardPile.toMutableList()
        val exhaust = fight.exhaustPile.toMutableList()
        if (def.exhaust || def.type == CardType.POW) {
            exhaust.add(card)
        } else {
            discard.add(card)
        }

        var nextFight = fight.copy(
            foes = foes,
            hand = hand,
            discardPile = discard,
            exhaustPile = exhaust,
            energy = energy,
            block = blk,
            playerStats = me,
            cardsPlayedThisTurn = nextPlayedCount,
            retainBlock = fight.retainBlock || def.retainBlock,
            tookHpDamage = tookDmg
        )
        if (extraDraw > 0) {
            nextFight = drawCards(nextFight, extraDraw, rng)
        }

        val updatedRun = run.copy(
            hp = hp,
            fight = nextFight,
            maxSinglePlayDamage = max(run.maxSinglePlayDamage, totalPlayDamage)
        )
        val checked = checkWin(updatedRun, rng, events)
        return ActionResult(checked.copy(seed = rng.seed), succeeded = true, events = events)
    }

    // ---------- Tactical Potions ----------

    fun usePotion(run: RunState, potionIndex: Int, targetIndex: Int = 0): ActionResult {
        val potion = run.potions.getOrNull(potionIndex) ?: return ActionResult(run, succeeded = false)
        if (potion != PotionId.VITAL && (run.phase != RunPhase.FIGHT || run.fight == null)) {
            return ActionResult(run, succeeded = false)
        }
        val nextPotions = run.potions.toMutableList().apply { removeAt(potionIndex) }
        val rng = Mulberry32Rng(run.seed)
        val events = mutableListOf<CombatEvent>()

        if (potion == PotionId.VITAL) {
            val healed = min(run.maxHp - run.hp, 20)
            events.add(CombatEvent.PotionUsed(potion))
            if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
            return ActionResult(
                run.copy(hp = run.hp + healed, potions = nextPotions, seed = rng.seed),
                succeeded = true,
                events = events
            )
        }

        val fight = run.fight!!
        var nextFight = fight
        when (potion) {
            PotionId.FIRE -> {
                val live = fight.foes.mapIndexedNotNull { i, f -> if (f.isAlive) i else null }
                if (live.isEmpty()) return ActionResult(run, succeeded = false)
                val idx = if (fight.foes.getOrNull(targetIndex)?.isAlive == true) targetIndex else live.first()
                var foe = fight.foes[idx]
                val dmg = 20
                val absorbed = min(foe.block, dmg)
                val hpDmg = dmg - absorbed
                val actualLost = min(foe.hp, hpDmg)
                foe = foe.copy(block = foe.block - absorbed, hp = max(0, foe.hp - hpDmg))
                if (foe.kind == FoeKind.HAG && foe.isAlive && !foe.phase2Triggered && foe.hp * 2 <= foe.maxHp) {
                    foe = foe.copy(phase2Triggered = true, block = foe.block + 16, stats = foe.stats.copy(might = foe.stats.might + 2, weak = 0))
                    events.add(CombatEvent.BossPhase2)
                }
                val updatedFoes = fight.foes.toMutableList().apply { this[idx] = foe }
                nextFight = fight.copy(foes = updatedFoes)
                events.add(CombatEvent.PotionUsed(potion, targetIndex = idx))
                events.add(CombatEvent.FoeDamaged(idx, actualLost, absorbed))
            }
            PotionId.BLOCK -> {
                nextFight = fight.copy(block = fight.block + 12)
                events.add(CombatEvent.PotionUsed(potion))
                events.add(CombatEvent.BlockGained(12))
            }
            PotionId.MIGHT -> {
                nextFight = fight.copy(playerStats = fight.playerStats.copy(might = fight.playerStats.might + 3))
                events.add(CombatEvent.PotionUsed(potion))
            }
            PotionId.SWIFT -> {
                nextFight = drawCards(fight.copy(energy = fight.energy + 1), 3, rng)
                events.add(CombatEvent.PotionUsed(potion))
            }
            PotionId.VITAL -> Unit
        }

        val updated = checkWin(run.copy(potions = nextPotions, fight = nextFight), rng, events)
        return ActionResult(updated.copy(seed = rng.seed), succeeded = true, events = events)
    }

    fun discardPotion(run: RunState, potionIndex: Int): ActionResult {
        if (potionIndex !in run.potions.indices) return ActionResult(run, succeeded = false)
        val next = run.potions.toMutableList().apply { removeAt(potionIndex) }
        return ActionResult(run.copy(potions = next), succeeded = true)
    }

    fun claimRewardPotion(run: RunState): ActionResult {
        val offer = run.offer ?: return ActionResult(run, succeeded = false)
        val potion = offer.potion ?: return ActionResult(run, succeeded = false)
        if (run.potions.size >= MAX_POTIONS) return ActionResult(run, succeeded = false)
        return ActionResult(
            run.copy(
                potions = run.potions + potion,
                offer = offer.copy(potion = null)
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun chooseBossRelic(run: RunState, relic: RelicId): ActionResult {
        val offer = run.offer ?: return ActionResult(run, succeeded = false)
        if (relic !in offer.bossRelicChoices) return ActionResult(run, succeeded = false)
        return ActionResult(
            run.copy(
                relics = if (relic in run.relics) run.relics else run.relics + relic,
                offer = offer.copy(bossRelicChoices = emptyList())
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    // ---------- Branching Tarot Events ----------

    fun chooseEventOption(run: RunState, optionIndex: Int): ActionResult {
        val eventId = run.activeEvent
        if (run.phase != RunPhase.EVENT || eventId == null) {
            return ActionResult(run, succeeded = false)
        }
        val rng = Mulberry32Rng(run.seed)
        val events = mutableListOf<CombatEvent>()
        var next = run

        fun upgradeRandomCards(r: RunState, count: Int): RunState {
            val deck = r.deck.toMutableList()
            repeat(count) {
                val elig = deck.mapIndexedNotNull { idx, c ->
                    if (!c.upgraded && cardDef(c.id).type != CardType.CURSE) idx else null
                }
                if (elig.isNotEmpty()) {
                    val chosen = rng.pick(elig)
                    deck[chosen] = deck[chosen].copy(upgraded = true)
                }
            }
            return r.copy(deck = deck)
        }

        fun addRandomPotions(r: RunState, count: Int): RunState {
            val pots = r.potions.toMutableList()
            repeat(count) {
                if (pots.size < MAX_POTIONS) pots.add(rng.pick(POTION_POOL))
            }
            return r.copy(potions = pots)
        }

        when (eventId) {
            EventId.BLOOD_ALTAR -> when (optionIndex) {
                0 -> {
                    val hpAfter = max(1, next.hp - 12)
                    events.add(CombatEvent.PlayerDamaged(next.hp - hpAfter, 0))
                    next = upgradeRandomCards(next.copy(hp = hpAfter), 2)
                }
                1 -> {
                    if (next.gold < 50) return ActionResult(run, succeeded = false)
                    val healed = min(next.maxHp - next.hp, 25)
                    if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
                    next = next.copy(gold = next.gold - 50, hp = next.hp + healed)
                }
                else -> Unit
            }

            EventId.CURSED_RELIQUARY -> when (optionIndex) {
                0 -> {
                    val rel = pickUnownedRelic(next.relics, rng)
                    val hpAfter = max(1, next.hp - 10)
                    events.add(CombatEvent.PlayerDamaged(next.hp - hpAfter, 0))
                    next = next.copy(
                        hp = hpAfter,
                        relics = if (rel != null) next.relics + rel else next.relics,
                        gold = if (rel == null) next.gold + 80 else next.gold
                    )
                }
                else -> {
                    events.add(CombatEvent.GoldGained)
                    next = next.copy(gold = next.gold + 45)
                }
            }

            EventId.WANDERING_ALCHEMIST -> when (optionIndex) {
                0 -> {
                    if (next.gold < 40) return ActionResult(run, succeeded = false)
                    events.add(CombatEvent.GoldGained)
                    next = addRandomPotions(next.copy(gold = next.gold - 40), 2)
                }
                1 -> {
                    if (rng.nextDouble() < 0.5) {
                        val healed = min(next.maxHp - next.hp, 20)
                        if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
                        next = addRandomPotions(next.copy(hp = next.hp + healed), 1)
                    } else {
                        val newMax = next.maxHp + 6
                        val hpAfter = max(1, next.hp - 8)
                        events.add(CombatEvent.PlayerDamaged(next.hp - hpAfter, 0))
                        next = next.copy(maxHp = newMax, hp = hpAfter)
                    }
                }
                else -> Unit
            }

            EventId.ANCIENT_SPRING -> when (optionIndex) {
                0 -> {
                    val healAmt = ceil(next.maxHp * 0.3).toInt()
                    val healed = min(next.maxHp - next.hp, healAmt)
                    if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
                    next = next.copy(hp = next.hp + healed)
                }
                else -> {
                    val newMax = next.maxHp + 8
                    events.add(CombatEvent.PlayerHealed(8))
                    next = next.copy(maxHp = newMax, hp = min(newMax, next.hp + 8))
                }
            }

            EventId.EMBER_FORGE -> when (optionIndex) {
                0 -> {
                    val hpAfter = max(1, next.hp - 6)
                    events.add(CombatEvent.PlayerDamaged(next.hp - hpAfter, 0))
                    next = upgradeRandomCards(next.copy(hp = hpAfter), 2)
                }
                else -> {
                    next = upgradeRandomCards(next, 1)
                }
            }

            EventId.SUNKEN_VAULT -> when (optionIndex) {
                0 -> {
                    val hpAfter = max(1, next.hp - 8)
                    events.add(CombatEvent.PlayerDamaged(next.hp - hpAfter, 0))
                    events.add(CombatEvent.GoldGained)
                    next = next.copy(hp = hpAfter, gold = next.gold + 110)
                }
                else -> {
                    events.add(CombatEvent.GoldGained)
                    next = next.copy(gold = next.gold + 55)
                }
            }

            EventId.VOID_MIRROR -> when (optionIndex) {
                0 -> {
                    val nonCurse = next.deck.filter { cardDef(it.id).type != CardType.CURSE }
                    val preferred = nonCurse.filter { cardDef(it.id).rare >= 1 || it.upgraded }
                    val source = rng.pick(preferred.ifEmpty { nonCurse.ifEmpty { next.deck } })
                    val copyCard = source.copy(uid = next.nextUid)
                    next = next.copy(deck = next.deck + copyCard, nextUid = next.nextUid + 1)
                }
                else -> {
                    events.add(CombatEvent.GoldGained)
                    next = addRandomPotions(next.copy(gold = next.gold + 35), 1)
                }
            }

            EventId.SHADOW_BARGAIN -> when (optionIndex) {
                0 -> {
                    val newMax = max(20, next.maxHp - 6)
                    val newHp = min(newMax, next.hp)
                    val rel = pickUnownedRelic(next.relics, rng)
                    events.add(CombatEvent.GoldGained)
                    next = next.copy(
                        maxHp = newMax,
                        hp = newHp,
                        gold = next.gold + 60,
                        relics = if (rel != null) next.relics + rel else next.relics
                    )
                }
                else -> {
                    val healed = min(next.maxHp - next.hp, 8)
                    if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
                    next = next.copy(hp = next.hp + healed)
                }
            }
        }

        return ActionResult(
            state = next.copy(activeEvent = null, phase = RunPhase.MAP, seed = rng.seed),
            succeeded = true,
            events = events
        )
    }

    fun endTurn(run: RunState): ActionResult {
        val fight = run.fight
        if (fight == null || run.phase != RunPhase.FIGHT) {
            return ActionResult(run, succeeded = false)
        }
        val rng = Mulberry32Rng(run.seed)
        val events = mutableListOf<CombatEvent>()
        var hp = run.hp
        var tookDmg = fight.tookHpDamage
        var nextUid = run.nextUid

        // Handle Retain cards & end-of-turn Burn Scar curses in hand
        val keptHand = mutableListOf<CardInstance>()
        val newlyDiscarded = mutableListOf<CardInstance>()
        for (c in fight.hand) {
            val def = effectiveCard(c)
            if (def.endTurnBurnSelf > 0) {
                val lost = min(hp, def.endTurnBurnSelf)
                hp = max(0, hp - def.endTurnBurnSelf)
                if (lost > 0) {
                    tookDmg = true
                    events.add(CombatEvent.PlayerDamaged(hpLost = lost, blockAbsorbed = 0))
                }
            }
            if (def.retain) {
                keptHand.add(c)
            } else {
                newlyDiscarded.add(c)
            }
        }

        val disc = (fight.discardPile + newlyDiscarded).toMutableList()
        var me = fight.playerStats.copy(
            weak = max(0, fight.playerStats.weak - 1),
            expo = max(0, fight.playerStats.expo - 1)
        )
        var blk = fight.block
        val foes = fight.foes.toMutableList()

        val ascAtkNonBoss = if (run.ascension >= 2) 1.10 else 1.0
        val ascAtkAll = if (run.ascension >= 10) 1.10 else 1.0

        val initialCount = foes.size
        for (idx in 0 until initialCount) {
            var foe = foes[idx]
            if (!foe.isAlive) continue

            foe = foe.copy(block = 0)
            if (foe.stats.burn > 0) {
                val burnDmg = foe.stats.burn
                val absorbed = min(foe.block, burnDmg)
                val hpDmg = burnDmg - absorbed
                val actualLost = min(foe.hp, hpDmg)
                foe = foe.copy(
                    block = foe.block - absorbed,
                    hp = max(0, foe.hp - hpDmg),
                    stats = foe.stats.copy(burn = foe.stats.burn - 1)
                )
                events.add(CombatEvent.FoeDamaged(idx, actualLost, absorbed))
                if (!foe.isAlive) {
                    foes[idx] = foe
                    continue
                }
            }

            val move = intent(foe)
            val boost = if (foe.elite) 1.25 else 1.0
            val foeAscAtk = (if (!foeDef(foe.kind).isBoss) ascAtkNonBoss else 1.0) * ascAtkAll

            when (move) {
                is FoeMove.Attack -> {
                    repeat(move.hits) {
                        val scaled = (move.damage * boost * run.diff.factor * (1.0 + run.act * 0.04) * foeAscAtk).roundToInt()
                        var dmg = hitFor(scaled, foe.stats, me)
                        val absorbed = min(blk, dmg)
                        blk -= absorbed
                        dmg -= absorbed
                        val actualLost = min(hp, dmg)
                        hp = max(0, hp - dmg)
                        if (actualLost > 0) tookDmg = true
                        events.add(CombatEvent.PlayerDamaged(hpLost = actualLost, blockAbsorbed = absorbed))

                        if (RelicId.THORN in run.relics && foe.isAlive) {
                            val thornAbs = min(foe.block, 3)
                            val thornHp = 3 - thornAbs
                            val thornLost = min(foe.hp, thornHp)
                            foe = foe.copy(
                                block = foe.block - thornAbs,
                                hp = max(0, foe.hp - thornHp)
                            )
                            events.add(CombatEvent.FoeDamaged(idx, thornLost, thornAbs))
                        }
                    }
                }
                is FoeMove.Block -> {
                    foe = foe.copy(block = foe.block + (move.amount * boost).roundToInt())
                }
                is FoeMove.Buff -> {
                    foe = foe.copy(stats = foe.stats.copy(might = foe.stats.might + move.might))
                    // Act 1 Boss Special Mechanic: The Hollow King summons a Cave Bats minion when buffing!
                    if (foe.kind == FoeKind.KING && foes.count { it.isAlive } < 2 && foes.size < 3) {
                        val batHp = (foeDef(FoeKind.BATS).baseHp * run.diff.factor * (1.0 + run.act * 0.06)).roundToInt().coerceAtLeast(8)
                        foes.add(FoeState(kind = FoeKind.BATS, hp = batHp, maxHp = batHp))
                        events.add(CombatEvent.FoeSummoned)
                    }
                }
                is FoeMove.Weak -> {
                    me = me.copy(weak = me.weak + move.stacks)
                }
                is FoeMove.Burn -> {
                    me = me.copy(burn = me.burn + move.stacks)
                    // Act 3 Boss Special Mechanic: The Ash Titan shuffles a Charred Scar curse into discard!
                    if (foe.kind == FoeKind.TITAN) {
                        disc.add(CardInstance(uid = nextUid++, id = "burnscar", upgraded = false))
                    }
                }
            }

            foe = foe.copy(
                step = foe.step + 1,
                stats = foe.stats.copy(
                    weak = max(0, foe.stats.weak - 1),
                    expo = max(0, foe.stats.expo - 1)
                )
            )
            foes[idx] = foe
        }

        val updatedFight = fight.copy(
            foes = foes,
            hand = keptHand,
            discardPile = disc,
            block = blk,
            playerStats = me,
            tookHpDamage = tookDmg
        )

        if (hp <= 0) {
            events.add(CombatEvent.RunEnded(won = false))
            return ActionResult(
                run.copy(hp = 0, fight = updatedFight, phase = RunPhase.OVER, nextUid = nextUid, seed = rng.seed),
                succeeded = true,
                events = events
            )
        }

        var nextRun = checkWin(run.copy(hp = hp, fight = updatedFight, nextUid = nextUid), rng, events)
        if (nextRun.phase == RunPhase.FIGHT) {
            nextRun = beginTurn(nextRun, rng, events)
        }
        return ActionResult(nextRun.copy(seed = rng.seed), succeeded = true, events = events)
    }

    private fun checkWin(
        run: RunState,
        rng: Mulberry32Rng,
        events: MutableList<CombatEvent>
    ): RunState {
        val fight = run.fight ?: return run
        var kills = run.kills
        val updatedFoes = fight.foes.mapIndexed { idx, foe ->
            if (!foe.isAlive && !foe.dead) {
                kills++
                events.add(CombatEvent.FoeDefeated(idx))
                foe.copy(dead = true)
            } else {
                foe
            }
        }
        if (updatedFoes.any { it.isAlive }) {
            return run.copy(kills = kills, fight = fight.copy(foes = updatedFoes))
        }

        val untouchable = run.untouchableBossWin || (fight.rewardTier == FightRewardTier.BOSS && !fight.tookHpDamage)
        var hp = run.hp
        if (RelicId.PHOENIX in run.relics) {
            val healed = min(run.maxHp - hp, 6)
            hp += healed
            if (healed > 0) events.add(CombatEvent.PlayerHealed(healed))
        }
        val goldMult = (if (RelicId.IDOL in run.relics) 1.25 else 1.0) *
            (if (RelicId.GREED_CHALICE in run.relics) 1.40 else 1.0)
        val actHealRatio = if (run.ascension >= 4) 0.4 else 0.6

        return if (fight.rewardTier == FightRewardTier.BOSS) {
            if (!run.isEndless && run.act >= ACTS - 1) {
                events.add(CombatEvent.RunEnded(won = true))
                run.copy(
                    hp = hp,
                    kills = kills,
                    fight = null,
                    conqueredAct3 = true,
                    untouchableBossWin = untouchable,
                    phase = RunPhase.WON
                )
            } else {
                events.add(CombatEvent.FightWon)
                val nextAct = run.act + 1
                val nextMap = makeMap(rng, run.ascension)
                val actHeal = ceil((run.maxHp - hp) * actHealRatio).toInt()
                val healedHp = min(run.maxHp, hp + actHeal)
                val bossChoices = pickBossRelicChoices(run.relics, rng)
                val fallbackRelic = if (bossChoices.isEmpty()) pickUnownedRelic(run.relics, rng) else null
                val offer = RewardOffer(
                    cards = rewardCards(run.heroClass, rng, minRare = 2),
                    gold = (90.0 * goldMult).roundToInt(),
                    relic = fallbackRelic,
                    bossRelicChoices = bossChoices,
                    potion = rng.pick(POTION_POOL)
                )
                run.copy(
                    act = nextAct,
                    map = nextMap,
                    currentNode = -1,
                    floor = -1,
                    hp = healedHp,
                    kills = kills,
                    fight = null,
                    offer = offer,
                    untouchableBossWin = untouchable,
                    phase = RunPhase.REWARD
                )
            }
        } else {
            events.add(CombatEvent.FightWon)
            val isElite = fight.rewardTier == FightRewardTier.ELITE
            val baseGold = if (isElite) 35.0 else 14.0
            val gold = (baseGold * goldMult + rng.nextDouble() * 8.0).roundToInt()
            val potionDrop = if (isElite || rng.nextDouble() < 0.45) rng.pick(POTION_POOL) else null
            val offer = RewardOffer(
                cards = rewardCards(run.heroClass, rng, minRare = if (isElite) 2 else 1),
                gold = gold,
                relic = if (isElite) pickUnownedRelic(run.relics, rng) else null,
                potion = potionDrop
            )
            run.copy(
                hp = hp,
                kills = kills,
                fight = null,
                offer = offer,
                phase = RunPhase.REWARD
            )
        }
    }

    private fun pickBossRelicChoices(owned: List<RelicId>, rng: Mulberry32Rng): List<RelicId> {
        val available = BOSS_RELIC_POOL.filter { it !in owned }
        if (available.isEmpty()) return emptyList()
        return rng.shuffle(available).take(3)
    }

    private fun rewardCards(heroClass: HeroClass, rng: Mulberry32Rng, minRare: Int): List<String> {
        val pool = cardPoolForHero(heroClass)
        val out = mutableListOf<String>()
        while (out.size < 3) {
            val id = rng.pick(pool)
            if (id in out) continue
            if (cardDef(id).rare < minRare && rng.nextDouble() < 0.35) continue
            out.add(id)
        }
        return out
    }

    private fun pickUnownedRelic(owned: List<RelicId>, rng: Mulberry32Rng): RelicId? {
        val available = RELIC_POOL.filter { it !in owned }
        return if (available.isNotEmpty()) rng.pick(available) else null
    }

    // ---------- Between fights ----------

    fun takeRewardCard(run: RunState, cardId: String?): ActionResult {
        val offer = run.offer ?: return ActionResult(run, succeeded = false)
        var nextUid = run.nextUid
        val nextDeck = if (cardId != null && cardId in offer.cards) {
            run.deck + CardInstance(uid = nextUid++, id = cardId, upgraded = false)
        } else {
            run.deck
        }
        val nextRelics = if (offer.relic != null && offer.relic !in run.relics) run.relics + offer.relic else run.relics
        return ActionResult(
            run.copy(
                deck = nextDeck,
                gold = run.gold + offer.gold,
                relics = nextRelics,
                offer = null,
                phase = RunPhase.MAP,
                nextUid = nextUid
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun canRestHeal(run: RunState): Boolean = RelicId.OATHBREAKER !in run.relics

    fun restHeal(run: RunState): ActionResult {
        if (run.phase != RunPhase.REST || !canRestHeal(run)) return ActionResult(run, succeeded = false)
        val amount = ceil(run.maxHp * 0.3).toInt()
        val healed = min(run.maxHp - run.hp, amount)
        return ActionResult(
            run.copy(hp = run.hp + healed, phase = RunPhase.MAP),
            succeeded = true,
            events = if (healed > 0) listOf(CombatEvent.PlayerHealed(healed)) else emptyList()
        )
    }

    fun restUpgrade(run: RunState, deckIndex: Int): ActionResult {
        if (run.phase != RunPhase.REST) return ActionResult(run, succeeded = false)
        val target = run.deck.getOrNull(deckIndex)
        if (target == null || target.upgraded || cardDef(target.id).type == CardType.CURSE) {
            return ActionResult(run, succeeded = false)
        }
        val nextDeck = run.deck.mapIndexed { idx, c -> if (idx == deckIndex) c.copy(upgraded = true) else c }
        return ActionResult(
            run.copy(deck = nextDeck, phase = RunPhase.MAP),
            succeeded = true
        )
    }

    fun shopBuyCard(run: RunState, shopIndex: Int): ActionResult {
        val shop = run.shop
        if (shop == null || run.phase != RunPhase.SHOP) return ActionResult(run, succeeded = false)
        val cardId = shop.cards.getOrNull(shopIndex) ?: return ActionResult(run, succeeded = false)
        val price = cardPrice(cardId, run.ascension)
        if (run.gold < price) return ActionResult(run, succeeded = false)
        val nextShopCards = shop.cards.toMutableList().apply { removeAt(shopIndex) }
        val nextUid = run.nextUid + 1
        return ActionResult(
            run.copy(
                gold = run.gold - price,
                deck = run.deck + CardInstance(uid = run.nextUid, id = cardId, upgraded = false),
                shop = shop.copy(cards = nextShopCards),
                nextUid = nextUid
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun shopBuyRelic(run: RunState): ActionResult {
        val shop = run.shop
        if (shop == null || run.phase != RunPhase.SHOP) return ActionResult(run, succeeded = false)
        val relic = shop.relic ?: return ActionResult(run, succeeded = false)
        val price = relicPrice(run.ascension)
        if (run.gold < price) return ActionResult(run, succeeded = false)
        return ActionResult(
            run.copy(
                gold = run.gold - price,
                relics = run.relics + relic,
                shop = shop.copy(relic = null)
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun shopBuyPotion(run: RunState): ActionResult {
        val shop = run.shop
        if (shop == null || run.phase != RunPhase.SHOP) return ActionResult(run, succeeded = false)
        val potion = shop.potion ?: return ActionResult(run, succeeded = false)
        val price = potionPrice(run.ascension)
        if (run.gold < price || run.potions.size >= MAX_POTIONS) {
            return ActionResult(run, succeeded = false)
        }
        return ActionResult(
            run.copy(
                gold = run.gold - price,
                potions = run.potions + potion,
                shop = shop.copy(potion = null)
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun shopRemoveCard(run: RunState, deckIndex: Int): ActionResult {
        val shop = run.shop
        if (shop == null || run.phase != RunPhase.SHOP || shop.removed) {
            return ActionResult(run, succeeded = false)
        }
        val price = removePrice(run.ascension)
        if (run.gold < price || run.deck.size <= MIN_DECK_SIZE_FOR_REMOVE || deckIndex !in run.deck.indices) {
            return ActionResult(run, succeeded = false)
        }
        val removedCard = run.deck[deckIndex]
        val wasCurse = cardDef(removedCard.id).type == CardType.CURSE
        val nextDeck = run.deck.toMutableList().apply { removeAt(deckIndex) }
        return ActionResult(
            run.copy(
                gold = run.gold - price,
                deck = nextDeck,
                shop = shop.copy(removed = true),
                cursesPurged = run.cursesPurged + if (wasCurse) 1 else 0
            ),
            succeeded = true,
            events = listOf(CombatEvent.GoldGained)
        )
    }

    fun enterEndlessAct(run: RunState): ActionResult {
        if (run.phase != RunPhase.WON) return ActionResult(run, succeeded = false)
        val rng = Mulberry32Rng(run.seed)
        val nextAct = run.act + 1
        val nextMap = makeMap(rng, run.ascension)
        val actHealRatio = if (run.ascension >= 4) 0.4 else 0.6
        val actHeal = ceil((run.maxHp - run.hp) * actHealRatio).toInt()
        val healedHp = min(run.maxHp, run.hp + actHeal)
        val goldMult = (if (RelicId.IDOL in run.relics) 1.25 else 1.0) *
            (if (RelicId.GREED_CHALICE in run.relics) 1.40 else 1.0)
        val bossChoices = pickBossRelicChoices(run.relics, rng)
        val fallbackRelic = if (bossChoices.isEmpty()) pickUnownedRelic(run.relics, rng) else null
        val offer = RewardOffer(
            cards = rewardCards(run.heroClass, rng, minRare = 2),
            gold = (90.0 * goldMult).roundToInt(),
            relic = fallbackRelic,
            bossRelicChoices = bossChoices,
            potion = rng.pick(POTION_POOL)
        )
        return ActionResult(
            state = run.copy(
                isEndless = true,
                conqueredAct3 = true,
                act = nextAct,
                map = nextMap,
                currentNode = -1,
                floor = -1,
                hp = healedHp,
                offer = offer,
                phase = RunPhase.REWARD,
                seed = rng.seed
            ),
            succeeded = true,
            events = listOf(CombatEvent.FightWon)
        )
    }

    fun shopLeave(run: RunState): ActionResult {
        if (run.shop == null || run.phase != RunPhase.SHOP) return ActionResult(run, succeeded = false)
        return ActionResult(
            run.copy(shop = null, phase = RunPhase.MAP),
            succeeded = true
        )
    }

    private class MutableMapNode(
        val floor: Int,
        val lane: Float,
        val kind: NodeKind,
        val next: MutableList<Int> = mutableListOf()
    )
}
