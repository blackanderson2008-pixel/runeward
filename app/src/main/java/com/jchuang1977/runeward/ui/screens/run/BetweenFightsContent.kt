package com.jchuang1977.runeward.ui.screens.run

import android.content.Intent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunPhase
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.components.TarotCardSize
import com.jchuang1977.runeward.ui.components.TarotCardView
import com.jchuang1977.runeward.ui.components.potionTint
import com.jchuang1977.runeward.ui.theme.RunewardTheme
import kotlin.math.ceil
import kotlin.math.min

@Composable
fun RewardPhaseContent(
    run: RunState,
    onTakeCard: (String?) -> Unit,
    onClaimPotion: () -> Unit,
    onChooseBossRelic: (RelicId) -> Unit,
    modifier: Modifier = Modifier
) {
    val offer = run.offer ?: return
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = context.getString(R.string.reward_title),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.goldHighlight
        )

        // Gold Loot Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceSlate.copy(alpha = 0.92f),
            border = BorderStroke(1.2.dp, palette.gildedGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_coin),
                    contentDescription = null,
                    tint = palette.goldHighlight,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = context.getString(R.string.reward_gold_banner, offer.gold),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.goldHighlight
                )
            }
        }

        // Boss Relic 3-Choice Selection
        if (offer.bossRelicChoices.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = palette.powDeep.copy(alpha = 0.55f),
                border = BorderStroke(1.5.dp, palette.goldHighlight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = context.getString(R.string.boss_relic_pick_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldHighlight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = context.getString(R.string.boss_relic_pick_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    offer.bossRelicChoices.forEach { relic ->
                        Surface(
                            onClick = { onChooseBossRelic(relic) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceSlate.copy(alpha = 0.94f),
                            border = BorderStroke(1.3.dp, palette.gildedGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.powDeep,
                                    border = BorderStroke(1.4.dp, palette.goldHighlight),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = RunewardAssets.relicIcon(relic)),
                                            contentDescription = null,
                                            tint = palette.goldHighlight,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = context.getString(RunewardAssets.relicNameRes(relic)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldHighlight
                                    )
                                    Text(
                                        text = context.getString(RunewardAssets.relicDescRes(relic)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Relic Reward Banner
        offer.relic?.let { relic ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, palette.goldHighlight)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.powDeep,
                        border = BorderStroke(1.5.dp, palette.goldHighlight),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.relicIcon(relic)),
                                contentDescription = null,
                                tint = palette.goldHighlight,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = context.getString(RunewardAssets.relicNameRes(relic)),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldHighlight
                        )
                        Text(
                            text = context.getString(RunewardAssets.relicDescRes(relic)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // Potion Drop Banner
        offer.potion?.let { potion ->
            val tint = potionTint(potion)
            val beltHasSpace = run.potions.size < GameCatalog.MAX_POTIONS
            Surface(
                onClick = onClaimPotion,
                enabled = beltHasSpace,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (beltHasSpace) 1f else 0.55f),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, tint)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = tint.copy(alpha = 0.18f),
                        border = BorderStroke(1.3.dp, tint),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.potionIcon(potion)),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = context.getString(RunewardAssets.potionNameRes(potion)),
                            style = MaterialTheme.typography.titleMedium,
                            color = tint
                        )
                        Text(
                            text = context.getString(RunewardAssets.potionDescRes(potion)),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = context.getString(if (beltHasSpace) R.string.potion_claim else R.string.potion_belt_full),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (beltHasSpace) tint else palette.textMuted
                    )
                }
            }
        }

        if (offer.cards.isNotEmpty()) {
            Text(
                text = context.getString(R.string.reward_pick_card),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                offer.cards.forEachIndexed { idx, cardId ->
                    TarotCardView(
                        card = CardInstance(uid = 9000L + idx, id = cardId),
                        size = TarotCardSize.LARGE,
                        playable = true,
                        onClick = { onTakeCard(cardId) }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = context.getString(R.string.reward_chest_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f, fill = true))

        OutlinedButton(
            onClick = { onTakeCard(null) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, palette.gildedGold)
        ) {
            Text(
                text = context.getString(if (offer.cards.isNotEmpty()) R.string.action_skip else R.string.action_take),
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldHighlight
            )
        }
    }
}

@Composable
fun RestPhaseContent(
    run: RunState,
    onHeal: () -> Unit,
    onUpgrade: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val reducedMotion = RunewardTheme.reducedMotion
    val context = LocalContext.current
    var pickingUpgrade by remember { mutableStateOf(false) }
    var confirmUpgradeIdx by remember { mutableStateOf<Int?>(null) }

    val canUpgradeAny = run.deck.any { !it.upgraded }
    val healAmount = min(run.maxHp - run.hp, ceil(run.maxHp * 0.3).toInt())

    if (pickingUpgrade) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = context.getString(R.string.rest_choose_upgrade),
                style = MaterialTheme.typography.headlineMedium,
                color = palette.emeraldRune,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 108.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(run.deck, key = { _, c -> c.uid }) { idx, card ->
                    Box(contentAlignment = Alignment.Center) {
                        TarotCardView(
                            card = card,
                            size = TarotCardSize.COMPACT,
                            playable = !card.upgraded,
                            onClick = if (!card.upgraded) ({ confirmUpgradeIdx = idx }) else null
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = { pickingUpgrade = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(context.getString(R.string.action_back), color = palette.textPrimary)
            }
        }

        // Side-by-side Before → After+ Upgrade Confirmation Dialog
        confirmUpgradeIdx?.let { idx ->
            val card = run.deck[idx]
            AlertDialog(
                onDismissRequest = { confirmUpgradeIdx = null },
                containerColor = palette.surfaceSlate,
                title = {
                    Text(
                        text = context.getString(R.string.card_upgraded_preview),
                        color = palette.emeraldRune,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TarotCardView(card = card, size = TarotCardSize.COMPACT)
                        Text("→", style = MaterialTheme.typography.headlineMedium, color = palette.emeraldRune)
                        TarotCardView(card = card.copy(upgraded = true), size = TarotCardSize.COMPACT, selected = true)
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            confirmUpgradeIdx = null
                            pickingUpgrade = false
                            onUpgrade(idx)
                        }
                    ) {
                        Text(context.getString(R.string.action_confirm), color = palette.emeraldRune)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmUpgradeIdx = null }) {
                        Text(context.getString(R.string.action_cancel), color = palette.textSecondary)
                    }
                }
            )
        }
        return
    }

    val flameScale = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "campfire")
        val v by inf.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "flame"
        )
        v
    } else 1f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = context.getString(R.string.rest_title),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.goldHighlight
        )
        Text(
            text = context.getString(R.string.rest_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        // Glowing Campfire Graphic
        Box(
            modifier = Modifier.size(164.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.burnOrange.copy(alpha = 0.55f),
                            palette.powGlow.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension * 0.48f * flameScale,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = palette.burnOrange,
                modifier = Modifier.size((74 * flameScale).dp)
            )
        }

        // Option 1: Heal
        val canHeal = RunewardEngine.canRestHeal(run)
        RestChoiceCard(
            title = context.getString(R.string.rest_heal_title),
            subtitle = if (canHeal) {
                context.getString(R.string.rest_heal_desc, healAmount)
            } else {
                context.getString(R.string.rest_heal_blocked)
            },
            accent = if (canHeal) palette.hpGreen else palette.textMuted,
            enabled = canHeal,
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_heart),
                    contentDescription = null,
                    tint = if (canHeal) palette.hpGreen else palette.textMuted,
                    modifier = Modifier.size(28.dp)
                )
            },
            onClick = onHeal
        )

        // Option 2: Upgrade
        RestChoiceCard(
            title = context.getString(R.string.rest_upgrade_title),
            subtitle = context.getString(
                if (canUpgradeAny) R.string.rest_upgrade_desc else R.string.rest_all_upgraded
            ),
            accent = palette.emeraldRune,
            enabled = canUpgradeAny,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = null,
                    tint = palette.emeraldRune,
                    modifier = Modifier.size(28.dp)
                )
            },
            onClick = { pickingUpgrade = true }
        )
    }
}

