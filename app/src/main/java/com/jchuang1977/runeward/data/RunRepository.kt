package com.jchuang1977.runeward.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.model.AchievementId
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.runDataStore: DataStore<Preferences> by preferencesDataStore(name = "runeward_runs")

@Serializable
data class CardSnapshot(
    val id: String,
    val upgraded: Boolean = false
)

@Serializable
data class RunHistoryRecord(
    val id: Long,
    val timestampMs: Long,
    val mode: GameMode = GameMode.STANDARD,
    val dailyDateKey: String? = null,
    val diff: Difficulty,
    val heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
    val ascension: Int = 0,
    val won: Boolean,
    val isEndless: Boolean = false,
    val actReached: Int,
    val floorReached: Int,
    val score: Int,
    val kills: Int,
    val gold: Int,
    val deck: List<CardSnapshot>,
    val relics: List<RelicId>
)

@Serializable
data class RunStats(
    val bestScores: Map<Difficulty, Int> = emptyMap(),
    val dailyBestScores: Map<String, Int> = emptyMap(),
    val dailyClearedDates: Set<String> = emptySet(),
    val highestEndlessAct: Int = 0,
    val maxUnlockedAscension: Int = 0,
    val wonHeroes: Set<HeroClass> = emptySet(),
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val discoveredCards: Set<String> = emptySet(),
    val discoveredRelics: Set<RelicId> = emptySet(),
    val discoveredFoes: Set<FoeKind> = emptySet(),
    val wins: Int = 0,
    val runsPlayed: Int = 0,
    val totalKills: Int = 0
)

data class SavedRunSummary(
    val diff: Difficulty,
    val heroClass: HeroClass = HeroClass.EMBER_KNIGHT,
    val ascension: Int = 0,
    val act: Int,
    val floor: Int,
    val hp: Int,
    val maxHp: Int,
    val gold: Int,
    val isEndless: Boolean = false
)

interface RunRepository {
    val statsFlow: Flow<RunStats>
    val savedSummariesFlow: Flow<Map<Difficulty, SavedRunSummary>>
    val dailySavedSummaryFlow: Flow<SavedRunSummary?>
    val historyFlow: Flow<List<RunHistoryRecord>>
    suspend fun loadSavedRun(diff: Difficulty): RunState?
    suspend fun loadDailySavedRun(dateKey: String): RunState?
    suspend fun saveRun(run: RunState)
    suspend fun clearSavedRun(diff: Difficulty)
    suspend fun recordCompletedRun(run: RunState, score: Int, won: Boolean)
    suspend fun clearAllData()
}

