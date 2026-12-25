package com.jchuang1977.runeward.ui.screens.run

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.FightRewardTier
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.assets.StatusKind
import com.jchuang1977.runeward.ui.components.ArcaneAtmosphereBackdrop
import com.jchuang1977.runeward.ui.components.DeckInspectorSheet
import com.jchuang1977.runeward.ui.components.DeckPileTab
import com.jchuang1977.runeward.ui.components.PotionActionDialog
import com.jchuang1977.runeward.ui.components.RelicInfoDialog
import com.jchuang1977.runeward.ui.components.RunTopHudBar
import com.jchuang1977.runeward.ui.components.StatusInfoDialog
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@Composable
fun RunScreen(
    viewModel: RunViewModel,
    onExitToTitle: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RunContent(
        state = state,
        onRetry = viewModel::loadOrCreateRun,
        onExitToTitle = onExitToTitle,
        onOpenRules = onOpenRules,
        onOpenSettings = onOpenSettings,
        onEnterNode = viewModel::enterNode,
        onDismissMystery = viewModel::dismissMysteryNotice,
        onSelectTarget = viewModel::selectTarget,
        onTapHandCard = viewModel::tapHandCard,
        onPlayCard = viewModel::playCard,
        onEndTurn = viewModel::endTurn,
        onTakeRewardCard = viewModel::takeRewardCard,
        onClaimRewardPotion = viewModel::claimRewardPotion,
        onChooseBossRelic = viewModel::chooseBossRelic,
        onRestHeal = viewModel::restHeal,
        onRestUpgrade = viewModel::restUpgrade,
        onShopBuyCard = viewModel::shopBuyCard,
        onShopBuyRelic = viewModel::shopBuyRelic,
        onShopBuyPotion = viewModel::shopBuyPotion,
        onShopRemoveCard = viewModel::shopRemoveCard,
        onShopLeave = viewModel::shopLeave,
        onChooseEventOption = viewModel::chooseEventOption,
        onUsePotion = viewModel::usePotion,
        onDiscardPotion = viewModel::discardPotion,
        onContinueEndless = viewModel::continueEndless,
        onPlayAgain = viewModel::startFreshRun
    )
}

