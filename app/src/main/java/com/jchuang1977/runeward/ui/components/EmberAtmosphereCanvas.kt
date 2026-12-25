package com.jchuang1977.runeward.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ArcaneAtmosphereBackdrop(
    @DrawableRes backgroundRes: Int,
    emberTint: Color? = null,
    scrimAlpha: Float = 0.68f,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val particleColor = emberTint ?: palette.goldHighlight

    val phase = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "embers")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11000, easing = LinearEasing)
            ),
            label = "ember_phase"
        )
        p
    } else 0.35f

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (palette.isDark) {
                        Brush.verticalGradient(
                            0f to Color(0xFF0A0812).copy(alpha = scrimAlpha),
                            0.45f to Color(0xFF0C0A14).copy(alpha = scrimAlpha * 0.58f),
                            1f to Color(0xFF090710).copy(alpha = (scrimAlpha + 0.22f).coerceAtMost(0.92f))
                        )
                    } else {
                        Brush.verticalGradient(
                            0f to palette.bgObsidian.copy(alpha = 0.88f),
                            0.5f to palette.bgObsidian.copy(alpha = 0.78f),
                            1f to palette.bgObsidian.copy(alpha = 0.92f)
                        )
                    }
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = 18
            for (k in 0 until count) {
                val baseX = ((k * 0.173f) % 1f) * size.width
                val sway = sin(phase * 2f * PI + k * 0.9).toFloat() * 18f
                val speed = 1f + (k % 3) * 0.35f
                val progress = ((phase * speed + k * 0.137f) % 1f)
                val y = size.height * (1f - progress)
                val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * (if (palette.isDark) 0.48f else 0.28f)
                val radius = (1.6f + (k % 3) * 1.1f)
                drawCircle(
                    color = particleColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset((baseX + sway).coerceIn(0f, size.width), y)
                )
            }
        }
    }
}
