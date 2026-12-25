package com.jchuang1977.runeward.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.jchuang1977.runeward.AppContainer
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.ui.screens.grimoire.GrimoireScreen
import com.jchuang1977.runeward.ui.screens.history.HistoryScreen
import com.jchuang1977.runeward.ui.screens.rules.RulesScreen
import com.jchuang1977.runeward.ui.screens.run.RunScreen
import com.jchuang1977.runeward.ui.screens.run.RunViewModel
import com.jchuang1977.runeward.ui.screens.settings.SettingsScreen
import com.jchuang1977.runeward.ui.screens.settings.SettingsViewModel
import com.jchuang1977.runeward.ui.screens.title.TitleScreen
import com.jchuang1977.runeward.ui.screens.title.TitleViewModel
import kotlinx.serialization.Serializable

@Serializable
data object TitleRoute

@Serializable
data class RunRoute(
    val difficultyName: String,
    val modeName: String = GameMode.STANDARD.name,
    val heroClassName: String = HeroClass.EMBER_KNIGHT.name,
    val ascension: Int = 0,
    val resumeSaved: Boolean
)

@Serializable
data object GrimoireRoute

@Serializable
data object RulesRoute

@Serializable
data object HistoryRoute

@Serializable
data object SettingsRoute

@Composable
fun RunewardNavHost(
    navController: NavHostController,
    container: AppContainer
) {
    NavHost(
        navController = navController,
        startDestination = TitleRoute
    ) {
        composable<TitleRoute> {
            val vm: TitleViewModel = viewModel(
                factory = TitleViewModel.factory(container.runRepository)
            )
            TitleScreen(
                viewModel = vm,
                onContinueRun = { diff ->
                    navController.navigate(
                        RunRoute(
                            difficultyName = diff.name,
                            modeName = GameMode.STANDARD.name,
                            resumeSaved = true
                        )
                    )
                },
                onStartNewRun = { diff, hero, asc ->
                    navController.navigate(
                        RunRoute(
                            difficultyName = diff.name,
                            modeName = GameMode.STANDARD.name,
                            heroClassName = hero.name,
                            ascension = asc,
                            resumeSaved = false
                        )
                    )
                },
                onStartDailyRun = { resumeSaved ->
                    navController.navigate(
                        RunRoute(
                            difficultyName = Difficulty.NORMAL.name,
                            modeName = GameMode.DAILY.name,
                            resumeSaved = resumeSaved
                        )
                    )
                },
                onOpenGrimoire = { navController.navigate(GrimoireRoute) },
                onOpenRules = { navController.navigate(RulesRoute) },
                onOpenHistory = { navController.navigate(HistoryRoute) },
                onOpenSettings = { navController.navigate(SettingsRoute) }
            )
        }

        composable<RunRoute> { entry ->
            val route: RunRoute = entry.toRoute()
            val diff = runCatching { Difficulty.valueOf(route.difficultyName) }.getOrDefault(Difficulty.NORMAL)
            val mode = runCatching { GameMode.valueOf(route.modeName) }.getOrDefault(GameMode.STANDARD)
            val hero = runCatching { HeroClass.valueOf(route.heroClassName) }.getOrDefault(HeroClass.EMBER_KNIGHT)
            val vm: RunViewModel = viewModel(
                key = "run_${route.modeName}_${route.difficultyName}_${route.heroClassName}_${route.ascension}_${route.resumeSaved}",
                factory = RunViewModel.factory(
                    difficulty = diff,
                    mode = mode,
                    heroClass = hero,
                    ascension = route.ascension,
                    resumeSaved = route.resumeSaved,
                    runRepository = container.runRepository,
                    audioEngine = container.audioEngine
                )
            )
            RunScreen(
                viewModel = vm,
                onExitToTitle = { navController.popBackStack() },
                onOpenRules = { navController.navigate(RulesRoute) },
                onOpenSettings = { navController.navigate(SettingsRoute) }
            )
        }

        composable<GrimoireRoute> {
            GrimoireScreen(
                runRepository = container.runRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable<RulesRoute> {
            RulesScreen(onBack = { navController.popBackStack() })
        }

        composable<HistoryRoute> {
            HistoryScreen(
                runRepository = container.runRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable<SettingsRoute> {
            val vm: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(
                    settingsRepository = container.settingsRepository,
                    runRepository = container.runRepository
                )
            )
            SettingsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
