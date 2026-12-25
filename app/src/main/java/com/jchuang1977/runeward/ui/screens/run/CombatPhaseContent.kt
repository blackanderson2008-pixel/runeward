package com.jchuang1977.runeward.ui.screens.run

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.assets.StatusKind
import com.jchuang1977.runeward.ui.components.CombatVfxOverlay
import com.jchuang1977.runeward.ui.components.DeckPileTab
import com.jchuang1977.runeward.ui.components.FoeStageCard
import com.jchuang1977.runeward.ui.components.StatusBadgeRow
import com.jchuang1977.runeward.ui.components.TargetingArcOverlay
import com.jchuang1977.runeward.ui.components.TarotCardSize
import com.jchuang1977.runeward.ui.components.TarotCardView
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun CombatPhaseContent(
    state: RunUiState,
    run: RunState,
    onSelectTarget: (Int) -> Unit,
    onTapHandCard: (Int) -> Unit,
    onPlayCard: (handIndex: Int, targetIndex: Int) -> Unit,
    onEndTurn: () -> Unit,
    onOpenPile: (DeckPileTab) -> Unit,
    onStatusClick: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val fight = run.fight ?: return
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val context = LocalContext.current
    val density = LocalDensity.current

    // Track root coordinates for drag-to-cast targeting arc
    val foeCenters = remember { mutableStateMapOf<Int, Offset>() }
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOriginRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }

    // Red flash when player takes damage
    val hurtFlash = remember { Animatable(0f) }
    LaunchedEffect(state.playerHitNonce) {
        if (state.playerHitNonce > 0 && !reducedMotion) {
            hurtFlash.snapTo(0.45f)
            hurtFlash.animateTo(0f, tween(360))
        }
    }

    val hoveredFoeIndex: Int? = remember(draggingIndex, dragPointerRoot, foeCenters.size, fight.foes) {
        val dIdx = draggingIndex ?: return@remember null
        val card = fight.hand.getOrNull(dIdx) ?: return@remember null
        if (!RunewardEngine.needsTarget(card)) return@remember null
        val thresholdPx = with(density) { 96.dp.toPx() }
        fight.foes.indices
            .filter { fight.foes[it].isAlive }
            .mapNotNull { idx ->
                val c = foeCenters[idx] ?: return@mapNotNull null
                idx to hypot(dragPointerRoot.x - c.x, dragPointerRoot.y - c.y)
            }
            .minByOrNull { it.second }
            ?.takeIf { it.second <= thresholdPx }
            ?.first
    }

    val activeTargetIndex = hoveredFoeIndex ?: state.selectedTargetIndex

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        val isCompactHeight = maxHeight < 560.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = if (isCompactHeight) 4.dp else 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Foe Arena Stage (measures available height so HP bar & name are NEVER clipped)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.05f),
                contentAlignment = Alignment.Center
            ) {
                val stageHeight = maxHeight
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    fight.foes.forEachIndexed { idx, foe ->
                        FoeStageCard(
                            run = run,
                            foe = foe,
                            foeIndex = idx,
                            totalFoes = fight.foes.size,
                            isTargeted = idx == activeTargetIndex && (state.selectedHandIndex != null || draggingIndex != null || fight.foes.count { it.isAlive } > 1),
                            hitNonce = state.foeHitNonces[idx] ?: 0,
                            floatingHit = state.floatingFoeDamage[idx],
                            onSelect = { onSelectTarget(idx) },
                            onStatusClick = onStatusClick,
                            onCenterMeasured = { center -> foeCenters[idx] = center },
                            maxStageHeight = stageHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Player Status Strip & Energy Crystal Orb
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = if (isCompactHeight) 6.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Player HP Bar
                            val hpRatio = if (run.maxHp > 0) (run.hp.toFloat() / run.maxHp.toFloat()).coerceIn(0f, 1f) else 0f
                            Box(
                                modifier = Modifier
                                    .width(152.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC0A0810))
                                    .border(
                                        1.dp,
                                        if (fight.block > 0) palette.sklGlow else palette.outline,
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(hpRatio)
                                        .height(20.dp)
                                        .align(Alignment.CenterStart)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF15803D), palette.hpGreen)
                                            )
                                        )
                                )
                                Text(
                                    text = "${run.hp}/${run.maxHp}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }

                            // Block Badge
                            if (fight.block > 0) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.sklDeep,
                                    border = BorderStroke(1.dp, palette.sklGlow)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_shield),
                                            contentDescription = null,
                                            tint = palette.sklGlow,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${fight.block}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            // Floating Player Delta
                            state.floatingPlayerDelta?.let { delta ->
                                Text(
                                    text = delta,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (delta.startsWith("+")) palette.emeraldRune else palette.atkGlow
                                )
                            }
                        }

                        // Player Buffs / Debuffs + Hint
                        Row(
                            modifier = Modifier.padding(top = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = context.getString(R.string.hud_turn_label, fight.turn),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                            StatusBadgeRow(
                                stats = fight.playerStats,
                                onStatusClick = onStatusClick
                            )
                        }
                    }

                    // Glowing Golden Energy Crystal Orb
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(10.dp, CircleShape, ambientColor = palette.goldHighlight, spotColor = palette.goldHighlight)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (fight.energy > 0) {
                                        listOf(Color(0xFFFFF6C2), Color(0xFFE5A522), Color(0xFF703F08))
                                    } else {
                                        listOf(Color(0xFF4B445C), Color(0xFF231E30), Color(0xFF120F1B))
                                    }
                                )
                            )
                            .border(2.dp, palette.goldHighlight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${fight.energy}/${fight.maxEnergy}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (fight.energy > 0) Color(0xFF1A1004) else palette.textMuted
                            )
                        }
                    }
                }
            }

            // Contextual hint strip when a card is selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 16.dp else 22.dp),
                contentAlignment = Alignment.Center
            ) {
                val selectedIdx = state.selectedHandIndex
                if (selectedIdx != null) {
                    val c = fight.hand.getOrNull(selectedIdx)
                    val hintText = if (c != null && RunewardEngine.needsTarget(c) && fight.foes.count { it.isAlive } > 1) {
                        context.getString(R.string.combat_tap_target)
                    } else {
                        context.getString(R.string.combat_tap_confirm)
                    }
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldHighlight,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 3. Ergonomic Fanned Hand (Drag-to-Cast + Tap-to-Select)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 160.dp else 186.dp)
            ) {
                val n = fight.hand.size
                val cardW = TarotCardSize.HAND.width
                val maxW = maxWidth
                val stepDp = if (n <= 1) 0.dp else {
                    val ideal = cardW + 4.dp
                    val maxSpan = (maxW - cardW).coerceAtLeast(0.dp)
                    minOf(ideal, maxSpan / (n - 1))
                }
                val totalRowW = if (n <= 1) cardW else cardW + stepDp * (n - 1)
                val startX = ((maxW - totalRowW) / 2f).coerceAtLeast(0.dp)
                val castLiftPx = with(density) { 88.dp.toPx() }

                fight.hand.forEachIndexed { idx, card ->
                    val def = RunewardEngine.effectiveCard(card)
                    val canPlay = !def.unplayable && def.cost <= fight.energy
                    val isSelected = state.selectedHandIndex == idx
                    val isDragging = draggingIndex == idx

                    val centerOffset = if (n > 1) idx - (n - 1) / 2f else 0f
                    val fanRotation = if (reducedMotion || isSelected || isDragging) 0f else (centerOffset * 2.6f).coerceIn(-10f, 10f)
                    val fanArcDrop = if (reducedMotion || isSelected || isDragging) 0.dp else (abs(centerOffset) * 3.5f).dp

                    val liftY by animateDpAsState(
                        targetValue = when {
                            isDragging -> if (isCompactHeight) (-22).dp else (-32).dp
                            isSelected -> if (isCompactHeight) (-16).dp else (-24).dp
                            else -> fanArcDrop + if (isCompactHeight) 6.dp else 16.dp
                        },
                        animationSpec = tween(160),
                        label = "card_lift_$idx"
                    )
                    val cardScale by animateFloatAsState(
                        targetValue = when {
                            isDragging -> 1.12f
                            isSelected -> 1.16f
                            else -> 1f
                        },
                        animationSpec = tween(160),
                        label = "card_scale_$idx"
                    )

                    var cardPosRoot by remember(card.uid) { mutableStateOf(Offset.Zero) }
                    val xPos = startX + stepDp * idx

                    Box(
                        modifier = Modifier
                            .offset(x = xPos, y = liftY)
                            .zIndex(if (isDragging) 30f else if (isSelected) 20f else idx.toFloat())
                            .scale(cardScale)
                            .graphicsLayer { rotationZ = fanRotation }
                            .onGloballyPositioned { coords ->
                                val pos = coords.positionInRoot()
                                cardPosRoot = Offset(
                                    pos.x + coords.size.width / 2f,
                                    pos.y + coords.size.height * 0.35f
                                )
                            }
                            .pointerInput(card.uid, canPlay, fight.turn) {
                                detectDragGestures(
                                    onDragStart = { startLocal ->
                                        if (!canPlay) return@detectDragGestures
                                        draggingIndex = idx
                                        dragOriginRoot = cardPosRoot
                                        dragPointerRoot = Offset(
                                            cardPosRoot.x - size.width / 2f + startLocal.x,
                                            cardPosRoot.y - size.height * 0.35f + startLocal.y
                                        )
                                    },
                                    onDrag = { change, dragAmount ->
                                        if (draggingIndex != idx) return@detectDragGestures
                                        change.consume()
                                        dragPointerRoot = Offset(
                                            dragPointerRoot.x + dragAmount.x,
                                            dragPointerRoot.y + dragAmount.y
                                        )
                                    },
                                    onDragCancel = {
                                        if (draggingIndex == idx) draggingIndex = null
                                    },
                                    onDragEnd = {
                                        if (draggingIndex != idx) return@detectDragGestures
                                        val liftedEnough = (dragOriginRoot.y - dragPointerRoot.y) > castLiftPx
                                        val needsTgt = RunewardEngine.needsTarget(card)
                                        val targetHit = hoveredFoeIndex
                                        draggingIndex = null
                                        if (needsTgt && targetHit != null) {
                                            onPlayCard(idx, targetHit)
                                        } else if (liftedEnough) {
                                            onPlayCard(idx, state.selectedTargetIndex)
                                        }
                                    }
                                )
                            }
                    ) {
                        TarotCardView(
                            card = card,
                            size = TarotCardSize.HAND,
                            playable = canPlay,
                            selected = isSelected || isDragging,
                            fight = fight,
                            targetIndex = activeTargetIndex,
                            relics = run.relics,
                            onClick = { onTapHandCard(idx) }
                        )
                    }
                }
            }

            // 4. Bottom Action Bar (Draw / Discard / Exhaust + End Turn)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PilePillButton(
                        label = context.getString(R.string.hud_draw_pile, fight.drawPile.size),
                        tint = palette.sklGlow,
                        onClick = { onOpenPile(DeckPileTab.DRAW) }
                    )
                    PilePillButton(
                        label = context.getString(R.string.hud_discard_pile, fight.discardPile.size),
                        tint = palette.textSecondary,
                        onClick = { onOpenPile(DeckPileTab.DISCARD) }
                    )
                    if (fight.exhaustPile.isNotEmpty()) {
                        PilePillButton(
                            label = context.getString(R.string.hud_exhaust_pile, fight.exhaustPile.size),
                            tint = palette.expoMagenta,
                            onClick = { onOpenPile(DeckPileTab.EXHAUST) }
                        )
                    }
                }

                Button(
                    onClick = onEndTurn,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.burnOrange,
                        contentColor = Color(0xFF1A0D04)
                    )
                ) {
                    Text(
                        text = context.getString(R.string.action_end_turn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Spell / Slash / Fire / Shield VFX Overlay
        CombatVfxOverlay(
            trigger = state.activeVfx,
            foeCenters = foeCenters,
            rootTopLeft = rootTopLeft
        )

        // Golden Bézier Targeting Arc Overlay while dragging a card
        val dragIdx = draggingIndex
        if (dragIdx != null) {
            val startLocal = dragOriginRoot - rootTopLeft
            val endLocal = (hoveredFoeIndex?.let { foeCenters[it] } ?: dragPointerRoot) - rootTopLeft
            TargetingArcOverlay(
                start = startLocal,
                end = endLocal,
                isLockedOnTarget = hoveredFoeIndex != null || !RunewardEngine.needsTarget(fight.hand[dragIdx])
            )
        }

        // Damage flash overlay
        if (hurtFlash.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.hpRed.copy(alpha = hurtFlash.value))
            )
        }
    }
}

@Composable
private fun PilePillButton(
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = RunewardTheme.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
        modifier = Modifier.height(48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}