class DataStoreRunRepository(
    private val context: Context
) : RunRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val statsKey = stringPreferencesKey("run_stats_v1")
    private val historyKey = stringPreferencesKey("run_history_v1")
    private val dailySaveKey = stringPreferencesKey("run_save_daily_v1")

    private fun saveKey(diff: Difficulty) = stringPreferencesKey("run_save_${diff.name.lowercase()}_v1")

    override val statsFlow: Flow<RunStats> = context.runDataStore.data
        .map { prefs ->
            val base = prefs[statsKey]?.let {
                runCatching { json.decodeFromString<RunStats>(it) }.getOrNull()
            } ?: RunStats()

            val cards = base.discoveredCards.toMutableSet()
            val relics = base.discoveredRelics.toMutableSet()
            val foes = base.discoveredFoes.toMutableSet()

            // Backfill discoveries from any active saved runs & history records
            val saveKeys = Difficulty.entries.map { saveKey(it) } + dailySaveKey
            saveKeys.forEach { key ->
                val raw = prefs[key] ?: return@forEach
                val st = runCatching { json.decodeFromString<RunState>(raw) }.getOrNull() ?: return@forEach
                collectRunDiscoveries(st, cards, relics, foes)
            }
            prefs[historyKey]?.let { raw ->
                runCatching { json.decodeFromString<List<RunHistoryRecord>>(raw) }.getOrNull()
            }?.forEach { rec ->
                rec.deck.forEach { cards.add(it.id) }
                relics.addAll(rec.relics)
            }

            if (cards.size == base.discoveredCards.size &&
                relics.size == base.discoveredRelics.size &&
                foes.size == base.discoveredFoes.size
            ) {
                base
            } else {
                base.copy(
                    discoveredCards = cards,
                    discoveredRelics = relics,
                    discoveredFoes = foes
                )
            }
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(RunStats())
        }

    override val savedSummariesFlow: Flow<Map<Difficulty, SavedRunSummary>> = context.runDataStore.data
        .map { prefs ->
            buildMap {
                Difficulty.entries.forEach { diff ->
                    val raw = prefs[saveKey(diff)] ?: return@forEach
                    val state = runCatching { json.decodeFromString<RunState>(raw) }.getOrNull() ?: return@forEach
                    if (state.phase != RunPhase.OVER && state.phase != RunPhase.WON) {
                        put(
                            diff,
                            SavedRunSummary(
                                diff = diff,
                                heroClass = state.heroClass,
                                ascension = state.ascension,
                                act = state.act + 1,
                                floor = (state.floor + 1).coerceAtLeast(1),
                                hp = state.hp,
                                maxHp = state.maxHp,
                                gold = state.gold,
                                isEndless = state.isEndless
                            )
                        )
                    }
                }
            }
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(emptyMap())
        }

    override val dailySavedSummaryFlow: Flow<SavedRunSummary?> = context.runDataStore.data
        .map { prefs ->
            val raw = prefs[dailySaveKey] ?: return@map null
            val state = runCatching { json.decodeFromString<RunState>(raw) }.getOrNull() ?: return@map null
            if (state.phase == RunPhase.OVER || state.phase == RunPhase.WON) return@map null
            SavedRunSummary(
                diff = state.diff,
                heroClass = state.heroClass,
                ascension = state.ascension,
                act = state.act + 1,
                floor = (state.floor + 1).coerceAtLeast(1),
                hp = state.hp,
                maxHp = state.maxHp,
                gold = state.gold,
                isEndless = state.isEndless
            )
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(null)
        }

    override val historyFlow: Flow<List<RunHistoryRecord>> = context.runDataStore.data
        .map { prefs ->
            val raw = prefs[historyKey] ?: return@map emptyList()
            runCatching { json.decodeFromString<List<RunHistoryRecord>>(raw) }.getOrDefault(emptyList())
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(emptyList())
        }

    override suspend fun loadSavedRun(diff: Difficulty): RunState? = withContext(Dispatchers.IO) {
        try {
            val raw = context.runDataStore.data.first()[saveKey(diff)] ?: return@withContext null
            val decoded = json.decodeFromString<RunState>(raw)
            if (decoded.phase == RunPhase.OVER || decoded.phase == RunPhase.WON) null else decoded
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun loadDailySavedRun(dateKey: String): RunState? = withContext(Dispatchers.IO) {
        try {
            val raw = context.runDataStore.data.first()[dailySaveKey] ?: return@withContext null
            val decoded = json.decodeFromString<RunState>(raw)
            if (decoded.dailyDateKey != dateKey || decoded.phase == RunPhase.OVER || decoded.phase == RunPhase.WON) {
                null
            } else {
                decoded
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveRun(run: RunState) {
        withContext(Dispatchers.IO) {
            try {
                context.runDataStore.edit { prefs ->
                    val targetKey = if (run.mode == GameMode.DAILY) dailySaveKey else saveKey(run.diff)
                    if (run.phase == RunPhase.OVER || run.phase == RunPhase.WON) {
                        prefs.remove(targetKey)
                    } else {
                        prefs[targetKey] = json.encodeToString(run)
                    }
                    val current = prefs[statsKey]?.let {
                        runCatching { json.decodeFromString<RunStats>(it) }.getOrNull()
                    } ?: RunStats()
                    val merged = mergeDiscoveries(current, run)
                    if (merged !== current) {
                        prefs[statsKey] = json.encodeToString(merged)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Non-fatal persistence failure
            }
        }
    }

    private fun collectRunDiscoveries(
        run: RunState,
        cards: MutableSet<String>,
        relics: MutableSet<RelicId>,
        foes: MutableSet<FoeKind>
    ) {
        run.deck.forEach { cards.add(it.id) }
        run.offer?.cards?.forEach { cards.add(it) }
        run.shop?.cards?.forEach { cards.add(it) }
        relics.addAll(run.relics)
        run.offer?.relic?.let { relics.add(it) }
        run.offer?.bossRelicChoices?.forEach { relics.add(it) }
        run.shop?.relic?.let { relics.add(it) }
        run.fight?.foes?.forEach { foes.add(it.kind) }
    }

    private fun mergeDiscoveries(current: RunStats, run: RunState): RunStats {
        val cards = current.discoveredCards.toMutableSet()
        val relics = current.discoveredRelics.toMutableSet()
        val foes = current.discoveredFoes.toMutableSet()
        collectRunDiscoveries(run, cards, relics, foes)
        return if (cards.size == current.discoveredCards.size &&
            relics.size == current.discoveredRelics.size &&
            foes.size == current.discoveredFoes.size
        ) {
            current
        } else {
            current.copy(
                discoveredCards = cards,
                discoveredRelics = relics,
                discoveredFoes = foes
            )
        }
    }

    override suspend fun clearSavedRun(diff: Difficulty) {
        withContext(Dispatchers.IO) {
            try {
                context.runDataStore.edit { prefs ->
                    prefs.remove(saveKey(diff))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // ignore
            }
        }
    }

    override suspend fun recordCompletedRun(run: RunState, score: Int, won: Boolean) {
        withContext(Dispatchers.IO) {
            try {
                context.runDataStore.edit { prefs ->
                    val current = prefs[statsKey]?.let {
                        runCatching { json.decodeFromString<RunStats>(it) }.getOrNull()
                    } ?: RunStats()

                    val updatedBest = current.bestScores.toMutableMap().apply {
                        put(run.diff, maxOf(this[run.diff] ?: 0, score))
                    }
                    val updatedDailyBest = current.dailyBestScores.toMutableMap()
                    val updatedDailyCleared = current.dailyClearedDates.toMutableSet()
                    if (run.mode == GameMode.DAILY && run.dailyDateKey != null) {
                        updatedDailyBest[run.dailyDateKey] = maxOf(updatedDailyBest[run.dailyDateKey] ?: 0, score)
                        if (won || run.conqueredAct3) updatedDailyCleared.add(run.dailyDateKey)
                    }

                    val endlessAct = if (run.isEndless) run.act + 1 else current.highestEndlessAct
                    val isVictory = won || run.conqueredAct3
                    val updatedWonHeroes = current.wonHeroes.toMutableSet().apply {
                        if (isVictory) add(run.heroClass)
                    }
                    val nextUnlockedAsc = if (isVictory && run.ascension >= current.maxUnlockedAscension) {
                        (current.maxUnlockedAscension + 1).coerceAtMost(GameCatalog.MAX_ASCENSION)
                    } else {
                        current.maxUnlockedAscension
                    }
                    val nextTotalKills = current.totalKills + run.kills
                    val updatedAchievements = current.unlockedAchievements.toMutableSet().apply {
                        if (isVictory) add(AchievementId.FIRST_VICTORY)
                        if (isVictory && run.deck.size <= 8) add(AchievementId.MINIMALIST)
                        if (run.untouchableBossWin) add(AchievementId.UNTOUCHABLE_BOSS)
                        if (run.maxSinglePlayDamage >= 40) add(AchievementId.ONE_PUNCH)
                        if (run.isEndless && run.act >= 3) add(AchievementId.ENDLESS_WALKER)
                        if (isVictory && run.mode == GameMode.DAILY) add(AchievementId.DAILY_CONQUEROR)
                        if (isVictory && run.ascension >= 5) add(AchievementId.ASCENSION_5)
                        if (updatedWonHeroes.size >= HeroClass.entries.size) add(AchievementId.ALL_HEROES)
                        if (nextTotalKills >= 100) add(AchievementId.SLAYER_100)
                        if (run.cursesPurged > 0) add(AchievementId.CURSE_BREAKER)
                    }

                    val nextStats = mergeDiscoveries(
                        current.copy(
                            bestScores = updatedBest,
                            dailyBestScores = updatedDailyBest,
                            dailyClearedDates = updatedDailyCleared,
                            highestEndlessAct = maxOf(current.highestEndlessAct, endlessAct),
                            maxUnlockedAscension = nextUnlockedAsc,
                            wonHeroes = updatedWonHeroes,
                            unlockedAchievements = updatedAchievements,
                            wins = current.wins + if (isVictory) 1 else 0,
                            runsPlayed = current.runsPlayed + 1,
                            totalKills = nextTotalKills
                        ),
                        run
                    )
                    prefs[statsKey] = json.encodeToString(nextStats)

                    val existingHistory = prefs[historyKey]?.let {
                        runCatching { json.decodeFromString<List<RunHistoryRecord>>(it) }.getOrNull()
                    } ?: emptyList()
                    val now = System.currentTimeMillis()
                    val record = RunHistoryRecord(
                        id = now,
                        timestampMs = now,
                        mode = run.mode,
                        dailyDateKey = run.dailyDateKey,
                        diff = run.diff,
                        heroClass = run.heroClass,
                        ascension = run.ascension,
                        won = isVictory,
                        isEndless = run.isEndless,
                        actReached = run.act + 1,
                        floorReached = (run.floor + 1).coerceAtLeast(1),
                        score = score,
                        kills = run.kills,
                        gold = run.gold,
                        deck = run.deck.map { CardSnapshot(it.id, it.upgraded) },
                        relics = run.relics
                    )
                    val trimmedHistory = (listOf(record) + existingHistory).take(25)
                    prefs[historyKey] = json.encodeToString(trimmedHistory)

                    val targetKey = if (run.mode == GameMode.DAILY) dailySaveKey else saveKey(run.diff)
                    prefs.remove(targetKey)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // ignore
            }
        }
    }

    override suspend fun clearAllData() {
        withContext(Dispatchers.IO) {
            try {
                context.runDataStore.edit { it.clear() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // ignore
            }
        }
    }
}
