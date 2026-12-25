package com.jchuang1977.runeward.ui.components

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.FightState
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.theme.RunewardTheme

enum class TarotCardSize(val width: Dp, val height: Dp, val titleSp: Float, val bodySp: Float, val orbSize: Dp) {
    HAND(width = 104.dp, height = 152.dp, titleSp = 10.5f, bodySp = 9.5f, orbSize = 26.dp),
    COMPACT(width = 108.dp, height = 158.dp, titleSp = 11f, bodySp = 9.5f, orbSize = 26.dp),
    LARGE(width = 144.dp, height = 212.dp, titleSp = 13.5f, bodySp = 11.5f, orbSize = 32.dp)
}

@Composable
fun TarotCardView(
    card: CardInstance,
    size: TarotCardSize = TarotCardSize.HAND,
    playable: Boolean = true,
    selected: Boolean = false,
    fight: FightState? = null,
    targetIndex: Int? = null,
    relics: List<RelicId> = emptyList(),
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val context = LocalContext.current
    val def = RunewardEngine.effectiveCard(card)
    val cardName = context.getString(RunewardAssets.cardNameRes(card.id)) + if (card.upgraded) "+" else ""
    val effectLines = RunewardAssets.cardEffectLines(context, card, fight, targetIndex, relics)

    val (typeDeep, typeGlow) = when (def.type) {
        CardType.ATK -> palette.atkDeep to palette.atkGlow
        CardType.SKL -> palette.sklDeep to palette.sklGlow
        CardType.POW -> palette.powDeep to palette.powGlow
        CardType.CURSE -> Color(0xFF281230) to palette.expoMagenta
    }
    val rarityColor = when {
        def.type == CardType.CURSE -> palette.expoMagenta
        def.rare == 0 -> palette.rarityStarter
        def.rare == 1 -> palette.rarityUncommon
        else -> palette.rarityRare
    }
    val borderColor = when {
        def.type == CardType.CURSE -> palette.expoMagenta
        selected -> palette.goldHighlight
        card.upgraded -> palette.emeraldRune
        else -> palette.gildedGold
    }

    val pulseAlpha = if (!reducedMotion && (selected || (playable && fight != null))) {
        val transition = rememberInfiniteTransition(label = "card_pulse")
        val p by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_alpha"
        )
        p
    } else {
        0.35f
    }

    val cardShape = RoundedCornerShape(12.dp)
    val a11ySummary = buildString {
        append(cardName)
        append(", ")
        append(def.cost)
        append(" ")
        append(context.getString(RunewardAssets.cardTypeRes(def.type)))
        if (effectLines.isNotEmpty()) {
            append(". ")
            append(effectLines.joinToString(", ") { it.text })
        }
    }

    Box(
        modifier = modifier
            .width(size.width)
            .height(size.height)
            .alpha(if (playable) 1f else 0.54f)
            .semantics { contentDescription = a11ySummary }
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        // Card body with gilded shadow & filigree border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 5.dp, start = 5.dp)
                .shadow(
                    elevation = if (selected) 16.dp else 8.dp,
                    shape = cardShape,
                    ambientColor = if (selected) palette.goldHighlight else typeGlow,
                    spotColor = if (selected) palette.goldHighlight else typeGlow
                )
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            typeDeep,
                            Color(0xFF141020),
                            Color(0xFF0C0914)
                        )
                    )
                )
                .border(
                    BorderStroke(if (selected) 2.2.dp else 1.5.dp, borderColor),
                    shape = cardShape
                )
                .drawBehind {
                    // Inner filigree line + gilded corner chevrons
                    val inset = 4.dp.toPx()
                    drawRoundRect(
                        color = borderColor.copy(alpha = if (selected) 0.7f else 0.35f),
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - inset * 2, this.size.height - inset * 2),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    if (selected || (playable && fight != null)) {
                        drawRoundRect(
                            color = (if (card.upgraded) palette.emeraldRune else palette.gildedGold)
                                .copy(alpha = pulseAlpha * 0.22f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cardName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = size.titleSp.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = (size.titleSp + 2f).sp
                        ),
                        color = if (card.upgraded) palette.emeraldRune else Color(0xFFF9F2DE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Gothic Arch Artwork Window
                val archShape = RoundedCornerShape(
                    topStartPercent = 42,
                    topEndPercent = 42,
                    bottomStartPercent = 8,
                    bottomEndPercent = 8
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.08f)
                        .clip(archShape)
                        .border(1.dp, borderColor.copy(alpha = 0.72f), archShape)
                ) {
                    Image(
                        painter = painterResource(id = RunewardAssets.cardArt(card.id)),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle lower vignette blending art into divider
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.68f to Color.Transparent,
                                    1.0f to Color(0xBB0C0914)
                                )
                            )
                    )
                }

                // Type & Rarity Diamond Divider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(borderColor.copy(alpha = 0.45f))
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1A1429),
                        border = BorderStroke(0.8.dp, rarityColor.copy(alpha = 0.85f)),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.cardTypeIcon(def.type)),
                                contentDescription = null,
                                tint = typeGlow,
                                modifier = Modifier.size(9.dp)
                            )
                            Text(
                                text = context.getString(RunewardAssets.cardTypeRes(def.type)),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp),
                                color = rarityColor,
                                maxLines = 1
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(borderColor.copy(alpha = 0.45f))
                    )
                }

                // Effect Description Parchment Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.92f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xCC0D0A16))
                        .border(0.6.dp, borderColor.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val adaptiveBodySp = if (effectLines.size >= 3) (size.bodySp - 1.1f).coerceAtLeast(8f) else size.bodySp
                        effectLines.forEachIndexed { idx, line ->
                            val lineColor = when {
                                line.isBoosted -> palette.emeraldRune
                                line.isWeakened -> palette.atkGlow
                                else -> Color(0xFFEDE5D2)
                            }
                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = adaptiveBodySp.sp,
                                    lineHeight = (adaptiveBodySp + 2.0f).sp,
                                    fontWeight = if (idx == 0 || line.isBoosted || line.isWeakened) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = lineColor,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val keywordTags = buildList {
                            if (def.innate) add(context.getString(R.string.card_innate_tag))
                            if (def.retain) add(context.getString(R.string.card_retain_tag))
                            if (def.exhaust || def.type == CardType.POW) add(context.getString(R.string.card_exhaust_tag))
                        }
                        if (keywordTags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = keywordTags.joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = (size.bodySp - 1.5f).sp,
                                    lineHeight = (size.bodySp + 0.5f).sp
                                ),
                                color = palette.expoMagenta,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Top-Left Faceted Energy Orb
        val orbColors = when {
            def.unplayable -> listOf(Color(0xFF512466), Color(0xFF281036), Color(0xFF13061C))
            playable -> listOf(Color(0xFFFFF3B0), Color(0xFFD99A1E), Color(0xFF6B3E07))
            else -> listOf(Color(0xFF8C2836), Color(0xFF47111A), Color(0xFF21070C))
        }
        val orbBorder = when {
            def.unplayable -> palette.expoMagenta
            playable -> palette.goldHighlight
            else -> palette.atkGlow
        }
        Box(
            modifier = Modifier
                .size(size.orbSize)
                .align(Alignment.TopStart)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.radialGradient(colors = orbColors))
                .border(1.5.dp, orbBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (def.unplayable) "✕" else def.cost.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = (size.orbSize.value * 0.52f).sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = when {
                    def.unplayable -> palette.expoMagenta
                    playable -> Color(0xFF1A1004)
                    else -> Color(0xFFFCA5A5)
                }
            )
        }
    }
}
