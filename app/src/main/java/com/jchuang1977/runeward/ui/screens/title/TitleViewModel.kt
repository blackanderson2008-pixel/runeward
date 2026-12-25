package com.jchuang1977.runeward.ui.screens.title

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.data.RunStats
import com.jchuang1977.runeward.data.SavedRunSummary
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.HeroClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class TitleUiState(
    val isLoading: Boolean = true,
    val selectedDifficulty: Difficulty = Difficulty.NORMAL,
    val selectedHero: HeroClass = HeroClass.EMBER_KNIGHT,
    val selectedAscension: Int = 0,
    val stats: RunStats = RunStats(),
    val savedRuns: Map<Difficulty, SavedRunSummary> = emptyMap(),
    val dailyDateKey: String = LocalDate.now().toString(),
    val dailySave: SavedRunSummary? = null,
    val showOverwriteConfirm: Boolean = false
) {
    val activeSave: SavedRunSummary? get() = savedRuns[selectedDifficulty]
    val activeBestScore: Int get() = stats.bestScores[selectedDifficulty] ?: 0
    val dailyBestScore: Int get() = stats.dailyBestScores[dailyDateKey] ?: 0
    val dailyCleared: Boolean get() = dailyDateKey in stats.dailyClearedDates
}

class TitleViewModel(
    private val runRepository: RunRepository
) : ViewModel() {

    private val selectedDifficulty = MutableStateFlow(Difficulty.NORMAL)
    private val selectedHero = MutableStateFlow(HeroClass.EMBER_KNIGHT)
    private val selectedAscension = MutableStateFlow(0)
    private val showOverwriteConfirm = MutableStateFlow(false)

    private val selectionFlow = combine(
        selectedDifficulty,
        selectedHero,
        selectedAscension,
        showOverwriteConfirm
    ) { diff, hero, asc, overwrite ->
        SelectionState(diff, hero, asc, overwrite)
    }

    private data class SelectionState(
        val diff: Difficulty,
        val hero: HeroClass,
        val asc: Int,
        val overwrite: Boolean
    )

    val uiState: StateFlow<TitleUiState> = combine(
        selectionFlow,
        runRepository.statsFlow,
        runRepository.savedSummariesFlow,
        runRepository.dailySavedSummaryFlow
    ) { sel, stats, saves, dailySave ->
        val clampedAsc = sel.asc.coerceIn(0, stats.maxUnlockedAscension)
        TitleUiState(
            isLoading = false,
            selectedDifficulty = sel.diff,
            selectedHero = sel.hero,
            selectedAscension = clampedAsc,
            stats = stats,
            savedRuns = saves,
            dailyDateKey = LocalDate.now().toString(),
            dailySave = dailySave,
            showOverwriteConfirm = sel.overwrite
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TitleUiState()
    )

    fun selectDifficulty(diff: Difficulty) {
        selectedDifficulty.value = diff
        showOverwriteConfirm.value = false
    }

    fun selectHero(hero: HeroClass) {
        selectedHero.value = hero
    }

    fun adjustAscension(delta: Int) {
        val maxUnlocked = uiState.value.stats.maxUnlockedAscension
        selectedAscension.value = (selectedAscension.value + delta).coerceIn(0, maxUnlocked)
    }

    fun requestNewRun(onStartNew: (Difficulty, HeroClass, Int) -> Unit) {
        val state = uiState.value
        if (state.activeSave != null) {
            showOverwriteConfirm.value = true
        } else {
            onStartNew(state.selectedDifficulty, state.selectedHero, state.selectedAscension)
        }
    }

    fun dismissOverwriteDialog() {
        showOverwriteConfirm.value = false
    }

    fun confirmNewRun(onStartNew: (Difficulty, HeroClass, Int) -> Unit) {
        val state = uiState.value
        showOverwriteConfirm.value = false
        onStartNew(state.selectedDifficulty, state.selectedHero, state.selectedAscension)
    }

    companion object {
        fun factory(repo: RunRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    TitleViewModel(repo) as T
            }
    }
}
