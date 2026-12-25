package com.jchuang1977.runeward.ui.screens.run

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jchuang1977.runeward.audio.RunewardAudioEngine
import com.jchuang1977.runeward.audio.SoundEffect
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.ActionResult
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.CombatEvent
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.MysteryOutcome
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.components.CombatVfxKind
import com.jchuang1977.runeward.ui.components.CombatVfxTrigger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MysteryNotice(
    val outcome: MysteryOutcome,
    val relic: RelicId? = null,
    val upgradedCardId: String? = null
)

data class FloatingFoeHit(
    val hpLost: Int = 0,
    val blockAbsorbed: Int = 0
)

data class RunUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val run: RunState? = null,
    val selectedHandIndex: Int? = null,
    val selectedTargetIndex: Int = 0,
    val foeHitNonces: Map<Int, Int> = emptyMap(),
    val floatingFoeDamage: Map<Int, FloatingFoeHit> = emptyMap(),
    val playerHitNonce: Int = 0,
    val floatingPlayerDelta: String? = null,
    val activeVfx: CombatVfxTrigger? = null,
    val mysteryNotice: MysteryNotice? = null,
    val isNewBest: Boolean = false,
    val finalScore: Int = 0
)

class RunViewModel(
    private val difficulty: Difficulty,
    private val mode: GameMode,
    private val heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
    private val ascension: Int = 0,
    private val resumeSaved: Boolean,
    private val runRepository: RunRepository,
    private val audioEngine: RunewardAudioEngine?
) : ViewModel() {

    private val _uiState = MutableStateFlow(RunUiState())
    val uiState: StateFlow<RunUiState> = _uiState.asStateFlow()

    private var recordedEnd = false
    private var vfxCounter = 0

    init {
        loadOrCreateRun()
    }

    fun loadOrCreateRun() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                recordedEnd = false
                val todayKey = LocalDate.now().toString()
                val loaded = if (resumeSaved) {
                    if (mode == GameMode.DAILY) {
                        runRepository.loadDailySavedRun(todayKey)
                    } else {
                        runRepository.loadSavedRun(difficulty)
                    }
                } else {
                    null
                }
                val run = loaded ?: createFreshState(todayKey).also {
                    runRepository.saveRun(it)
                }
                _uiState.update {
                    RunUiState(
                        isLoading = false,
                        run = run,
                        selectedTargetIndex = firstLivingFoeIndex(run)
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Error")
                }
            }
        }
    }

    private fun createFreshState(todayKey: String): RunState =
        if (mode == GameMode.DAILY) {
            RunewardEngine.createRun(
                seed = RunewardEngine.dailySeedForDate(todayKey),
                diff = Difficulty.NORMAL,
                mode = GameMode.DAILY,
                dailyDateKey = todayKey,
                heroClass = HeroClass.EMBER_KNIGHT,
                ascension = 0
            )
        } else {
            RunewardEngine.createRun(
                seed = System.currentTimeMillis().toUInt(),
                diff = difficulty,
                mode = GameMode.STANDARD,
                heroClass = heroClass,
                ascension = ascension
            )
        }

    fun startFreshRun() {
        viewModelScope.launch {
            recordedEnd = false
            val fresh = createFreshState(LocalDate.now().toString())
            runRepository.saveRun(fresh)
            _uiState.value = RunUiState(
                isLoading = false,
                run = fresh,
                selectedTargetIndex = 0
            )
        }
    }

    fun continueEndless() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.enterEndlessAct(current)
        if (!res.succeeded) return
        recordedEnd = false
        applyResult(res)
    }

    fun enterNode(nodeIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.enterNode(current, nodeIndex)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun dismissMysteryNotice() {
        _uiState.update { it.copy(mysteryNotice = null) }
    }

    fun selectTarget(foeIndex: Int) {
        val state = _uiState.value
        val fight = state.run?.fight ?: return
        if (fight.foes.getOrNull(foeIndex)?.isAlive != true) return

        val selectedCardIdx = state.selectedHandIndex
        if (selectedCardIdx != null) {
            val card = fight.hand.getOrNull(selectedCardIdx)
            if (card != null && RunewardEngine.needsTarget(card)) {
                playCard(selectedCardIdx, foeIndex)
                return
            }
        }
        _uiState.update { it.copy(selectedTargetIndex = foeIndex) }
    }

    fun tapHandCard(handIndex: Int) {
        val state = _uiState.value
        val run = state.run ?: return
        val fight = run.fight ?: return
        val card = fight.hand.getOrNull(handIndex) ?: return
        val def = RunewardEngine.effectiveCard(card)

        if (def.unplayable || def.cost > fight.energy) {
            audioEngine?.play(SoundEffect.ERROR)
            audioEngine?.vibrate(18L, 60)
            return
        }

        if (state.selectedHandIndex == handIndex) {
            val target = resolveTarget(run, state.selectedTargetIndex)
            playCard(handIndex, target)
            return
        }

        _uiState.update {
            it.copy(
                selectedHandIndex = handIndex,
                selectedTargetIndex = resolveTarget(run, it.selectedTargetIndex)
            )
        }
    }

    fun playCard(handIndex: Int, targetIndex: Int) {
        val current = _uiState.value.run ?: return
        val beforeFight = current.fight
        val playedCard = beforeFight?.hand?.getOrNull(handIndex)
        val liveIndices = beforeFight?.foes?.mapIndexedNotNull { i, f -> if (f.isAlive) i else null }.orEmpty()

        val res = RunewardEngine.playCard(current, handIndex, targetIndex)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            audioEngine?.vibrate(18L, 60)
            return
        }

        val vfx = playedCard?.let { card ->
            val def = GameCatalog.cardDef(card.id)
            val targets = if (def.aoe) liveIndices else listOf(
                if (beforeFight.foes.getOrNull(targetIndex)?.isAlive == true) targetIndex
                else liveIndices.firstOrNull() ?: 0
            )
            val kind = when {
                def.type == CardType.POW -> CombatVfxKind.POWER
                def.heal > 0 -> CombatVfxKind.HEAL
                def.burn > 0 -> CombatVfxKind.FIRE
                def.dmg > 0 -> CombatVfxKind.SLASH
                else -> CombatVfxKind.SHIELD
            }
            CombatVfxTrigger(nonce = ++vfxCounter, kind = kind, targetIndices = targets)
        }

        applyResult(res, vfx)
    }

    fun endTurn() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.endTurn(current)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun takeRewardCard(cardId: String?) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.takeRewardCard(current, cardId)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun chooseBossRelic(relic: RelicId) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.chooseBossRelic(current, relic)
        if (!res.succeeded) return
        audioEngine?.play(SoundEffect.CARD_POW)
        audioEngine?.vibrate(22L, 95)
        applyResult(res)
    }

    fun restHeal() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.restHeal(current)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun restUpgrade(deckIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.restUpgrade(current, deckIndex)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun shopBuyCard(shopIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.shopBuyCard(current, shopIndex)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun shopBuyRelic() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.shopBuyRelic(current)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun shopBuyPotion() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.shopBuyPotion(current)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun claimRewardPotion() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.claimRewardPotion(current)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun usePotion(potionIndex: Int) {
        val state = _uiState.value
        val current = state.run ?: return
        val target = resolveTarget(current, state.selectedTargetIndex)
        val potion = current.potions.getOrNull(potionIndex)
        val res = RunewardEngine.usePotion(current, potionIndex, target)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        val vfx = potion?.let { p ->
            val kind = when (p) {
                PotionId.FIRE -> CombatVfxKind.FIRE
                PotionId.BLOCK -> CombatVfxKind.SHIELD
                PotionId.MIGHT -> CombatVfxKind.POWER
                PotionId.SWIFT -> CombatVfxKind.POWER
                PotionId.VITAL -> CombatVfxKind.HEAL
            }
            CombatVfxTrigger(
                nonce = ++vfxCounter,
                kind = kind,
                targetIndices = if (p == PotionId.FIRE) listOf(target) else emptyList()
            )
        }
        applyResult(res, vfx)
    }

    fun discardPotion(potionIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.discardPotion(current, potionIndex)
        if (!res.succeeded) return
        applyResult(res)
    }

    fun chooseEventOption(optionIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.chooseEventOption(current, optionIndex)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun shopRemoveCard(deckIndex: Int) {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.shopRemoveCard(current, deckIndex)
        if (!res.succeeded) {
            audioEngine?.play(SoundEffect.ERROR)
            return
        }
        applyResult(res)
    }

    fun shopLeave() {
        val current = _uiState.value.run ?: return
        val res = RunewardEngine.shopLeave(current)
        if (!res.succeeded) return
        applyResult(res)
    }

    private fun applyResult(result: ActionResult, vfx: CombatVfxTrigger? = null) {
        val nextRun = result.state
        val hitByFoe = mutableMapOf<Int, FloatingFoeHit>()
        var playerHpLost = 0
        var playerHealed = 0
        var mystery: MysteryNotice? = null

        result.events.forEach { ev ->
            when (ev) {
                is CombatEvent.CardPlayed -> {
                    when (ev.type) {
                        CardType.ATK -> audioEngine?.play(SoundEffect.CARD_ATK)
                        CardType.SKL -> audioEngine?.play(SoundEffect.CARD_SKL)
                        CardType.POW -> audioEngine?.play(SoundEffect.CARD_POW)
                        CardType.CURSE -> audioEngine?.play(SoundEffect.ERROR)
                    }
                    audioEngine?.vibrate(14L, 70)
                }
                is CombatEvent.BossPhase2 -> {
                    audioEngine?.play(SoundEffect.CARD_POW)
                    audioEngine?.vibrate(40L, 150)
                }
                is CombatEvent.FoeSummoned -> {
                    audioEngine?.play(SoundEffect.CARD_POW)
                    audioEngine?.vibrate(25L, 110)
                }
                is CombatEvent.PotionUsed -> {
                    when (ev.potion) {
                        PotionId.FIRE -> audioEngine?.play(SoundEffect.CARD_ATK)
                        PotionId.BLOCK -> audioEngine?.play(SoundEffect.CARD_SKL)
                        PotionId.VITAL -> audioEngine?.play(SoundEffect.HEAL)
                        else -> audioEngine?.play(SoundEffect.CARD_POW)
                    }
                    audioEngine?.vibrate(18L, 85)
                }
                is CombatEvent.FoeDamaged -> {
                    val total = ev.hpLost + ev.blockAbsorbed
                    if (total > 0) {
                        val prev = hitByFoe[ev.foeIndex] ?: FloatingFoeHit()
                        hitByFoe[ev.foeIndex] = FloatingFoeHit(
                            hpLost = prev.hpLost + ev.hpLost,
                            blockAbsorbed = prev.blockAbsorbed + ev.blockAbsorbed
                        )
                        audioEngine?.play(SoundEffect.HIT_FOE)
                    }
                }
                is CombatEvent.PlayerDamaged -> {
                    playerHpLost += ev.hpLost
                    if (ev.hpLost > 0) {
                        audioEngine?.play(SoundEffect.PLAYER_HURT)
                        audioEngine?.vibrate(32L, 140)
                    }
                }
                is CombatEvent.PlayerHealed -> {
                    playerHealed += ev.amount
                    audioEngine?.play(SoundEffect.HEAL)
                }
                is CombatEvent.GoldGained -> audioEngine?.play(SoundEffect.GOLD)
                is CombatEvent.FightWon -> audioEngine?.play(SoundEffect.VICTORY)
                is CombatEvent.RunEnded -> {
                    audioEngine?.play(if (ev.won) SoundEffect.VICTORY else SoundEffect.DEFEAT)
                    audioEngine?.vibrate(if (ev.won) 45L else 70L, 160)
                }
                is CombatEvent.MysteryTriggered -> {
                    mystery = MysteryNotice(ev.outcome, ev.relic, ev.upgradedCardId)
                }
                else -> Unit
            }
        }

        val currentNonces = _uiState.value.foeHitNonces.toMutableMap()
        val floatingFoes = mutableMapOf<Int, FloatingFoeHit>()
        hitByFoe.forEach { (idx, hit) ->
            currentNonces[idx] = (currentNonces[idx] ?: 0) + 1
            if (hit.hpLost > 0 || hit.blockAbsorbed > 0) floatingFoes[idx] = hit
        }
        val playerDelta = when {
            playerHpLost > 0 -> "-$playerHpLost"
            playerHealed > 0 -> "+$playerHealed"
            else -> null
        }

        val score = RunewardEngine.calculateScore(nextRun)
        _uiState.update { prev ->
            prev.copy(
                run = nextRun,
                selectedHandIndex = null,
                selectedTargetIndex = resolveTarget(nextRun, prev.selectedTargetIndex),
                foeHitNonces = currentNonces,
                floatingFoeDamage = if (floatingFoes.isNotEmpty()) floatingFoes else prev.floatingFoeDamage,
                playerHitNonce = if (playerHpLost > 0) prev.playerHitNonce + 1 else prev.playerHitNonce,
                floatingPlayerDelta = playerDelta ?: prev.floatingPlayerDelta,
                activeVfx = vfx ?: prev.activeVfx,
                mysteryNotice = mystery ?: prev.mysteryNotice,
                finalScore = score
            )
        }

        if (floatingFoes.isNotEmpty() || playerDelta != null) {
            viewModelScope.launch {
                delay(900)
                _uiState.update { it.copy(floatingFoeDamage = emptyMap(), floatingPlayerDelta = null) }
            }
        }

        viewModelScope.launch {
            if ((nextRun.phase == RunPhase.WON || nextRun.phase == RunPhase.OVER) && !recordedEnd) {
                recordedEnd = true
                val stats = runRepository.statsFlow.first()
                val prevBest = if (nextRun.mode == GameMode.DAILY && nextRun.dailyDateKey != null) {
                    stats.dailyBestScores[nextRun.dailyDateKey] ?: 0
                } else {
                    stats.bestScores[nextRun.diff] ?: 0
                }
                val isNewBest = score > prevBest
                runRepository.recordCompletedRun(
                    run = nextRun,
                    score = score,
                    won = nextRun.phase == RunPhase.WON
                )
                _uiState.update { it.copy(isNewBest = isNewBest, finalScore = score) }
            } else {
                runRepository.saveRun(nextRun)
            }
        }
    }

    private fun firstLivingFoeIndex(run: RunState): Int =
        run.fight?.foes?.indexOfFirst { it.isAlive }?.takeIf { it >= 0 } ?: 0

    private fun resolveTarget(run: RunState, currentTarget: Int): Int {
        val fight = run.fight ?: return 0
        return if (fight.foes.getOrNull(currentTarget)?.isAlive == true) {
            currentTarget
        } else {
            firstLivingFoeIndex(run)
        }
    }

    companion object {
        fun factory(
            difficulty: Difficulty,
            mode: GameMode,
            heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
            ascension: Int = 0,
            resumeSaved: Boolean,
            runRepository: RunRepository,
            audioEngine: RunewardAudioEngine
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RunViewModel(difficulty, mode, heroClass, ascension, resumeSaved, runRepository, audioEngine) as T
        }
    }
}
