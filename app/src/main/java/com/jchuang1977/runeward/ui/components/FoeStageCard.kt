package com.jchuang1977.runeward.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.FoeMove
import com.jchuang1977.runeward.domain.model.FoeState
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.assets.StatusKind
import com.jchuang1977.runeward.ui.screens.run.FloatingFoeHit
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.roundToInt

@Composable
fun FoeStageCard(
    run: RunState,
    foe: FoeState,
    foeIndex: Int,
    totalFoes: Int,
    isTargeted: Boolean,
    hitNonce: Int,
    floatingHit: FloatingFoeHit?,
    onSelect: () -> Unit,
    onStatusClick: (StatusKind) -> Unit,
    onCenterMeasured: (androidx.compose.ui.geometry.Offset) -> Unit,
    maxStageHeight: Dp = 240.dp,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val context = LocalContext.current
    val isBoss = GameCatalog.foeDef(foe.kind).isBoss
    val preferredPortraitSize = when {
        isBoss -> 152.dp
        totalFoes == 1 -> 132.dp
        totalFoes == 2 -> 112.dp
        else -> 94.dp
    }
    // Always reserve enough vertical space for Intent pill + HP bar + Name + Status row
    val portraitSize = (maxStageHeight - 92.dp).coerceIn(58.dp, preferredPortraitSize)

    // Idle breathing bob
    val bobY = if (!reducedMotion && foe.isAlive) {
        val inf = rememberInfiniteTransition(label = "foe_bob_$foeIndex")
        val v by inf.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600 + foeIndex * 220, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob"
        )
        v
    } else 0f

    // Hit shake animation
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(hitNonce) {
        if (hitNonce > 0 && !reducedMotion) {
            listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach { target ->
                shakeX.animateTo(target, animationSpec = tween(38))
            }
        }
    }

    var showIntentDialog by remember { mutableStateOf(false) }

    val move = RunewardEngine.intent(foe)
    val intentVisual = when (move) {
        is FoeMove.Attack -> {
            val dmg = RunewardEngine.previewFoeAttackDamage(run, foe, move)
            val txt = if (move.hits > 1) "$dmg ×${move.hits}" else "$dmg"
            Triple(R.drawable.ic_sword_atk, palette.atkGlow, txt)
        }
        is FoeMove.Block -> {
            val blk = RunewardEngine.previewFoeBlock(foe, move)
            Triple(R.drawable.ic_shield, palette.sklGlow, context.getString(R.string.intent_block_short, blk))
        }
        is FoeMove.Buff -> Triple(R.drawable.ic_stat_might, palette.mightRed, context.getString(R.string.intent_buff_short, move.might))
        is FoeMove.Weak -> Triple(R.drawable.ic_stat_weak, palette.weakLime, context.getString(R.string.intent_weak_short, move.stacks))
        is FoeMove.Burn -> Triple(R.drawable.ic_stat_burn, palette.burnOrange, context.getString(R.string.intent_burn_short, move.stacks))
    }
    val intentDetailText = when (move) {
        is FoeMove.Attack -> {
            val dmg = RunewardEngine.previewFoeAttackDamage(run, foe, move)
            if (move.hits > 1) context.getString(R.string.intent_desc_atk_multi, dmg, move.hits)
            else context.getString(R.string.intent_desc_atk, dmg)
        }
        is FoeMove.Block -> context.getString(R.string.intent_desc_block, RunewardEngine.previewFoeBlock(foe, move))
        is FoeMove.Buff -> context.getString(R.string.intent_desc_buff, move.might)
        is FoeMove.Weak -> context.getString(R.string.intent_desc_weak, move.stacks)
        is FoeMove.Burn -> context.getString(R.string.intent_desc_burn, move.stacks)
    }

    Column(
        modifier = modifier
            .alpha(if (foe.isAlive) 1f else 0.18f)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onCenterMeasured(
                    androidx.compose.ui.geometry.Offset(
                        pos.x + coords.size.width / 2f,
                        pos.y + coords.size.height * 0.45f
                    )
                )
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = foe.isAlive, role = Role.Button, onClick = onSelect)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Intent Pill (tap for clear explanation of next enemy action)
        if (foe.isAlive) {
            Surface(
                onClick = { showIntentDialog = true },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xE6100C1A),
                border = BorderStroke(1.2.dp, intentVisual.second.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = intentVisual.first),
                        contentDescription = null,
                        tint = intentVisual.second,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = intentVisual.third,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = intentVisual.second,
                        maxLines = 1
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(26.dp))
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Portrait + Targeting Magic Ring + Floating Damage
        Box(
            modifier = Modifier
                .size(portraitSize)
                .offset { IntOffset(shakeX.value.roundToInt(), bobY.roundToInt()) },
            contentAlignment = Alignment.Center
        ) {
            // Pedestal / Target Ring
            if (isTargeted && foe.isAlive) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = palette.goldHighlight.copy(alpha = 0.22f),
                        radius = size.minDimension * 0.50f
                    )
                    drawCircle(
                        color = palette.goldHighlight,
                        radius = size.minDimension * 0.49f,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                }
            }

            // Circular dark-vignetted portrait
            Box(
                modifier = Modifier
                    .size(portraitSize - 8.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(
                        width = if (isTargeted) 2.2.dp else if (foe.elite || isBoss) 1.6.dp else 1.dp,
                        color = when {
                            isTargeted -> palette.goldHighlight
                            isBoss -> palette.atkGlow
                            foe.elite -> palette.gildedGold
                            else -> palette.outline
                        },
                        shape = CircleShape
                    )
            ) {
                Image(
                    painter = painterResource(id = RunewardAssets.foeArt(foe.kind)),
                    contentDescription = context.getString(RunewardAssets.foeNameRes(foe.kind)),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Floating Hit / Block Absorbed Number
            if (floatingHit != null) {
                val fullyBlocked = floatingHit.hpLost <= 0 && floatingHit.blockAbsorbed > 0
                val badgeBorder = if (fullyBlocked) palette.sklGlow else palette.goldHighlight
                val badgeBg = if (fullyBlocked) Color(0xE60B1E38) else Color(0xDD1A0A0E)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    border = BorderStroke(1.2.dp, badgeBorder),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-6).dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (fullyBlocked) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_shield),
                                contentDescription = null,
                                tint = palette.sklGlow,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = context.getString(R.string.combat_blocked_float, floatingHit.blockAbsorbed),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFBAE6FD)
                            )
                        } else {
                            Text(
                                text = "-${floatingHit.hpLost}",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                color = palette.goldHighlight
                            )
                            if (floatingHit.blockAbsorbed > 0) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_shield),
                                    contentDescription = null,
                                    tint = palette.sklGlow,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "-${floatingHit.blockAbsorbed}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFBAE6FD)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // HP Bar with distinct glowing Active Block Shield Badge
        val hpFraction = if (foe.maxHp > 0) (foe.hp.toFloat() / foe.maxHp.toFloat()).coerceIn(0f, 1f) else 0f
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width((portraitSize + if (foe.block > 0) 0.dp else 14.dp).coerceIn(72.dp, 132.dp))
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xDD0A0810))
                    .border(
                        width = if (foe.block > 0) 1.5.dp else 1.dp,
                        color = if (foe.block > 0) palette.sklGlow else palette.outline,
                        shape = RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hpFraction)
                        .height(18.dp)
                        .align(Alignment.CenterStart)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF991B1B), palette.hpRed)
                            )
                        )
                )
                Text(
                    text = "${foe.hp}/${foe.maxHp}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }

            if (foe.block > 0) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = palette.sklDeep,
                    border = BorderStroke(1.2.dp, palette.sklGlow)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shield),
                            contentDescription = null,
                            tint = palette.sklGlow,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${foe.block}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Foe Name
        Text(
            text = context.getString(RunewardAssets.foeNameRes(foe.kind)),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isTargeted) palette.goldHighlight else palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        // Status Chips
        StatusBadgeRow(
            stats = foe.stats,
            onStatusClick = onStatusClick,
            modifier = Modifier.padding(top = 3.dp)
        )
    }

    if (showIntentDialog) {
        AlertDialog(
            onDismissRequest = { showIntentDialog = false },
            containerColor = palette.surfaceSlate,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = intentVisual.first),
                        contentDescription = null,
                        tint = intentVisual.second,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${context.getString(RunewardAssets.foeNameRes(foe.kind))} · ${context.getString(R.string.intent_dialog_title)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = intentVisual.second
                    )
                }
            },
            text = {
                Text(
                    text = intentDetailText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = { showIntentDialog = false }) {
                    Text(context.getString(R.string.action_close), color = palette.goldHighlight)
                }
            }
        )
    }
}
