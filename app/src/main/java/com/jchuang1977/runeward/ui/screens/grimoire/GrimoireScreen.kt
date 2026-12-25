package com.jchuang1977.runeward.ui.screens.grimoire

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.data.RunStats
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.components.TarotCardSize
import com.jchuang1977.runeward.ui.components.TarotCardView
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrimoireScreen(
    runRepository: RunRepository,
    onBack: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val stats by runRepository.statsFlow.collectAsStateWithLifecycle(initialValue = RunStats())

    var tabIndex by remember { mutableIntStateOf(0) }
    var showUpgraded by remember { mutableStateOf(false) }
    var admiredCard by remember { mutableStateOf<CardInstance?>(null) }
    var admiredFoe by remember { mutableStateOf<FoeKind?>(null) }

    val allCardIds = remember { GameCatalog.CARDS.keys.toList() }
    val allCards = remember(showUpgraded) {
        allCardIds.mapIndexed { idx, id ->
            CardInstance(uid = idx.toLong(), id = id, upgraded = showUpgraded)
        }
    }

    val unlockedCardCount = stats.discoveredCards.count { it in GameCatalog.CARDS }
    val unlockedRelicCount = stats.discoveredRelics.size
    val unlockedFoeCount = stats.discoveredFoes.size

    Scaffold(
        containerColor = palette.bgObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = context.getString(R.string.grimoire_title),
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
                val tabLabels = listOf(
                    context.getString(R.string.grimoire_tab_cards_count, unlockedCardCount, allCardIds.size),
                    context.getString(R.string.grimoire_tab_relics_count, unlockedRelicCount, RelicId.entries.size),
                    context.getString(R.string.grimoire_tab_foes_count, unlockedFoeCount, FoeKind.entries.size)
                )
                tabLabels.forEachIndexed { idx, label ->
                    Tab(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (tabIndex == idx) palette.goldHighlight else palette.textSecondary,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (tabIndex) {
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.grimoire_show_upgraded),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (showUpgraded) palette.emeraldRune else palette.textSecondary
                        )
                        Switch(
                            checked = showUpgraded,
                            onCheckedChange = { showUpgraded = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.bgObsidian,
                                checkedTrackColor = palette.emeraldRune
                            )
                        )
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "card_progress") {
                            CollectionProgressBanner(
                                unlocked = unlockedCardCount,
                                total = allCardIds.size
                            )
                        }
                        items(allCards, key = { "${it.id}_${it.upgraded}" }) { card ->
                            val unlocked = card.id in stats.discoveredCards
                            Box(contentAlignment = Alignment.Center) {
                                if (unlocked) {
                                    TarotCardView(
                                        card = card,
                                        size = TarotCardSize.COMPACT,
                                        onClick = { admiredCard = card }
                                    )
                                } else {
                                    LockedTarotCardSlot()
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(key = "relic_progress") {
                            CollectionProgressBanner(
                                unlocked = unlockedRelicCount,
                                total = RelicId.entries.size
                            )
                        }
                        items(RelicId.entries, key = { it.name }) { relic ->
                            val unlocked = relic in stats.discoveredRelics
                            val isBossRelic = relic in GameCatalog.BOSS_RELIC_POOL
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (unlocked) 1f else 0.56f),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceSlate,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        unlocked && isBossRelic -> palette.goldHighlight
                                        unlocked -> palette.gildedGold.copy(alpha = 0.65f)
                                        else -> palette.outline
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.surfaceRaised,
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (unlocked) palette.gildedGold else palette.outline
                                        ),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (unlocked) {
                                                Icon(
                                                    painter = painterResource(id = RunewardAssets.relicIcon(relic)),
                                                    contentDescription = null,
                                                    tint = palette.goldHighlight,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = palette.textMuted,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (unlocked) {
                                                context.getString(RunewardAssets.relicNameRes(relic))
                                            } else {
                                                context.getString(R.string.grimoire_undiscovered_name)
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (unlocked) palette.goldHighlight else palette.textMuted
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (unlocked) {
                                                context.getString(RunewardAssets.relicDescRes(relic))
                                            } else {
                                                context.getString(R.string.grimoire_undiscovered_relic)
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Bestiary Oil-Painting Collectible Gallery (2-column Grid)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(span = { GridItemSpan(2) }, key = "foe_progress") {
                            CollectionProgressBanner(
                                unlocked = unlockedFoeCount,
                                total = FoeKind.entries.size
                            )
                        }
                        items(FoeKind.entries, key = { it.name }) { kind ->
                            val unlocked = kind in stats.discoveredFoes
                            val def = GameCatalog.foeDef(kind)
                            FoeGalleryTile(
                                kind = kind,
                                isBoss = def.isBoss,
                                baseHp = def.baseHp,
                                unlocked = unlocked,
                                onClick = if (unlocked) ({ admiredFoe = kind }) else null
                            )
                        }
                    }
                }
            }
        }
    }

    admiredCard?.let { card ->
        CardArtworkViewerDialog(
            card = card,
            onDismiss = { admiredCard = null }
        )
    }

    admiredFoe?.let { kind ->
        FoeArtworkViewerDialog(
            kind = kind,
            onDismiss = { admiredFoe = null }
        )
    }
}

@Composable
private fun CollectionProgressBanner(
    unlocked: Int,
    total: Int
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val progress = if (total > 0) unlocked.toFloat() / total.toFloat() else 0f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceSlate,
        border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.goldHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = context.getString(R.string.grimoire_collected_progress, unlocked, total),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldHighlight
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = palette.gildedGold,
                trackColor = palette.surfaceRaised
            )
        }
    }
}

