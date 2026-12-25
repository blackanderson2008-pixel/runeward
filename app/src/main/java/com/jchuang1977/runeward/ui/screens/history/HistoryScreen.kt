package com.jchuang1977.runeward.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.data.RunHistoryRecord
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.data.RunStats
import com.jchuang1977.runeward.domain.model.AchievementId
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.GameMode
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.components.RelicInfoDialog
import com.jchuang1977.runeward.ui.components.RelicMedalChip
import com.jchuang1977.runeward.ui.components.TarotCardSize
import com.jchuang1977.runeward.ui.components.TarotCardView
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    runRepository: RunRepository,
    onBack: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val history by runRepository.historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val stats by runRepository.statsFlow.collectAsStateWithLifecycle(initialValue = RunStats())
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedRecord by remember { mutableStateOf<RunHistoryRecord?>(null) }
    var inspectedRelic by remember { mutableStateOf<RelicId?>(null) }
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }

    Scaffold(
        containerColor = palette.bgObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = context.getString(R.string.history_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.goldHighlight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = context.getString(R.string.action_back),
                            tint = palette.goldHighlight
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceSlate)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            PrimaryTabRow(
                selectedTabIndex = tabIndex,
                containerColor = palette.surfaceSlate,
                contentColor = palette.goldHighlight,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabIndex, matchContentSize = false),
                        color = palette.gildedGold
                    )
                }
            ) {
                listOf(
                    R.string.history_tab_runs,
                    R.string.history_tab_achievements
                ).forEachIndexed { idx, res ->
                    Tab(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
                        text = {
                            Text(
                                text = context.getString(res),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (tabIndex == idx) palette.goldHighlight else palette.textSecondary
                            )
                        }
                    )
                }
            }

            if (tabIndex == 1) {
                val unlockedCount = stats.unlockedAchievements.size
                val totalCount = AchievementId.entries.size
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "ach_progress") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceSlate,
                            border = BorderStroke(1.2.dp, palette.gildedGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = context.getString(R.string.ach_progress, unlockedCount, totalCount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldHighlight
                                )
                                if (stats.maxUnlockedAscension > 0) {
                                    Text(
                                        text = "${context.getString(R.string.ascension_label)} ${context.getString(R.string.ascension_level, stats.maxUnlockedAscension)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.expoMagenta
                                    )
                                }
                            }
                        }
                    }

                    items(AchievementId.entries, key = { it.name }) { ach ->
                        val unlocked = ach in stats.unlockedAchievements
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (unlocked) 1f else 0.62f),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceSlate,
                            border = BorderStroke(
                                1.2.dp,
                                if (unlocked) palette.goldHighlight else palette.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (unlocked) palette.emeraldRune.copy(alpha = 0.18f) else palette.surfaceRaised,
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (unlocked) palette.emeraldRune else palette.outline
                                    ),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (unlocked) palette.emeraldRune else palette.textMuted,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = context.getString(RunewardAssets.achievementNameRes(ach)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (unlocked) palette.goldHighlight else palette.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = context.getString(RunewardAssets.achievementDescRes(ach)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = context.getString(R.string.history_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(history, key = { it.id }) { rec ->
                        val accent = if (rec.won) palette.goldHighlight else palette.atkGlow
                        Surface(
                            onClick = { selectedRecord = rec },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceSlate,
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accent.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, accent)
                                        ) {
                                            Text(
                                                text = context.getString(if (rec.won) R.string.history_won_tag else R.string.history_lost_tag),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.surfaceRaised
                                        ) {
                                            Text(
                                                text = context.getString(RunewardAssets.heroNameRes(rec.heroClass)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textPrimary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (rec.ascension > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.expoMagenta.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = context.getString(R.string.ascension_level, rec.ascension),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.expoMagenta,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (rec.mode == GameMode.DAILY) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.sklDeep
                                            ) {
                                                Text(
                                                    text = context.getString(R.string.history_daily_tag),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.sklGlow,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (rec.isEndless) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.powDeep
                                            ) {
                                                Text(
                                                    text = context.getString(R.string.endless_badge),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.goldHighlight,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${rec.score} pts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldHighlight
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${context.getString(R.string.history_act_floor, rec.actReached, rec.floorReached)} · ${context.getString(RunewardAssets.diffNameRes(rec.diff))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = dateFmt.format(Date(rec.timestampMs)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textMuted
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = context.getString(R.string.result_kills, rec.kills),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = context.getString(R.string.hud_deck_count, rec.deck.size),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                    if (rec.relics.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            rec.relics.take(5).forEach { rel ->
                                                Icon(
                                                    painter = painterResource(id = RunewardAssets.relicIcon(rel)),
                                                    contentDescription = null,
                                                    tint = palette.goldHighlight,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedRecord?.let { rec ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedRecord = null },
            sheetState = sheetState,
            containerColor = palette.surfaceSlate,
            contentColor = palette.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${context.getString(R.string.history_act_floor, rec.actReached, rec.floorReached)} · ${rec.score} pts",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.goldHighlight
                )
                if (rec.relics.isNotEmpty()) {
                    Text(
                        text = context.getString(R.string.history_relics_title, rec.relics.size),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rec.relics.forEach { relic ->
                            RelicMedalChip(relic = relic, onClick = { inspectedRelic = relic })
                        }
                    }
                }
                Text(
                    text = context.getString(R.string.history_deck_title, rec.deck.size),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textSecondary
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(rec.deck, key = { idx, c -> "${idx}_${c.id}_${c.upgraded}" }) { idx, snap ->
                        Box(contentAlignment = Alignment.Center) {
                            TarotCardView(
                                card = CardInstance(uid = idx.toLong(), id = snap.id, upgraded = snap.upgraded),
                                size = TarotCardSize.COMPACT
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedRelic?.let { relic ->
        RelicInfoDialog(relic = relic, onDismiss = { inspectedRelic = null })
    }
}
