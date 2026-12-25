package com.jchuang1977.runeward.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TargetingArcOverlay(
    start: Offset,
    end: Offset,
    isLockedOnTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val arcColor = if (isLockedOnTarget) palette.goldHighlight else palette.atkGlow

    Canvas(modifier = modifier.fillMaxSize()) {
        val control = Offset(
            x = (start.x + end.x) / 2f,
            y = minOf(start.y, end.y) - 140f
        )
        val path = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }

        // Outer soft glow
        drawPath(
            path = path,
            color = arcColor.copy(alpha = 0.30f),
            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
        )
        // Dashed golden beam
        drawPath(
            path = path,
            color = arcColor,
            style = Stroke(
                width = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
            )
        )

        // Reticle circle & arrowhead at end
        val angle = atan2(end.y - control.y, end.x - control.x)
        val headLen = 18.dp.toPx()
        val p1 = Offset(
            end.x - headLen * cos(angle - 0.52f),
            end.y - headLen * sin(angle - 0.52f)
        )
        val p2 = Offset(
            end.x - headLen * cos(angle + 0.52f),
            end.y - headLen * sin(angle + 0.52f)
        )
        val arrow = Path().apply {
            moveTo(end.x, end.y)
            lineTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            close()
        }
        drawPath(arrow, color = arcColor)

        drawCircle(
            color = arcColor.copy(alpha = if (isLockedOnTarget) 0.85f else 0.45f),
            radius = if (isLockedOnTarget) 24.dp.toPx() else 14.dp.toPx(),
            center = end,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