@Composable
private fun RestChoiceCard(
    title: String,
    subtitle: String,
    accent: Color,
    enabled: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val palette = RunewardTheme.palette
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f),
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceSlate.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { icon() }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = accent)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }
    }
}

@Composable
fun ShopPhaseContent(
    run: RunState,
    onBuyCard: (Int) -> Unit,
    onBuyRelic: () -> Unit,
    onBuyPotion: () -> Unit,
    onRemoveCard: (Int) -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shop = run.shop ?: return
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    var pickingRemove by remember { mutableStateOf(false) }

    if (pickingRemove) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = context.getString(R.string.shop_choose_remove),
                style = MaterialTheme.typography.headlineMedium,
                color = palette.atkGlow,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 108.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(run.deck, key = { _, c -> c.uid }) { idx, card ->
                    Box(contentAlignment = Alignment.Center) {
                        TarotCardView(
                            card = card,
                            size = TarotCardSize.COMPACT,
                            onClick = {
                                pickingRemove = false
                                onRemoveCard(idx)
                            }
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = { pickingRemove = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(context.getString(R.string.action_back), color = palette.textPrimary)
            }
        }
        return
    }

    val relicPrice = GameCatalog.relicPrice(run.ascension)
    val potionPrice = GameCatalog.potionPrice(run.ascension)
    val removePrice = GameCatalog.removePrice(run.ascension)

    val canRemove = !shop.removed &&
        run.gold >= removePrice &&
        run.deck.size > GameCatalog.MIN_DECK_SIZE_FOR_REMOVE

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = context.getString(R.string.shop_title),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.goldHighlight,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Cards for sale
        Text(
            text = context.getString(R.string.shop_cards_section),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            shop.cards.forEachIndexed { idx, cardId ->
                val price = GameCatalog.cardPrice(cardId, run.ascension)
                val affordable = run.gold >= price
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TarotCardView(
                        card = CardInstance(uid = 8000L + idx, id = cardId),
                        size = TarotCardSize.LARGE,
                        playable = affordable,
                        onClick = if (affordable) ({ onBuyCard(idx) }) else null
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceSlate,
                        border = BorderStroke(1.dp, if (affordable) palette.goldHighlight else palette.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_coin),
                                contentDescription = null,
                                tint = if (affordable) palette.goldHighlight else palette.textMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = context.getString(R.string.shop_gold_price, price),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (affordable) palette.goldHighlight else palette.textMuted
                            )
                        }
                    }
                }
            }
        }

        // Relic Curio
        shop.relic?.let { relic ->
            val canBuyRelic = run.gold >= relicPrice
            Text(
                text = context.getString(R.string.shop_relic_section),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary
            )
            Surface(
                onClick = onBuyRelic,
                enabled = canBuyRelic,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (canBuyRelic) 1f else 0.5f),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, if (canBuyRelic) palette.goldHighlight else palette.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceRaised,
                        border = BorderStroke(1.4.dp, palette.gildedGold),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.relicIcon(relic)),
                                contentDescription = null,
                                tint = palette.goldHighlight,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = context.getString(RunewardAssets.relicNameRes(relic)),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldHighlight
                        )
                        Text(
                            text = context.getString(RunewardAssets.relicDescRes(relic)),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = context.getString(R.string.shop_gold_price, relicPrice),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldHighlight
                    )
                }
            }
        }

        // Alchemical Potion Curio
        shop.potion?.let { potion ->
            val tint = potionTint(potion)
            val beltHasSpace = run.potions.size < GameCatalog.MAX_POTIONS
            val canBuyPotion = beltHasSpace && run.gold >= potionPrice
            Text(
                text = context.getString(R.string.shop_potion_section),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary
            )
            Surface(
                onClick = onBuyPotion,
                enabled = canBuyPotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (canBuyPotion) 1f else 0.5f),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.92f),
                border = BorderStroke(1.3.dp, if (canBuyPotion) tint else palette.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = tint.copy(alpha = 0.18f),
                        border = BorderStroke(1.3.dp, tint),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = RunewardAssets.potionIcon(potion)),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = context.getString(RunewardAssets.potionNameRes(potion)),
                            style = MaterialTheme.typography.titleMedium,
                            color = tint
                        )
                        Text(
                            text = if (beltHasSpace) {
                                context.getString(RunewardAssets.potionDescRes(potion))
                            } else {
                                context.getString(R.string.potion_belt_full)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = context.getString(R.string.shop_gold_price, potionPrice),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldHighlight
                    )
                }
            }
        }

        // Purge Card Service
        Surface(
            onClick = { pickingRemove = true },
            enabled = canRemove,
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (canRemove) 1f else 0.48f),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceSlate.copy(alpha = 0.92f),
            border = BorderStroke(1.2.dp, if (canRemove) palette.atkGlow else palette.outline)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = palette.atkGlow,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = context.getString(R.string.shop_remove_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.atkGlow
                    )
                    Text(
                        text = when {
                            shop.removed -> context.getString(R.string.shop_remove_done)
                            run.deck.size <= GameCatalog.MIN_DECK_SIZE_FOR_REMOVE -> context.getString(R.string.shop_remove_min)
                            else -> context.getString(R.string.shop_remove_desc, removePrice)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = onLeave,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, palette.gildedGold)
        ) {
            Text(
                text = context.getString(R.string.action_leave),
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldHighlight
            )
        }
    }
}

