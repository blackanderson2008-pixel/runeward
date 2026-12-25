package com.jchuang1977.runeward.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@Composable
fun RunTopHudBar(
    run: RunState,
    subtitle: String,
    onBackClick: () -> Unit,
    onDeckClick: () -> Unit,
    onRulesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRelicClick: (RelicId) -> Unit,
    onPotionClick: (Int, PotionId) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val actTitle = "${context.getString(R.string.act_label, run.act + 1)} · ${context.getString(RunewardAssets.actNameRes(run.act))}"
    val floorText = context.getString(R.string.floor_label, (run.floor + 1).coerceAtLeast(1), GameCatalog.FLOORS)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.surfaceSlate.copy(alpha = 0.92f),
        border = BorderStroke(0.8.dp, palette.gildedGold.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = context.getString(R.string.action_back),
                        tint = palette.goldHighlight
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = actTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$floorText · $subtitle",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Deck button (48dp height touch target)
                Surface(
                    onClick = onDeckClick,
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceRaised,
                    border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_deck),
                            contentDescription = null,
                            tint = palette.goldHighlight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = run.deck.size.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(2.dp))
                IconButton(onClick = onRulesClick, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = context.getString(R.string.action_rules),
                        tint = palette.goldHighlight
                    )
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = context.getString(R.string.action_settings),
                        tint = palette.textSecondary
                    )
                }
            }

            // Vitality, Gold & Relics Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_heart),
                        contentDescription = null,
                        tint = palette.hpGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${run.hp}/${run.maxHp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_coin),
                        contentDescription = null,
                        tint = palette.goldHighlight,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${run.gold}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldHighlight
                    )
                }

                // 3-Slot Potion Belt
                PotionBeltRow(
                    potions = run.potions,
                    onPotionClick = onPotionClick
                )

                if (run.relics.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        run.relics.forEach { relic ->
                            RelicMedalChip(
                                relic = relic,
                                onClick = { onRelicClick(relic) }
                            )
                        }
                    }
                }
            }
        }
    }
}
