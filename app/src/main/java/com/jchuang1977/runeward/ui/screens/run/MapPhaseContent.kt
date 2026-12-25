package com.jchuang1977.runeward.ui.screens.run

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.MysteryOutcome
import com.jchuang1977.runeward.domain.model.NodeKind
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.roundToInt

@Composable
fun MapPhaseContent(
    run: RunState,
    mysteryNotice: MysteryNotice?,
    onEnterNode: (Int) -> Unit,
    onDismissMystery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val context = LocalContext.current
    val openChoices = RunewardEngine.availableChoices(run).toSet()
    val scrollState = rememberScrollState()

    // Scroll to bottom initially so floor 1 is in view
    LaunchedEffect(run.act) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    val pulse = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "map_pulse")
        val p by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "node_pulse"
        )
        p
    } else 0.7f

    val bossKind = GameCatalog.ACT_BOSSES[run.act % GameCatalog.ACTS]
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Boss Summit Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceSlate.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, palette.atkGlow.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_node_boss),
                    contentDescription = null,
                    tint = palette.atkGlow,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${context.getString(R.string.node_boss)}: ${context.getString(RunewardAssets.foeNameRes(bossKind))}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.goldHighlight
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val mapHeightDp = maxOf(maxHeight, 520.dp)
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { mapHeightDp.toPx() }
            val padX = with(density) { 40.dp.toPx() }
            val padTop = with(density) { 36.dp.toPx() }
            val padBottom = with(density) { 32.dp.toPx() }
            val usableW = (widthPx - padX * 2).coerceAtLeast(1f)
            val usableH = (heightPx - padTop - padBottom).coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(mapHeightDp)
                ) {

            fun nodeCenter(index: Int): Offset {
                val nd = run.map[index]
                val x = padX + (nd.lane / (GameCatalog.LANES - 1f)) * usableW
                val y = heightPx - padBottom - (nd.floor.toFloat() / (GameCatalog.FLOORS - 1f)) * usableH
                return Offset(x, y)
            }

            // Gilded Dashed Roads
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                run.map.forEachIndexed { i, nd ->
                    val p0 = nodeCenter(i)
                    nd.next.forEach { j ->
                        val p1 = nodeCenter(j)
                        val isOpenEdge = (i == run.currentNode && j in openChoices)
                        drawLine(
                            color = if (isOpenEdge) {
                                palette.goldHighlight.copy(alpha = 0.90f)
                            } else {
                                palette.gildedGold.copy(alpha = 0.30f)
                            },
                            start = p0,
                            end = p1,
                            strokeWidth = if (isOpenEdge) 3.dp.toPx() else 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (isOpenEdge) null else dash
                        )
                    }
                }
            }

            // Interactive Nodes (>= 48.dp touch target)
            run.map.forEachIndexed { index, nd ->
                val center = nodeCenter(index)
                val isReachable = index in openChoices
                val isCurrent = index == run.currentNode
                val isPast = nd.floor < run.floor || (nd.floor == run.floor && !isCurrent)
                val isBossNode = nd.kind == NodeKind.BOSS

                val nodeVisualSize = if (isBossNode) 58.dp else 44.dp
                val touchSize = if (isBossNode) 68.dp else 56.dp
                val touchPx = with(density) { touchSize.toPx() }

                val kindColor = when (nd.kind) {
                    NodeKind.FIGHT -> palette.textPrimary
                    NodeKind.ELITE -> palette.atkGlow
                    NodeKind.REST -> palette.burnOrange
                    NodeKind.SHOP -> palette.goldHighlight
                    NodeKind.CHEST -> palette.powGlow
                    NodeKind.EVENT -> palette.expoMagenta
                    NodeKind.BOSS -> palette.hpRed
                }
                val kindLabel = context.getString(RunewardAssets.nodeNameRes(nd.kind))

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (center.x - touchPx / 2f).roundToInt(),
                                (center.y - touchPx / 2f).roundToInt()
                            )
                        }
                        .size(touchSize)
                        .clip(CircleShape)
                        .semantics { contentDescription = "$kindLabel, ${nd.floor + 1}" }
                        .clickable(enabled = isReachable, role = Role.Button) { onEnterNode(index) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isReachable) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = palette.goldHighlight.copy(alpha = pulse * 0.35f),
                                radius = size.minDimension * 0.48f
                            )
                        }
                    }

                    Surface(
                        onClick = { onEnterNode(index) },
                        enabled = isReachable,
                        shape = CircleShape,
                        color = when {
                            isCurrent -> palette.gildedGold.copy(alpha = 0.28f)
                            isPast -> palette.surfaceSlate.copy(alpha = 0.55f)
                            else -> palette.surfaceSlate
                        },
                        border = BorderStroke(
                            width = if (isCurrent || isReachable) 2.2.dp else 1.4.dp,
                            color = when {
                                isCurrent -> palette.goldHighlight
                                isReachable -> palette.goldHighlight.copy(alpha = 0.6f + pulse * 0.4f)
                                isPast -> palette.outline.copy(alpha = 0.5f)
                                else -> kindColor.copy(alpha = 0.72f)
                            }
                        ),
                        modifier = Modifier
                            .size(nodeVisualSize)
                            .alpha(if (isPast && !isCurrent) 0.45f else 1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.nodeIcon(nd.kind)),
                                contentDescription = null,
                                tint = if (isCurrent) palette.goldHighlight else kindColor,
                                modifier = Modifier.size(if (isBossNode) 30.dp else 21.dp)
                            )
                        }
                    }
                }
            }
                }
            }
        }

        // Legend Row
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            listOf(
                NodeKind.FIGHT to palette.textPrimary,
                NodeKind.ELITE to palette.atkGlow,
                NodeKind.REST to palette.burnOrange,
                NodeKind.SHOP to palette.goldHighlight,
                NodeKind.EVENT to palette.expoMagenta
            ).forEach { (kind, tint) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        painter = painterResource(id = RunewardAssets.nodeIcon(kind)),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = context.getString(RunewardAssets.nodeNameRes(kind)),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }

    mysteryNotice?.let { notice ->
        val bodyText = when (notice.outcome) {
            MysteryOutcome.GOLD -> context.getString(R.string.mystery_gold)
            MysteryOutcome.HEAL -> context.getString(R.string.mystery_heal)
            MysteryOutcome.UPGRADE -> {
                val cardName = notice.upgradedCardId?.let { context.getString(RunewardAssets.cardNameRes(it)) }
                if (cardName != null) context.getString(R.string.mystery_upgrade, cardName)
                else context.getString(R.string.mystery_upgrade_generic)
            }
            MysteryOutcome.RELIC -> {
                val relicName = notice.relic?.let { context.getString(RunewardAssets.relicNameRes(it)) }.orEmpty()
                context.getString(R.string.mystery_relic, relicName)
            }
            MysteryOutcome.HURT -> context.getString(R.string.mystery_hurt)
        }
        AlertDialog(
            onDismissRequest = onDismissMystery,
            containerColor = palette.surfaceSlate,
            titleContentColor = palette.goldHighlight,
            textContentColor = palette.textPrimary,
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_node_event),
                    contentDescription = null,
                    tint = palette.expoMagenta,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = context.getString(R.string.mystery_title),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = bodyText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissMystery) {
                    Text(
                        text = context.getString(R.string.action_confirm),
                        color = palette.goldHighlight
                    )
                }
            }
        )
    }
}
