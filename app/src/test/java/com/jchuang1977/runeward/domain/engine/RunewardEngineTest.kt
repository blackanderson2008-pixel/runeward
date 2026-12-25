package com.jchuang1977.runeward.domain.engine

import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.EventId
import com.jchuang1977.runeward.domain.model.FightRewardTier
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.FoeMove
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.NodeKind
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.domain.model.ShopState
import com.jchuang1977.runeward.domain.model.StatBlock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunewardEngineTest {

    private fun fightWith(run: RunState, kinds: List<FoeKind>, handIds: List<String>): RunState {
        val started = RunewardEngine.startFight(run, kinds, FightRewardTier.FIGHT).state
        val fight = started.fight!!
        val hand = handIds.mapIndexed { i, id -> CardInstance(uid = 1000L + i, id = id) }
        return started.copy(fight = fight.copy(hand = hand, energy = 3))
    }

    @Test
    fun startsWithTenCardsAndOpenFirstFloor() {
        val run = RunewardEngine.createRun(1u)
        assertEquals(10, run.deck.size)
        val open = RunewardEngine.availableChoices(run)
        assertTrue(open.isNotEmpty())
        assertTrue(open.all { run.map[it].floor == 0 })
    }

    @Test
    fun mapsLeadFromFirstFloorToSingleBossWithRestBeforeBoss() {
        for (seed in 1u until 30u) {
            val map = RunewardEngine.makeMap(Mulberry32Rng(seed))
            assertEquals(1, map.count { it.kind == NodeKind.BOSS })
            assertTrue(map.all { it.floor == GameCatalog.FLOORS - 1 || it.next.isNotEmpty() })
            assertTrue(map.filter { it.floor == GameCatalog.FLOORS - 2 }.all { it.kind == NodeKind.REST })
        }
    }

    @Test
    fun strikesDealDamageThroughBlockAndGuardsGiveBlock() {
        var run = fightWith(RunewardEngine.createRun(2u), listOf(FoeKind.GOLEM), listOf("strike", "guard"))
        val foe = run.fight!!.foes[0]
        val initialHp = foe.hp
        run = run.copy(
            fight = run.fight.copy(
                foes = listOf(foe.copy(block = 4))
            )
        )

        val afterStrike = RunewardEngine.playCard(run, 0, 0)
        assertTrue(afterStrike.succeeded)
        val strikeFight = afterStrike.state.fight!!
        assertEquals(initialHp - 2, strikeFight.foes[0].hp)
        assertEquals(0, strikeFight.foes[0].block)

        val afterGuard = RunewardEngine.playCard(afterStrike.state, 0)
        assertTrue(afterGuard.succeeded)
        val guardFight = afterGuard.state.fight!!
        assertEquals(5, guardFight.block)
        assertEquals(1, guardFight.energy)
    }

    @Test
    fun cardsCostEnergyAndRejectWhenInsufficient() {
        val run = fightWith(RunewardEngine.createRun(3u), listOf(FoeKind.GOLEM), listOf("smite", "smite"))
        val first = RunewardEngine.playCard(run, 0)
        assertTrue(first.succeeded)
        val second = RunewardEngine.playCard(first.state, 0)
        assertFalse(second.succeeded)
        assertEquals(1, second.state.fight!!.hand.size)
    }

    @Test
    fun weakExposedAndMightModifyDamageCorrectly() {
        val base = StatBlock()
        assertEquals(10, RunewardEngine.hitFor(10, base, base))
        assertEquals(7, RunewardEngine.hitFor(10, base.copy(weak = 1), base))
        assertEquals(15, RunewardEngine.hitFor(10, base, base.copy(expo = 1)))
        assertEquals(12, RunewardEngine.hitFor(10, base.copy(might = 2), base))
    }

    @Test
    fun areaCardsHitEveryFoeAndBurnTicksOnTheirTurn() {
        val run = fightWith(RunewardEngine.createRun(4u), listOf(FoeKind.GOLEM, FoeKind.GOLEM), listOf("inferno"))
        val startHp = run.fight!!.foes.map { it.hp }
        val played = RunewardEngine.playCard(run, 0).state
        played.fight!!.foes.forEachIndexed { idx, foe ->
            assertEquals(startHp[idx] - 6, foe.hp)
            assertEquals(3, foe.stats.burn)
        }
        val ended = RunewardEngine.endTurn(played).state
        ended.fight!!.foes.forEachIndexed { idx, foe ->
            assertTrue(foe.hp <= startHp[idx] - 9)
        }
        assertFalse(RunewardEngine.needsTarget(CardInstance(1, "inferno")))
        assertTrue(RunewardEngine.needsTarget(CardInstance(2, "strike")))
    }

    @Test
    fun foesCarryOutShownIntentAndNextTurnDrawsFive() {
        var run = fightWith(RunewardEngine.createRun(5u), listOf(FoeKind.RAIDER), emptyList())
        val foe = run.fight!!.foes[0].copy(step = 0)
        run = run.copy(fight = run.fight.copy(foes = listOf(foe)))
        assertEquals(FoeMove.Attack(8), RunewardEngine.intent(foe))

        val prevHp = run.hp
        val expectedDmg = RunewardEngine.previewFoeAttackDamage(run, foe, FoeMove.Attack(8))
        val after = RunewardEngine.endTurn(run).state

        assertEquals(prevHp - expectedDmg, after.hp)
        val afterFight = after.fight!!
        assertEquals(1, afterFight.foes[0].step)
        assertEquals(5, afterFight.hand.size)
        assertEquals(2, afterFight.turn)
    }

    @Test
    fun winningFightOffersCardsAndGoldAndSkippingStillPays() {
        var run = fightWith(RunewardEngine.createRun(6u), listOf(FoeKind.SLIME), listOf("smite"))
        val fight = run.fight!!
        run = run.copy(fight = fight.copy(foes = listOf(fight.foes[0].copy(hp = 5))))

        val afterKill = RunewardEngine.playCard(run, 0).state
        assertEquals(RunPhase.REWARD, afterKill.phase)
        val offer = afterKill.offer!!
        assertEquals(3, offer.cards.size)

        val expectedGold = afterKill.gold + offer.gold
        val picked = offer.cards[0]
        val afterTake = RunewardEngine.takeRewardCard(afterKill, picked).state

        assertEquals(picked, afterTake.deck.last().id)
        assertEquals(expectedGold, afterTake.gold)
        assertEquals(RunPhase.MAP, afterTake.phase)
        assertEquals(1, afterTake.kills)
    }

    @Test
    fun upgradesRaiseNumbersOrDrawAndEnergyWhenNoNumericStats() {
        assertEquals(9, RunewardEngine.effectiveCard(CardInstance(1, "strike", upgraded = true)).dmg)
        assertEquals(4, RunewardEngine.effectiveCard(CardInstance(2, "insight", upgraded = true)).draw)
        assertEquals(3, RunewardEngine.effectiveCard(CardInstance(3, "surge", upgraded = true)).en)
        assertEquals(3, RunewardEngine.effectiveCard(CardInstance(4, "bash", upgraded = true)).expo)
        assertTrue(GameCatalog.CARD_POOL.all { GameCatalog.cardDef(it).rare > 0 })
    }

    @Test
    fun restHealsOrUpgradesAndShopSellsAndRemovesOnce() {
        var run = RunewardEngine.createRun(7u).copy(hp = 30, phase = RunPhase.REST)
        run = RunewardEngine.restHeal(run).state
        assertEquals(54, run.hp)

        run = run.copy(phase = RunPhase.REST)
        run = RunewardEngine.restUpgrade(run, 0).state
        assertTrue(run.deck[0].upgraded)

        run = run.copy(
            phase = RunPhase.SHOP,
            gold = 500,
            shop = ShopState(cards = listOf("rage"), relic = RelicId.OAK, removed = false)
        )
        val boughtCard = RunewardEngine.shopBuyCard(run, 0)
        assertTrue(boughtCard.succeeded)
        val boughtRelic = RunewardEngine.shopBuyRelic(boughtCard.state)
        assertTrue(boughtRelic.succeeded)
        assertTrue(RelicId.OAK in boughtRelic.state.relics)

        val sizeBeforeRemove = boughtRelic.state.deck.size
        val removedOnce = RunewardEngine.shopRemoveCard(boughtRelic.state, 0)
        assertTrue(removedOnce.succeeded)
        val removedTwice = RunewardEngine.shopRemoveCard(removedOnce.state, 0)
        assertFalse(removedTwice.succeeded)
        assertEquals(sizeBeforeRemove - 1, removedTwice.state.deck.size)
    }

    @Test
    fun steppingOntoNodeStartsEncounterOrMystery() {
        var run = RunewardEngine.createRun(8u)
        val firstChoice = RunewardEngine.availableChoices(run).first()
        val updatedMap = run.map.toMutableList().apply {
            this[firstChoice] = this[firstChoice].copy(kind = NodeKind.FIGHT)
        }
        run = run.copy(map = updatedMap)

        val entered = RunewardEngine.enterNode(run, firstChoice)
        assertTrue(entered.succeeded)
        assertEquals(RunPhase.FIGHT, entered.state.phase)
        assertFalse(RunewardEngine.enterNode(entered.state, firstChoice).succeeded)

        // Branching Event node
        var eventRun = RunewardEngine.createRun(9u)
        val eChoice = RunewardEngine.availableChoices(eventRun).first()
        eventRun = eventRun.copy(
            map = eventRun.map.toMutableList().apply {
                this[eChoice] = this[eChoice].copy(kind = NodeKind.EVENT)
            }
        )
        val eventRes = RunewardEngine.enterNode(eventRun, eChoice)
        assertTrue(eventRes.succeeded)
        assertEquals(RunPhase.EVENT, eventRes.state.phase)
        assertNotNull(eventRes.state.activeEvent)
        val afterChoice = RunewardEngine.chooseEventOption(eventRes.state, 1)
        assertTrue(afterChoice.succeeded)
        assertEquals(RunPhase.MAP, afterChoice.state.phase)
        assertNull(afterChoice.state.activeEvent)
    }

    @Test
    fun beatingThirdBossWinsRunAndScoresOver5000() {
        var run = RunewardEngine.createRun(10u).copy(act = 2)
        run = RunewardEngine.startFight(run, listOf(FoeKind.TITAN), FightRewardTier.BOSS).state
        val fight = run.fight!!
        run = run.copy(
            fight = fight.copy(
                hand = listOf(CardInstance(999, "smite")),
                foes = listOf(fight.foes[0].copy(hp = 1))
            )
        )
        val after = RunewardEngine.playCard(run, 0).state
        assertEquals(RunPhase.WON, after.phase)
        assertTrue(RunewardEngine.calculateScore(after) > 5000)
    }

    @Test
    fun relicsApplyStartOfFightAndTurnBonuses() {
        val run = RunewardEngine.createRun(11u).copy(
            relics = listOf(
                RelicId.WHETSTONE,
                RelicId.OAK,
                RelicId.LANTERN,
                RelicId.SATCHEL,
                RelicId.CROWN,
                RelicId.HEXSTONE
            )
        )
        val started = RunewardEngine.startFight(run, listOf(FoeKind.SLIME), FightRewardTier.FIGHT).state
        val fight = started.fight!!
        assertEquals(1, fight.playerStats.might)
        assertEquals(8, fight.block)
        assertEquals(5, fight.energy) // 3 base + 1 crown + 1 lantern (turn 1)
        assertEquals(7, fight.hand.size) // 5 base + 2 satchel (turn 1)
        assertEquals(1, fight.foes[0].stats.weak)
    }

    @Test
    fun recklessNeverKillsPlayerAndExhaustPowerMoveToExhaustPile() {
        var run = fightWith(
            RunewardEngine.createRun(12u).copy(hp = 2),
            listOf(FoeKind.GOLEM),
            listOf("reckless", "surge", "rage")
        )
        run = RunewardEngine.playCard(run, 0).state
        assertEquals(1, run.hp) // minimum 1 HP

        run = RunewardEngine.playCard(run, 0).state // surge (exhaust)
        run = RunewardEngine.playCard(run, 0).state // rage (pow)
        val endFight = run.fight!!
        assertEquals(2, endFight.exhaustPile.size)
        assertEquals(1, endFight.discardPile.size)
    }

    @Test
    fun thornAndBurnCanKillFoeDuringEnemyTurnAndTriggerWin() {
        var run = RunewardEngine.createRun(13u).copy(relics = listOf(RelicId.THORN, RelicId.PHOENIX), hp = 50)
        run = fightWith(run, listOf(FoeKind.RAIDER), emptyList())
        val fight = run.fight!!
        run = run.copy(
            fight = fight.copy(
                foes = listOf(fight.foes[0].copy(hp = 3, step = 0))
            )
        )
        val after = RunewardEngine.endTurn(run).state
        assertEquals(RunPhase.REWARD, after.phase)
        assertNull(after.fight)
        assertEquals(1, after.kills)
    }

    @Test
    fun actOneBossAdvancesActHealsSixtyPercentAndOffersThreeBossRelics() {
        var run = RunewardEngine.createRun(14u).copy(act = 0, hp = 30, relics = emptyList())
        run = RunewardEngine.startFight(run, listOf(FoeKind.KING), FightRewardTier.BOSS).state
        val fight = run.fight!!
        run = run.copy(
            fight = fight.copy(
                hand = listOf(CardInstance(777, "smite")),
                foes = listOf(fight.foes[0].copy(hp = 1))
            )
        )
        val after = RunewardEngine.playCard(run, 0).state
        assertEquals(1, after.act)
        assertEquals(RunPhase.REWARD, after.phase)
        assertEquals(60, after.hp) // 30 + ceil(50 * 0.6) = 60
        assertEquals(3, after.offer!!.bossRelicChoices.size)
        val chosen = after.offer.bossRelicChoices.first()
        val equipped = RunewardEngine.chooseBossRelic(after, chosen)
        assertTrue(equipped.succeeded)
        assertTrue(chosen in equipped.state.relics)
        assertTrue(equipped.state.offer!!.bossRelicChoices.isEmpty())
    }

    @Test
    fun runStateSerializesAndDeserializesLosslessly() {
        val run = RunewardEngine.startFight(
            RunewardEngine.createRun(42u, Difficulty.HARD),
            listOf(FoeKind.KNIGHT, FoeKind.WITCH),
            FightRewardTier.ELITE
        ).state
        val encoded = Json.encodeToString(run)
        val decoded = Json.decodeFromString<RunState>(encoded)
        assertEquals(run, decoded)
    }

    @Test
    fun hotCoalPreviewAddsOneBurnAndDailySeedIsDeterministic() {
        val ember = CardInstance(1, "ember")
        assertEquals(2, RunewardEngine.previewCardBurn(emptyList(), ember))
        assertEquals(3, RunewardEngine.previewCardBurn(listOf(RelicId.COAL), ember))

        val seedA = RunewardEngine.dailySeedForDate("2026-12-25")
        val seedB = RunewardEngine.dailySeedForDate("2026-12-25")
        val seedC = RunewardEngine.dailySeedForDate("2026-12-26")
        assertEquals(seedA, seedB)
        assertFalse(seedA == seedC)
    }

    @Test
    fun endlessAscensionContinuesPastActThreeWithScalingActs() {
        var run = RunewardEngine.createRun(15u).copy(act = 2, hp = 40)
        run = RunewardEngine.startFight(run, listOf(FoeKind.TITAN), FightRewardTier.BOSS).state
        val fight = run.fight!!
        run = run.copy(
            fight = fight.copy(
                hand = listOf(CardInstance(888, "smite")),
                foes = listOf(fight.foes[0].copy(hp = 1))
            )
        )
        val won = RunewardEngine.playCard(run, 0).state
        assertEquals(RunPhase.WON, won.phase)
        assertTrue(won.conqueredAct3)

        val endlessRes = RunewardEngine.enterEndlessAct(won)
        assertTrue(endlessRes.succeeded)
        val act4 = endlessRes.state
        assertTrue(act4.isEndless)
        assertEquals(3, act4.act) // Act 4 (0-indexed = 3)
        assertEquals(RunPhase.REWARD, act4.phase)
        assertTrue(act4.hp >= 64)

        val act4Map = RunewardEngine.takeRewardCard(act4, null).state
        val firstNode = RunewardEngine.availableChoices(act4Map).first()
        val entered = RunewardEngine.enterNode(act4Map, firstNode)
        assertTrue(entered.succeeded)
    }

    @Test
    fun phase1BuildAroundSynergiesWorkCorrectly() {
        // 1. Shield Slam + Aegis Retain Block
        var run = fightWith(RunewardEngine.createRun(20u), listOf(FoeKind.GOLEM), listOf("aegis", "shieldslam"))
        val foeHpBefore = run.fight!!.foes[0].hp
        run = run.copy(fight = run.fight!!.copy(energy = 5))
        run = RunewardEngine.playCard(run, 0).state // aegis -> +10 block, retainBlock = true
        assertEquals(10, run.fight!!.block)
        assertTrue(run.fight!!.retainBlock)
        run = RunewardEngine.playCard(run, 0, 0).state // shieldslam -> 10 dmg
        assertEquals(foeHpBefore - 10, run.fight!!.foes[0].hp)

        // 2. Detonate+ doubles Burn and triggers burn damage
        var burnRun = fightWith(RunewardEngine.createRun(21u), listOf(FoeKind.GOLEM), listOf("kindle"))
        burnRun = burnRun.copy(
            fight = burnRun.fight!!.copy(
                hand = listOf(CardInstance(1, "kindle"), CardInstance(2, "detonate", upgraded = true)),
                energy = 3
            )
        )
        val gHp = burnRun.fight!!.foes[0].hp
        burnRun = RunewardEngine.playCard(burnRun, 0, 0).state // +6 burn
        burnRun = RunewardEngine.playCard(burnRun, 0, 0).state // double to 12 & deal 12 dmg
        assertEquals(12, burnRun.fight!!.foes[0].stats.burn)
        assertEquals(gHp - 12, burnRun.fight!!.foes[0].hp)

        // 3. Blood Pact + Bloodlet self-damage combo
        var bloodRun = fightWith(RunewardEngine.createRun(22u), listOf(FoeKind.GOLEM), listOf("bloodpact", "bloodlet"))
        bloodRun = RunewardEngine.playCard(bloodRun, 0).state // bloodpact +1
        bloodRun = RunewardEngine.playCard(bloodRun, 0).state // bloodlet (-3 HP, +2 en, +1 draw + bloodpact +1 might +1 draw)
        assertEquals(1, bloodRun.fight!!.playerStats.might)
        assertEquals(2, bloodRun.fight!!.hand.size)

        // 4. Momentum triggers every 3 cards played in a turn
        var momRun = fightWith(RunewardEngine.createRun(23u), listOf(FoeKind.GOLEM), listOf("momentum", "jab", "jab"))
        momRun = RunewardEngine.playCard(momRun, 0).state // card 1 (energy 2)
        momRun = RunewardEngine.playCard(momRun, 0, 0).state // card 2 (energy 2)
        momRun = RunewardEngine.playCard(momRun, 0, 0).state // card 3 -> +1 energy, +4 block
        assertEquals(3, momRun.fight!!.energy)
        assertEquals(4, momRun.fight!!.block)
    }

    @Test
    fun tacticalPotionsAndBranchingEventsWorkCorrectly() {
        var run = fightWith(
            RunewardEngine.createRun(24u).copy(
                hp = 50,
                potions = listOf(PotionId.FIRE, PotionId.BLOCK, PotionId.VITAL)
            ),
            listOf(FoeKind.GOLEM),
            emptyList()
        )
        val hp0 = run.fight!!.foes[0].hp
        run = RunewardEngine.usePotion(run, 0, 0).state // Fire potion deals 20
        assertEquals(hp0 - 20, run.fight!!.foes[0].hp)
        run = RunewardEngine.usePotion(run, 0).state // Block potion +12
        assertEquals(12, run.fight!!.block)
        run = RunewardEngine.usePotion(run, 0).state // Vital potion +20 HP
        assertEquals(70, run.hp)
        assertTrue(run.potions.isEmpty())

        // Test Sunken Vault risky option
        val evRun = RunewardEngine.createRun(25u).copy(
            phase = RunPhase.EVENT,
            activeEvent = EventId.SUNKEN_VAULT,
            gold = 10,
            hp = 50
        )
        val afterEv = RunewardEngine.chooseEventOption(evRun, 0).state
        assertEquals(RunPhase.MAP, afterEv.phase)
        assertEquals(120, afterEv.gold)
        assertEquals(42, afterEv.hp)
    }

    @Test
    fun heroClassesAscensionKeywordsAndBossMechanicsWork() {
        // 1. Hero classes start with distinct relics & decks; Ascension 3 adds Doubt curse, A7 lowers HP to 72
        val rogue = RunewardEngine.createRun(30u, heroClass = HeroClass.SHADOW_ROGUE, ascension = 7)
        assertTrue(RelicId.SATCHEL in rogue.relics)
        assertEquals(72, rogue.maxHp)
        assertTrue(rogue.deck.any { it.id == "doubt" })
        assertTrue(rogue.deck.any { it.id == "phantomstep" })

        val seer = RunewardEngine.createRun(31u, heroClass = HeroClass.ARCANE_SEER)
        assertTrue(RelicId.LANTERN in seer.relics)
        assertTrue(seer.deck.any { it.id == "insight" })

        // 2. Oathbreaker blocks campfire healing; Eternal Vault preserves block
        val oathRun = RunewardEngine.createRun(32u).copy(phase = RunPhase.REST, relics = listOf(RelicId.OATHBREAKER), hp = 40)
        assertFalse(RunewardEngine.canRestHeal(oathRun))
        assertFalse(RunewardEngine.restHeal(oathRun).succeeded)

        // 3. Innate guaranteed turn 1, Retain stays in hand, Curse unplayable & burnscar deals 2 dmg
        var kwRun = fightWith(
            RunewardEngine.createRun(33u).copy(relics = listOf(RelicId.ETERNAL_VAULT), hp = 50),
            listOf(FoeKind.GOLEM),
            listOf("smite", "burnscar")
        )
        kwRun = kwRun.copy(fight = kwRun.fight!!.copy(block = 15, foes = listOf(kwRun.fight!!.foes[0].copy(step = 0))))
        assertFalse(RunewardEngine.playCard(kwRun, 1).succeeded) // burnscar is unplayable
        val afterEnd = RunewardEngine.endTurn(kwRun).state
        assertEquals(48, afterEnd.hp) // burnscar dealt 2 dmg
        assertTrue(afterEnd.fight!!.hand.any { it.id == "smite" }) // retained!
        assertEquals(15, afterEnd.fight!!.block) // Eternal Vault kept block!

        // 4. Boss mechanics: Twin Hag phase 2 at <= 50% HP; Hollow King summons Bats on Buff; Titan adds burnscar on Burn
        var hagRun = fightWith(RunewardEngine.createRun(34u), listOf(FoeKind.HAG), listOf("smite"))
        val hag = hagRun.fight!!.foes[0]
        hagRun = hagRun.copy(fight = hagRun.fight!!.copy(foes = listOf(hag.copy(hp = hag.maxHp / 2 + 5))))
        val afterHitHag = RunewardEngine.playCard(hagRun, 0, 0).state
        assertTrue(afterHitHag.fight!!.foes[0].phase2Triggered)
        assertEquals(16, afterHitHag.fight!!.foes[0].block)

        var kingRun = fightWith(RunewardEngine.createRun(35u), listOf(FoeKind.KING), emptyList())
        kingRun = kingRun.copy(fight = kingRun.fight!!.copy(foes = listOf(kingRun.fight!!.foes[0].copy(step = 1))))
        val afterKingBuff = RunewardEngine.endTurn(kingRun).state
        assertEquals(2, afterKingBuff.fight!!.foes.size) // Summoned Bats!

        var titanRun = fightWith(RunewardEngine.createRun(36u), listOf(FoeKind.TITAN), emptyList())
        titanRun = titanRun.copy(fight = titanRun.fight!!.copy(foes = listOf(titanRun.fight!!.foes[0].copy(step = 4))))
        val afterTitanBurn = RunewardEngine.endTurn(titanRun).state
        val allCards = afterTitanBurn.fight!!.let { it.drawPile + it.hand + it.discardPile }
        assertTrue(allCards.any { it.id == "burnscar" })
    }
}
