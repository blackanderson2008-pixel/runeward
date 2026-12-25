package com.jchuang1977.runeward.ui.screens.run

import com.jchuang1977.runeward.data.RunHistoryRecord
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.data.RunStats
import com.jchuang1977.runeward.data.SavedRunSummary
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RunViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeRunRepository : RunRepository {
        val saved = mutableMapOf<Difficulty, RunState>()
        var dailySaved: RunState? = null
        val stats = MutableStateFlow(RunStats())
        val history = MutableStateFlow<List<RunHistoryRecord>>(emptyList())
        override val statsFlow: Flow<RunStats> = stats
        override val savedSummariesFlow: Flow<Map<Difficulty, SavedRunSummary>> = MutableStateFlow(emptyMap())
        override val dailySavedSummaryFlow: Flow<SavedRunSummary?> = MutableStateFlow(null)
        override val historyFlow: Flow<List<RunHistoryRecord>> = history

        override suspend fun loadSavedRun(diff: Difficulty): RunState? = saved[diff]
        override suspend fun loadDailySavedRun(dateKey: String): RunState? = dailySaved
        override suspend fun saveRun(run: RunState) {
            if (run.mode == GameMode.DAILY) dailySaved = run else saved[run.diff] = run
        }
        override suspend fun clearSavedRun(diff: Difficulty) { saved.remove(diff) }
        override suspend fun recordCompletedRun(run: RunState, score: Int, won: Boolean) {
            val cur = stats.value
            val nextBest = cur.bestScores.toMutableMap().apply {
                put(run.diff, maxOf(this[run.diff] ?: 0, score))
            }
            stats.value = cur.copy(
                bestScores = nextBest,
                wins = cur.wins + if (won) 1 else 0,
                runsPlayed = cur.runsPlayed + 1,
                totalKills = cur.totalKills + run.kills
            )
            saved.remove(run.diff)
        }
        override suspend fun clearAllData() {
            saved.clear()
            dailySaved = null
            stats.value = RunStats()
            history.value = emptyList()
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializesNewRunAndAutoSavesOnMapEntry() = runTest {
        val repo = FakeRunRepository()
        val vm = RunViewModel(
            difficulty = Difficulty.NORMAL,
            mode = GameMode.STANDARD,
            heroClass = HeroClass.EMBER_KNIGHT,
            ascension = 0,
            resumeSaved = false,
            runRepository = repo,
            audioEngine = null
        )
        advanceUntilIdle()

        val initial = vm.uiState.value
        assertFalse(initial.isLoading)
        val initialRun = initial.run!!
        assertEquals(RunPhase.MAP, initialRun.phase)

        val firstChoice = RunewardEngine.availableChoices(initialRun).first()
        vm.enterNode(firstChoice)
        advanceUntilIdle()

        val afterEnter = vm.uiState.value.run!!
        assertEquals(RunPhase.FIGHT, afterEnter.phase)
        assertEquals(afterEnter, repo.saved[Difficulty.NORMAL])
        assertTrue(afterEnter.fight!!.hand.size == 5)
    }
}
