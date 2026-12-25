package com.jchuang1977.runeward.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CombatVfxKind {
    SLASH,
    FIRE,
    SHIELD,
    HEAL,
    POWER
}

data class CombatVfxTrigger(
    val nonce: Int,
    val kind: CombatVfxKind,
    val targetIndices: List<Int>
)

@Composable
fun CombatVfxOverlay(
    trigger: CombatVfxTrigger?,
    foeCenters: Map<Int, Offset>,
    rootTopLeft: Offset,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    if (trigger == null || reducedMotion) return

    val progress = remember(trigger.nonce) { Animatable(0f) }
    LaunchedEffect(trigger.nonce) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - p).coerceIn(0f, 1f)
        val playerCenter = Offset(size.width * 0.45f, size.height * 0.56f)
        val targets = trigger.targetIndices.mapNotNull { idx ->
            foeCenters[idx]?.let { it - rootTopLeft }
        }.ifEmpty { listOf(Offset(size.width * 0.5f, size.height * 0.28f)) }

        when (trigger.kind) {
            CombatVfxKind.SLASH -> {
                targets.forEach { tgt ->
                    // Projectile arc from hand to target during first half
                    if (p < 0.55f) {
                        val t = (p / 0.55f).coerceIn(0f, 1f)
                        val start = Offset(size.width * 0.5f, size.height * 0.78f)
                        val cur = Offset(
                            start.x + (tgt.x - start.x) * t,
                            start.y + (tgt.y - start.y) * t
                        )
                        drawLine(
                            color = palette.atkGlow.copy(alpha = alpha * 0.75f),
                            start = Offset(
                                start.x + (tgt.x - start.x) * (t - 0.25f).coerceAtLeast(0f),
                                start.y + (tgt.y - start.y) * (t - 0.25f).coerceAtLeast(0f)
                            ),
                            end = cur,
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    // Diagonal crimson-gold slash across target
                    val slashSpan = 56.dp.toPx() * (0.4f + 0.8f * p)
                    drawLine(
                        color = palette.atkGlow.copy(alpha = alpha * 0.9f),
                        start = Offset(tgt.x - slashSpan, tgt.y + slashSpan * 0.75f),
                        end = Offset(tgt.x + slashSpan, tgt.y - slashSpan * 0.75f),
                        strokeWidth = (10f * (1f - p * 0.5f)).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = palette.goldHighlight.copy(alpha = alpha),
                        start = Offset(tgt.x - slashSpan * 0.85f, tgt.y + slashSpan * 0.65f),
                        end = Offset(tgt.x + slashSpan * 0.85f, tgt.y - slashSpan * 0.65f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Radial spark burst
                    for (k in 0 until 8) {
                        val ang = k * (PI / 4.0) + 0.3
                        val dist = (24.dp.toPx() + 54.dp.toPx() * p)
                        drawCircle(
                            color = palette.goldHighlight.copy(alpha = alpha),
                            radius = (4.dp.toPx() * (1f - p * 0.5f)),
                            center = Offset(
                                tgt.x + cos(ang).toFloat() * dist,
                                tgt.y + sin(ang).toFloat() * dist
                            )
                        )
                    }
                }
            }

            CombatVfxKind.FIRE -> {
                targets.forEach { tgt ->
                    val r = 24.dp.toPx() + 64.dp.toPx() * p
                    drawCircle(
                        color = palette.burnOrange.copy(alpha = alpha * 0.35f),
                        radius = r,
                        center = tgt
                    )
                    drawCircle(
                        color = palette.powGlow.copy(alpha = alpha * 0.85f),
                        radius = r * 0.78f,
                        center = tgt,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    for (k in 0 until 10) {
                        val ang = k * (PI / 5.0) + p * 1.4
                        val dist = 16.dp.toPx() + 58.dp.toPx() * p
                        drawCircle(
                            color = if (k % 2 == 0) palette.burnOrange.copy(alpha = alpha) else palette.goldHighlight.copy(alpha = alpha),
                            radius = 4.5.dp.toPx() * (1f - p * 0.4f),
                            center = Offset(
                                tgt.x + cos(ang).toFloat() * dist,
                                tgt.y + sin(ang).toFloat() * dist - 20.dp.toPx() * p
                            )
                        )
                    }
                }
            }

            CombatVfxKind.SHIELD -> {
                val r = 28.dp.toPx() + 72.dp.toPx() * p
                drawCircle(
                    color = palette.sklGlow.copy(alpha = alpha * 0.25f),
                    radius = r,
                    center = playerCenter
                )
                drawCircle(
                    color = palette.sklGlow.copy(alpha = alpha * 0.9f),
                    radius = r,
                    center = playerCenter,
                    style = Stroke(width = 4.dp.toPx())
                )
                drawCircle(
                    color = palette.goldHighlight.copy(alpha = alpha * 0.75f),
                    radius = r * 0.72f,
                    center = playerCenter,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            CombatVfxKind.HEAL -> {
                val r = 24.dp.toPx() + 62.dp.toPx() * p
                drawCircle(
                    color = palette.emeraldRune.copy(alpha = alpha * 0.30f),
                    radius = r,
                    center = playerCenter
                )
                drawCircle(
                    color = palette.emeraldRune.copy(alpha = alpha * 0.95f),
                    radius = r,
                    center = playerCenter,
                    style = Stroke(width = 3.5.dp.toPx())
                )
                for (k in 0 until 6) {
                    val x = playerCenter.x + (k - 2.5f) * 22.dp.toPx()
                    val y = playerCenter.y - 48.dp.toPx() * p - (k % 2) * 14.dp.toPx()
                    drawCircle(
                        color = palette.emeraldRune.copy(alpha = alpha),
                        radius = 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }

            CombatVfxKind.POWER -> {
                val center = Offset(size.width * 0.5f, size.height * 0.42f)
                val r = 36.dp.toPx() + 110.dp.toPx() * p
                drawCircle(
                    color = palette.goldHighlight.copy(alpha = alpha * 0.28f),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = palette.gildedGold.copy(alpha = alpha * 0.95f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )
                // Gilded 4-point arcane star burst
                val star = Path().apply {
                    for (i in 0 until 8) {
                        val ang = i * (PI / 4.0) - PI / 2.0 + p * 0.6
                        val rad = if (i % 2 == 0) r * 0.95f else r * 0.32f
                        val pt = Offset(center.x + cos(ang).toFloat() * rad, center.y + sin(ang).toFloat() * rad)
                        if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(star, color = palette.goldHighlight.copy(alpha = alpha * 0.7f), style = Stroke(width = 2.5.dp.toPx()))
            }
        }
    }
}
