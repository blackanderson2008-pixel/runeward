package com.jchuang1977.runeward.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.RelicId
import com.jchuang1977.runeward.domain.model.StatBlock
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.assets.StatusKind
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBadgeRow(
    stats: StatBlock,
    onStatusClick: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val items = buildList {
        if (stats.burn > 0) add(Triple(StatusKind.BURN, stats.burn, palette.burnOrange))
        if (stats.weak > 0) add(Triple(StatusKind.WEAK, stats.weak, palette.weakLime))
        if (stats.expo > 0) add(Triple(StatusKind.EXPO, stats.expo, palette.expoMagenta))
        if (stats.might > 0) add(Triple(StatusKind.MIGHT, stats.might, palette.mightRed))
        if (stats.fort > 0) add(Triple(StatusKind.FORT, stats.fort, palette.fortAzure))
        if (stats.pyre > 0) add(Triple(StatusKind.PYRE, stats.pyre, palette.pyreGold))
    }
    if (items.isEmpty()) return

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { (kind, count, color) ->
            val label = context.getString(RunewardAssets.statusNameRes(kind))
            Surface(
                onClick = { onStatusClick(kind) },
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.85f)),
                modifier = Modifier.semantics { contentDescription = "$label $count" }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        painter = painterResource(id = RunewardAssets.statusIcon(kind)),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun RelicMedalChip(
    relic: RelicId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val isCrown = relic == RelicId.CROWN
    val accent = if (isCrown) palette.goldHighlight else palette.gildedGold
    val name = context.getString(RunewardAssets.relicNameRes(relic))

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isCrown) palette.powDeep else palette.surfaceRaised,
        border = BorderStroke(1.2.dp, accent),
        modifier = modifier
            .size(32.dp)
            .semantics { contentDescription = name }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = RunewardAssets.relicIcon(relic)),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun RelicInfoDialog(
    relic: RelicId,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceSlate,
        titleContentColor = palette.goldHighlight,
        textContentColor = palette.textPrimary,
        icon = {
            Surface(
                shape = CircleShape,
                color = palette.surfaceRaised,
                border = BorderStroke(1.5.dp, palette.gildedGold),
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
        },
        title = {
            Text(
                text = context.getString(RunewardAssets.relicNameRes(relic)),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = context.getString(RunewardAssets.relicDescRes(relic)),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = context.getString(R.string.action_close),
                    color = palette.goldHighlight
                )
            }
        }
    )
}

@Composable
fun StatusInfoDialog(
    status: StatusKind,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val tint = when (status) {
        StatusKind.BURN -> palette.burnOrange
        StatusKind.WEAK -> palette.weakLime
        StatusKind.EXPO -> palette.expoMagenta
        StatusKind.MIGHT -> palette.mightRed
        StatusKind.FORT -> palette.fortAzure
        StatusKind.PYRE -> palette.pyreGold
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceSlate,
        titleContentColor = tint,
        textContentColor = palette.textPrimary,
        icon = {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, tint),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = RunewardAssets.statusIcon(status)),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = context.getString(RunewardAssets.statusNameRes(status)),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = context.getString(RunewardAssets.statusDescRes(status)),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = context.getString(R.string.action_close),
                    color = palette.goldHighlight
                )
            }
        }
    )
}
