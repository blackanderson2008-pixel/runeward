package com.jchuang1977.runeward.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.catalog.GameCatalog
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@Composable
fun potionTint(potion: PotionId): Color {
    val palette = RunewardTheme.palette
    return when (potion) {
        PotionId.FIRE -> palette.burnOrange
        PotionId.BLOCK -> palette.sklGlow
        PotionId.MIGHT -> palette.atkGlow
        PotionId.SWIFT -> palette.goldHighlight
        PotionId.VITAL -> palette.emeraldRune
    }
}

@Composable
fun PotionBeltRow(
    potions: List<PotionId>,
    onPotionClick: (index: Int, potion: PotionId) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (slot in 0 until GameCatalog.MAX_POTIONS) {
            val potion = potions.getOrNull(slot)
            if (potion != null) {
                val tint = potionTint(potion)
                val name = context.getString(RunewardAssets.potionNameRes(potion))
                Surface(
                    onClick = { onPotionClick(slot, potion) },
                    shape = CircleShape,
                    color = tint.copy(alpha = 0.20f),
                    border = BorderStroke(1.3.dp, tint),
                    modifier = Modifier
                        .size(32.dp)
                        .semantics { contentDescription = name }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = RunewardAssets.potionIcon(potion)),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceRaised.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.size(28.dp)
                ) {}
            }
        }
    }
}

@Composable
fun PotionActionDialog(
    potion: PotionId,
    inCombat: Boolean,
    onUse: () -> Unit,
    onDiscard: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val tint = potionTint(potion)
    val canUse = inCombat || potion == PotionId.VITAL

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
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = RunewardAssets.potionIcon(potion)),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = context.getString(RunewardAssets.potionNameRes(potion)),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = buildString {
                    append(context.getString(RunewardAssets.potionDescRes(potion)))
                    if (!canUse) {
                        append("\n\n")
                        append(context.getString(R.string.potion_combat_only))
                    }
                },
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            TextButton(
                onClick = onUse,
                enabled = canUse
            ) {
                Text(
                    text = context.getString(R.string.potion_use),
                    color = if (canUse) tint else palette.textMuted
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDiscard) {
                    Text(
                        text = context.getString(R.string.potion_discard),
                        color = palette.atkGlow
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = context.getString(R.string.action_cancel),
                        color = palette.textSecondary
                    )
                }
            }
        }
    )
}
