package com.jchuang1977.runeward.ui.screens.run

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.EventId
import com.jchuang1977.runeward.domain.model.RunState
import com.jchuang1977.runeward.ui.theme.RunewardTheme

private data class EventOptionUi(
    val labelRes: Int,
    val accent: Color,
    val enabled: Boolean = true
)

@Composable
fun EventPhaseContent(
    run: RunState,
    onChooseOption: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val eventId = run.activeEvent ?: return
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    val (titleRes, descRes, options) = when (eventId) {
        EventId.BLOOD_ALTAR -> Triple(
            R.string.ev_blood_altar_title,
            R.string.ev_blood_altar_desc,
            listOf(
                EventOptionUi(R.string.ev_blood_altar_opt1, palette.atkGlow),
                EventOptionUi(R.string.ev_blood_altar_opt2, palette.emeraldRune, enabled = run.gold >= 50),
                EventOptionUi(R.string.ev_blood_altar_opt3, palette.textSecondary)
            )
        )
        EventId.CURSED_RELIQUARY -> Triple(
            R.string.ev_reliquary_title,
            R.string.ev_reliquary_desc,
            listOf(
                EventOptionUi(R.string.ev_reliquary_opt1, palette.expoMagenta),
                EventOptionUi(R.string.ev_reliquary_opt2, palette.goldHighlight)
            )
        )
        EventId.WANDERING_ALCHEMIST -> Triple(
            R.string.ev_alchemist_title,
            R.string.ev_alchemist_desc,
            listOf(
                EventOptionUi(R.string.ev_alchemist_opt1, palette.sklGlow, enabled = run.gold >= 40),
                EventOptionUi(R.string.ev_alchemist_opt2, palette.burnOrange),
                EventOptionUi(R.string.ev_alchemist_opt3, palette.textSecondary)
            )
        )
        EventId.ANCIENT_SPRING -> Triple(
            R.string.ev_spring_title,
            R.string.ev_spring_desc,
            listOf(
                EventOptionUi(R.string.ev_spring_opt1, palette.emeraldRune),
                EventOptionUi(R.string.ev_spring_opt2, palette.goldHighlight)
            )
        )
        EventId.EMBER_FORGE -> Triple(
            R.string.ev_forge_title,
            R.string.ev_forge_desc,
            listOf(
                EventOptionUi(R.string.ev_forge_opt1, palette.burnOrange),
                EventOptionUi(R.string.ev_forge_opt2, palette.emeraldRune)
            )
        )
        EventId.SUNKEN_VAULT -> Triple(
            R.string.ev_vault_title,
            R.string.ev_vault_desc,
            listOf(
                EventOptionUi(R.string.ev_vault_opt1, palette.atkGlow),
                EventOptionUi(R.string.ev_vault_opt2, palette.goldHighlight)
            )
        )
        EventId.VOID_MIRROR -> Triple(
            R.string.ev_mirror_title,
            R.string.ev_mirror_desc,
            listOf(
                EventOptionUi(R.string.ev_mirror_opt1, palette.expoMagenta),
                EventOptionUi(R.string.ev_mirror_opt2, palette.sklGlow)
            )
        )
        EventId.SHADOW_BARGAIN -> Triple(
            R.string.ev_shadow_title,
            R.string.ev_shadow_desc,
            listOf(
                EventOptionUi(R.string.ev_shadow_opt1, palette.atkGlow, enabled = run.maxHp > 26),
                EventOptionUi(R.string.ev_shadow_opt2, palette.emeraldRune)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Tarot Event Scroll Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceSlate.copy(alpha = 0.94f),
            border = BorderStroke(1.6.dp, palette.expoMagenta.copy(alpha = 0.80f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.expoMagenta.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, palette.expoMagenta),
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_node_event),
                            contentDescription = null,
                            tint = palette.expoMagenta,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Text(
                    text = context.getString(R.string.event_banner),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.expoMagenta
                )
                Text(
                    text = context.getString(titleRes),
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.goldHighlight,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = context.getString(descRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Interactive Decision Cards
        options.forEachIndexed { idx, opt ->
            Surface(
                onClick = { onChooseOption(idx) },
                enabled = opt.enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (opt.enabled) 1f else 0.45f),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceSlate.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, opt.accent.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = context.getString(opt.labelRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = opt.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
