package com.jchuang1977.runeward.ui.screens.title

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.components.ArcaneAtmosphereBackdrop
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@Composable
fun TitleScreen(
    viewModel: TitleViewModel,
    onContinueRun: (Difficulty) -> Unit,
    onStartNewRun: (Difficulty, HeroClass, Int) -> Unit,
    onStartDailyRun: (resumeSaved: Boolean) -> Unit,
    onOpenGrimoire: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TitleContent(
        state = state,
        onSelectDifficulty = viewModel::selectDifficulty,
        onSelectHero = viewModel::selectHero,
        onAdjustAscension = viewModel::adjustAscension,
        onContinueRun = { onContinueRun(state.selectedDifficulty) },
        onRequestNewRun = { viewModel.requestNewRun(onStartNewRun) },
        onConfirmOverwrite = { viewModel.confirmNewRun(onStartNewRun) },
        onDismissOverwrite = viewModel::dismissOverwriteDialog,
        onStartDailyRun = { onStartDailyRun(state.dailySave != null) },
        onOpenGrimoire = onOpenGrimoire,
        onOpenRules = onOpenRules,
        onOpenHistory = onOpenHistory,
        onOpenSettings = onOpenSettings
    )
}

@Composable
fun TitleContent(
    state: TitleUiState,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectHero: (HeroClass) -> Unit,
    onAdjustAscension: (Int) -> Unit,
    onContinueRun: () -> Unit,
    onRequestNewRun: () -> Unit,
    onConfirmOverwrite: () -> Unit,
    onDismissOverwrite: () -> Unit,
    onStartDailyRun: () -> Unit,
    onOpenGrimoire: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        ArcaneAtmosphereBackdrop(
            backgroundRes = R.drawable.bg_title_hero,
            emberTint = palette.goldHighlight,
            scrimAlpha = 0.42f
        )

        if (state.isLoading) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = palette.gildedGold)
                Text(
                    text = context.getString(R.string.state_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top quick bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenGrimoire,
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceSlate.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = palette.goldHighlight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = context.getString(R.string.action_grimoire),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenRules,
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceSlate.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = palette.goldHighlight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = context.getString(R.string.action_rules),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenHistory,
                            shape = CircleShape,
                            color = palette.surfaceSlate.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = context.getString(R.string.action_history),
                                    tint = palette.goldHighlight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = palette.surfaceSlate.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = context.getString(R.string.action_settings),
                                    tint = palette.goldHighlight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Emblem Crest + Gilded Title
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceSlate.copy(alpha = 0.85f),
                    border = BorderStroke(2.dp, palette.gildedGold),
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shield),
                            contentDescription = null,
                            tint = palette.goldHighlight,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = context.getString(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 38.sp,
                        letterSpacing = 3.sp
                    ),
                    color = palette.goldHighlight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = context.getString(R.string.app_subtitle),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )

                if (state.stats.runsPlayed > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        onClick = onOpenHistory,
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceSlate.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, palette.outline)
                    ) {
                        val endlessSuffix = if (state.stats.highestEndlessAct >= 4) {
                            " · ${context.getString(R.string.endless_highest, state.stats.highestEndlessAct)}"
                        } else ""
                        Text(
                            text = context.getString(
                                R.string.title_stats_line,
                                state.stats.runsPlayed,
                                state.stats.wins,
                                state.stats.totalKills
                            ) + endlessSuffix,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))
                Spacer(modifier = Modifier.height(16.dp))

                // Daily Seed Trial Banner Card
                Surface(
                    onClick = onStartDailyRun,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceSlate.copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, palette.sklGlow.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.sklDeep,
                                border = BorderStroke(1.dp, palette.sklGlow),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = palette.sklGlow,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = context.getString(R.string.daily_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.sklGlow
                                    )
                                    if (state.dailyCleared) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.emeraldRune.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = context.getString(R.string.daily_cleared),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.emeraldRune,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (state.dailyBestScore > 0) {
                                        "${state.dailyDateKey} · ${context.getString(R.string.daily_best, state.dailyBestScore)}"
                                    } else {
                                        context.getString(R.string.daily_subtitle, state.dailyDateKey)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.sklGlow.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, palette.sklGlow)
                        ) {
                            Text(
                                text = context.getString(if (state.dailySave != null) R.string.daily_resume else R.string.daily_play),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.sklGlow,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Hero Class + Difficulty + Ascension Selector Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surfaceSlate.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, palette.gildedGold.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 3-Hero Class Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroClass.entries.forEach { hero ->
                                val selected = state.selectedHero == hero
                                val cleared = hero in state.stats.wonHeroes
                                Surface(
                                    onClick = { onSelectHero(hero) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        palette.powDeep.copy(alpha = 0.85f)
                                    } else {
                                        palette.surfaceRaised.copy(alpha = 0.65f)
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) palette.goldHighlight else palette.outline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = RunewardAssets.heroIcon(hero)),
                                                contentDescription = null,
                                                tint = if (selected) palette.goldHighlight else palette.textSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            if (cleared) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = palette.emeraldRune,
                                                    modifier = Modifier.size(6.dp)
                                                ) {}
                                            }
                                        }
                                        Text(
                                            text = context.getString(RunewardAssets.heroNameRes(hero)),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) palette.goldHighlight else palette.textPrimary,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = context.getString(RunewardAssets.heroHintRes(hero)),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Normal,
                                                lineHeight = 12.sp
                                            ),
                                            color = palette.textMuted,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Difficulty.entries.forEach { diff ->
                                val selected = state.selectedDifficulty == diff
                                val hasSave = state.savedRuns[diff] != null
                                Surface(
                                    onClick = { onSelectDifficulty(diff) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        palette.gildedGold.copy(alpha = 0.22f)
                                    } else {
                                        palette.surfaceRaised.copy(alpha = 0.7f)
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) palette.goldHighlight else palette.outline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = context.getString(RunewardAssets.diffNameRes(diff)),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) palette.goldHighlight else palette.textPrimary,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = context.getString(RunewardAssets.diffHintRes(diff)),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            color = palette.textMuted,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                        if (hasSave) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = palette.emeraldRune,
                                                modifier = Modifier.size(6.dp)
                                            ) {}
                                        }
                                    }
                                }
                            }
                        }

                        // Ascension Stepper Row
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceRaised.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (state.selectedAscension > 0) palette.expoMagenta.copy(alpha = 0.8f) else palette.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.selectedAscension > 0) {
                                            "${context.getString(R.string.ascension_label)} ${context.getString(R.string.ascension_level, state.selectedAscension)}"
                                        } else {
                                            context.getString(R.string.ascension_label)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (state.selectedAscension > 0) palette.expoMagenta else palette.textPrimary
                                    )
                                    Text(
                                        text = if (state.stats.maxUnlockedAscension == 0) {
                                            context.getString(R.string.ascension_locked)
                                        } else {
                                            val ascDesc = when (state.selectedAscension) {
                                                0 -> R.string.ascension_desc_0
                                                1 -> R.string.ascension_desc_1
                                                2 -> R.string.ascension_desc_2
                                                3 -> R.string.ascension_desc_3
                                                4 -> R.string.ascension_desc_4
                                                5 -> R.string.ascension_desc_5
                                                6 -> R.string.ascension_desc_6
                                                7 -> R.string.ascension_desc_7
                                                8 -> R.string.ascension_desc_8
                                                9 -> R.string.ascension_desc_9
                                                else -> R.string.ascension_desc_10
                                            }
                                            context.getString(ascDesc)
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = palette.textSecondary,
                                        maxLines = 1
                                    )
                                }
                                if (state.stats.maxUnlockedAscension > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            onClick = { onAdjustAscension(-1) },
                                            enabled = state.selectedAscension > 0,
                                            shape = CircleShape,
                                            color = palette.surfaceSlate,
                                            border = BorderStroke(1.dp, palette.outline),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "−",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (state.selectedAscension > 0) palette.goldHighlight else palette.textMuted
                                                )
                                            }
                                        }
                                        Text(
                                            text = "A${state.selectedAscension}/${state.stats.maxUnlockedAscension}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.goldHighlight
                                        )
                                        Surface(
                                            onClick = { onAdjustAscension(1) },
                                            enabled = state.selectedAscension < state.stats.maxUnlockedAscension,
                                            shape = CircleShape,
                                            color = palette.surfaceSlate,
                                            border = BorderStroke(1.dp, palette.outline),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "+",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (state.selectedAscension < state.stats.maxUnlockedAscension) palette.goldHighlight else palette.textMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Best Score & Saved Run Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.activeBestScore > 0) {
                                    context.getString(R.string.title_best_score, state.activeBestScore)
                                } else {
                                    context.getString(R.string.title_no_record)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.goldHighlight
                            )
                            state.activeSave?.let { save ->
                                Text(
                                    text = context.getString(
                                        R.string.title_saved_badge,
                                        save.act,
                                        save.floor,
                                        save.hp,
                                        save.maxHp
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.emeraldRune
                                )
                            }
                        }

                        // Primary CTAs (Thumb Zone, >= 52.dp height)
                        if (state.activeSave != null) {
                            Button(
                                onClick = onContinueRun,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.gildedGold,
                                    contentColor = Color(0xFF1A1205)
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = context.getString(R.string.action_continue_climb),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            OutlinedButton(
                                onClick = onRequestNewRun,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, palette.gildedGold.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = palette.goldHighlight
                                )
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = context.getString(R.string.action_new_run),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else {
                            Button(
                                onClick = onRequestNewRun,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.gildedGold,
                                    contentColor = Color(0xFF1A1205)
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = context.getString(R.string.action_new_run),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showOverwriteConfirm && state.activeSave != null) {
        AlertDialog(
            onDismissRequest = onDismissOverwrite,
            containerColor = palette.surfaceSlate,
            titleContentColor = palette.goldHighlight,
            textContentColor = palette.textSecondary,
            title = { Text(context.getString(R.string.title_overwrite_title)) },
            text = {
                Text(
                    context.getString(
                        R.string.title_overwrite_body,
                        state.activeSave!!.act,
                        state.activeSave!!.floor
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmOverwrite) {
                    Text(context.getString(R.string.action_confirm), color = palette.atkGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissOverwrite) {
                    Text(context.getString(R.string.action_cancel), color = palette.textSecondary)
                }
            }
        )
    }
}