@Composable
private fun LockedTarotCardSlot() {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .width(TarotCardSize.COMPACT.width)
            .height(TarotCardSize.COMPACT.height)
            .padding(top = 5.dp, start = 5.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1527), Color(0xFF100C1A), Color(0xFF0A0812))
                )
            )
            .border(BorderStroke(1.2.dp, palette.outline.copy(alpha = 0.85f)), shape)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .border(0.8.dp, palette.gildedGold.copy(alpha = 0.24f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceRaised.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = context.getString(R.string.grimoire_undiscovered_name),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textMuted
                )
            }
        }
    }
}

@Composable
private fun FoeGalleryTile(
    kind: FoeKind,
    isBoss: Boolean,
    baseHp: Int,
    unlocked: Boolean,
    onClick: (() -> Unit)?
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val frameColor = when {
        unlocked && isBoss -> palette.atkGlow
        unlocked -> palette.gildedGold
        isBoss -> palette.atkDeep
        else -> palette.outline
    }

    Surface(
        onClick = { onClick?.invoke() },
        enabled = unlocked,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.72f),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceSlate,
        border = BorderStroke(if (unlocked) 1.4.dp else 1.dp, frameColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Square Museum Portrait Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF0A0812))
                    .border(
                        1.dp,
                        if (unlocked) frameColor.copy(alpha = 0.75f) else palette.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Image(
                        painter = painterResource(id = RunewardAssets.foeArt(kind)),
                        contentDescription = context.getString(RunewardAssets.foeNameRes(kind)),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceRaised,
                            border = BorderStroke(1.dp, frameColor),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = context.getString(R.string.grimoire_undiscovered_foe),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 13.sp
                            ),
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (isBoss) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.atkDeep.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, palette.atkGlow),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = context.getString(R.string.node_boss),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldHighlight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (unlocked) {
                        context.getString(RunewardAssets.foeNameRes(kind))
                    } else {
                        context.getString(R.string.grimoire_undiscovered_name)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        unlocked && isBoss -> palette.atkGlow
                        unlocked -> palette.goldHighlight
                        else -> palette.textMuted
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (unlocked) {
                        context.getString(R.string.grimoire_foe_hp, baseHp)
                    } else {
                        "HP · ??"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FoeArtworkViewerDialog(
    kind: FoeKind,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val def = GameCatalog.foeDef(kind)
    val accent = if (def.isBoss) palette.atkGlow else palette.goldHighlight

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceSlate,
            border = BorderStroke(1.8.dp, accent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = context.getString(RunewardAssets.foeNameRes(kind)),
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent
                        )
                        if (def.isBoss) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.atkDeep,
                                border = BorderStroke(1.dp, palette.atkGlow)
                            ) {
                                Text(
                                    text = context.getString(R.string.node_boss),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldHighlight,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = context.getString(R.string.action_close),
                            tint = palette.textSecondary
                        )
                    }
                }

                // Museum-grade Double Gilded Frame for Full Uncropped Oil Painting
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(2.dp, accent, RoundedCornerShape(16.dp))
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, palette.gildedGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                ) {
                    Image(
                        painter = painterResource(id = RunewardAssets.foeArt(kind)),
                        contentDescription = context.getString(RunewardAssets.foeNameRes(kind)),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceRaised,
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = context.getString(R.string.grimoire_foe_hp, def.baseHp),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldHighlight
                        )
                        Text(
                            text = context.getString(RunewardAssets.foeLoreRes(kind)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardArtworkViewerDialog(
    card: CardInstance,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val def = RunewardEngine.effectiveCard(card.copy(upgraded = false))
    val canUpgrade = def.type != CardType.CURSE
    var viewArtMode by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceSlate,
            border = BorderStroke(
                1.8.dp,
                if (def.type == CardType.CURSE) palette.expoMagenta else palette.gildedGold
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = context.getString(RunewardAssets.cardNameRes(card.id)),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.goldHighlight
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = context.getString(R.string.action_close),
                            tint = palette.textSecondary
                        )
                    }
                }

                if (canUpgrade) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { viewArtMode = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (viewArtMode) palette.gildedGold.copy(alpha = 0.22f) else palette.surfaceRaised,
                            border = BorderStroke(1.2.dp, if (viewArtMode) palette.goldHighlight else palette.outline)
                        ) {
                            Text(
                                text = context.getString(R.string.grimoire_view_art),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (viewArtMode) palette.goldHighlight else palette.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                        Surface(
                            onClick = { viewArtMode = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (!viewArtMode) palette.emeraldRune.copy(alpha = 0.18f) else palette.surfaceRaised,
                            border = BorderStroke(1.2.dp, if (!viewArtMode) palette.emeraldRune else palette.outline)
                        ) {
                            Text(
                                text = context.getString(R.string.grimoire_view_compare),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!viewArtMode) palette.emeraldRune else palette.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }

                if (viewArtMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .aspectRatio(0.75f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black)
                            .border(2.dp, palette.gildedGold, RoundedCornerShape(18.dp))
                            .padding(4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, palette.goldHighlight.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = RunewardAssets.cardArt(card.id)),
                            contentDescription = context.getString(RunewardAssets.cardNameRes(card.id)),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    val lines = RunewardAssets.cardEffectLines(context, card.copy(upgraded = false))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceRaised,
                        border = BorderStroke(1.dp, palette.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = context.getString(RunewardAssets.cardTypeRes(def.type)),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.goldHighlight
                            )
                            Text(
                                text = lines.joinToString(" · ") { it.text },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        TarotCardView(
                            card = card.copy(upgraded = false),
                            size = TarotCardSize.LARGE
                        )
                        TarotCardView(
                            card = card.copy(upgraded = true),
                            size = TarotCardSize.LARGE,
                            selected = true
                        )
                    }
                }

                TextButton(onClick = onDismiss) {
                    Text(context.getString(R.string.action_close), color = palette.goldHighlight)
                }
            }
        }
    }
}