@Composable
fun RunContent(
    state: RunUiState,
    onRetry: () -> Unit,
    onExitToTitle: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    onEnterNode: (Int) -> Unit,
    onDismissMystery: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    onTapHandCard: (Int) -> Unit,
    onPlayCard: (Int, Int) -> Unit,
    onEndTurn: () -> Unit,
    onTakeRewardCard: (String?) -> Unit,
    onClaimRewardPotion: () -> Unit,
    onChooseBossRelic: (RelicId) -> Unit,
    onRestHeal: () -> Unit,
    onRestUpgrade: (Int) -> Unit,
    onShopBuyCard: (Int) -> Unit,
    onShopBuyRelic: () -> Unit,
    onShopBuyPotion: () -> Unit,
    onShopRemoveCard: (Int) -> Unit,
    onShopLeave: () -> Unit,
    onChooseEventOption: (Int) -> Unit,
    onUsePotion: (Int) -> Unit,
    onDiscardPotion: (Int) -> Unit,
    onContinueEndless: () -> Unit,
    onPlayAgain: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    var inspectorTab by remember { mutableStateOf<DeckPileTab?>(null) }
    var inspectedRelic by remember { mutableStateOf<RelicId?>(null) }
    var inspectedStatus by remember { mutableStateOf<StatusKind?>(null) }
    var inspectedPotion by remember { mutableStateOf<Pair<Int, PotionId>?>(null) }

    val run = state.run
    val bgRes = RunewardAssets.actBackground(run?.act ?: 0)
    val emberColor = when ((run?.act ?: 0) % 3) {
        0 -> palette.emeraldRune
        1 -> palette.expoMagenta
        else -> palette.burnOrange
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ArcaneAtmosphereBackdrop(
            backgroundRes = bgRes,
            emberTint = emberColor,
            scrimAlpha = if (run?.phase == RunPhase.FIGHT) 0.56f else 0.72f
        )

        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = palette.gildedGold)
                    Text(
                        text = context.getString(R.string.state_loading),
                        color = palette.textSecondary
                    )
                }
            }

            state.errorMessage != null || run == null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = context.getString(R.string.state_error_generic),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.atkGlow
                    )
                    Button(onClick = onRetry) {
                        Text(context.getString(R.string.action_retry))
                    }
                }
            }

            else -> {
                val modeTag = buildList {
                    add(context.getString(RunewardAssets.heroNameRes(run.heroClass)))
                    if (run.ascension > 0) add(context.getString(R.string.ascension_level, run.ascension))
                    if (run.mode == GameMode.DAILY) add(context.getString(R.string.history_daily_tag))
                    if (run.isEndless) add(context.getString(R.string.endless_badge))
                }.joinToString("·")
                val baseSubtitle = when (run.phase) {
                    RunPhase.MAP -> context.getString(RunewardAssets.diffNameRes(run.diff))
                    RunPhase.FIGHT -> when (run.fight?.rewardTier) {
                        FightRewardTier.BOSS -> context.getString(R.string.node_boss)
                        FightRewardTier.ELITE -> context.getString(R.string.node_elite)
                        else -> context.getString(R.string.node_fight)
                    }
                    RunPhase.REWARD -> context.getString(R.string.reward_title)
                    RunPhase.REST -> context.getString(R.string.node_rest)
                    RunPhase.SHOP -> context.getString(R.string.node_shop)
                    RunPhase.EVENT -> context.getString(R.string.node_event)
                    RunPhase.WON -> context.getString(R.string.result_won_title)
                    RunPhase.OVER -> context.getString(R.string.result_lost_title)
                }
                val phaseSubtitle = if (modeTag.isNotEmpty()) "$modeTag · $baseSubtitle" else baseSubtitle

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    RunTopHudBar(
                        run = run,
                        subtitle = phaseSubtitle,
                        onBackClick = onExitToTitle,
                        onDeckClick = { inspectorTab = DeckPileTab.DECK },
                        onRulesClick = onOpenRules,
                        onSettingsClick = onOpenSettings,
                        onRelicClick = { inspectedRelic = it },
                        onPotionClick = { idx, pot -> inspectedPotion = idx to pot }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        when (run.phase) {
                            RunPhase.MAP -> MapPhaseContent(
                                run = run,
                                mysteryNotice = state.mysteryNotice,
                                onEnterNode = onEnterNode,
                                onDismissMystery = onDismissMystery
                            )

                            RunPhase.FIGHT -> CombatPhaseContent(
                                state = state,
                                run = run,
                                onSelectTarget = onSelectTarget,
                                onTapHandCard = onTapHandCard,
                                onPlayCard = onPlayCard,
                                onEndTurn = onEndTurn,
                                onOpenPile = { inspectorTab = it },
                                onStatusClick = { inspectedStatus = it }
                            )

                            RunPhase.REWARD -> RewardPhaseContent(
                                run = run,
                                onTakeCard = onTakeRewardCard,
                                onClaimPotion = onClaimRewardPotion,
                                onChooseBossRelic = onChooseBossRelic
                            )

                            RunPhase.REST -> RestPhaseContent(
                                run = run,
                                onHeal = onRestHeal,
                                onUpgrade = onRestUpgrade
                            )

                            RunPhase.SHOP -> ShopPhaseContent(
                                run = run,
                                onBuyCard = onShopBuyCard,
                                onBuyRelic = onShopBuyRelic,
                                onBuyPotion = onShopBuyPotion,
                                onRemoveCard = onShopRemoveCard,
                                onLeave = onShopLeave
                            )

                            RunPhase.EVENT -> EventPhaseContent(
                                run = run,
                                onChooseOption = onChooseEventOption
                            )

                            RunPhase.WON, RunPhase.OVER -> ResultPhaseContent(
                                run = run,
                                finalScore = state.finalScore,
                                isNewBest = state.isNewBest,
                                onContinueEndless = onContinueEndless,
                                onPlayAgain = onPlayAgain,
                                onReturnTitle = onExitToTitle
                            )
                        }
                    }
                }

                inspectorTab?.let { tab ->
                    DeckInspectorSheet(
                        fullDeck = run.deck,
                        fight = run.fight,
                        initialTab = tab,
                        onDismiss = { inspectorTab = null }
                    )
                }

                inspectedRelic?.let { relic ->
                    RelicInfoDialog(
                        relic = relic,
                        onDismiss = { inspectedRelic = null }
                    )
                }

                inspectedStatus?.let { status ->
                    StatusInfoDialog(
                        status = status,
                        onDismiss = { inspectedStatus = null }
                    )
                }

                inspectedPotion?.let { (idx, potion) ->
                    PotionActionDialog(
                        potion = potion,
                        inCombat = run.phase == RunPhase.FIGHT,
                        onUse = {
                            inspectedPotion = null
                            onUsePotion(idx)
                        },
                        onDiscard = {
                            inspectedPotion = null
                            onDiscardPotion(idx)
                        },
                        onDismiss = { inspectedPotion = null }
                    )
                }
            }
        }
    }
}