@Composable
fun ResultPhaseContent(
    run: RunState,
    finalScore: Int,
    isNewBest: Boolean,
    onContinueEndless: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnTitle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val won = run.phase == RunPhase.WON
    val accent = if (won) palette.goldHighlight else palette.atkGlow

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = palette.surfaceSlate.copy(alpha = 0.95f),
            border = BorderStroke(2.dp, accent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = painterResource(id = if (won) R.drawable.ic_node_boss else R.drawable.ic_node_elite),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(54.dp)
                )

                Text(
                    text = context.getString(if (won) R.string.result_won_title else R.string.result_lost_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = accent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (won) {
                        context.getString(R.string.result_won_subtitle)
                    } else {
                        context.getString(R.string.result_lost_subtitle, run.act + 1)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceRaised,
                    border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = context.getString(R.string.result_score_total),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary
                        )
                        Text(
                            text = "$finalScore",
                            style = MaterialTheme.typography.displayLarge,
                            color = palette.goldHighlight
                        )
                        if (isNewBest) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.emeraldRune.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, palette.emeraldRune)
                            ) {
                                Text(
                                    text = context.getString(R.string.result_new_best),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.emeraldRune,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = context.getString(R.string.result_kills, run.kills),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Text(
                                text = context.getString(R.string.result_gold, run.gold),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.goldHighlight
                            )
                        }
                    }
                }

                if (won) {
                    Button(
                        onClick = onContinueEndless,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.expoMagenta,
                            contentColor = Color(0xFF1A081E)
                        )
                    ) {
                        Text(
                            text = context.getString(R.string.endless_cta),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gildedGold,
                        contentColor = Color(0xFF1A1205)
                    )
                ) {
                    Text(
                        text = context.getString(R.string.action_play_again),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = if (won) {
                                context.getString(R.string.result_share_won, finalScore)
                            } else {
                                context.getString(R.string.result_share_lost, run.act + 1, finalScore)
                            }
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(share, null))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(context.getString(R.string.action_share_result))
                    }

                    OutlinedButton(
                        onClick = onReturnTitle,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(context.getString(R.string.action_return_title))
                    }
                }
            }
        }
    }
}
