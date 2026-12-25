package com.jchuang1977.runeward.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.FightState
import com.jchuang1977.runeward.ui.theme.RunewardTheme

enum class DeckPileTab {
    DECK,
    DRAW,
    DISCARD,
    EXHAUST
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckInspectorSheet(
    fullDeck: List<CardInstance>,
    fight: FightState?,
    initialTab: DeckPileTab,
    onDismiss: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var inspectedCard by remember { mutableStateOf<CardInstance?>(null) }

    val cardsToShow = remember(activeTab, fullDeck, fight) {
        when (activeTab) {
            DeckPileTab.DECK -> fullDeck.sortedBy { it.id }
            // Sort draw pile by id so players cannot peek upcoming random order
            DeckPileTab.DRAW -> fight?.drawPile?.sortedBy { it.id }.orEmpty()
            DeckPileTab.DISCARD -> fight?.discardPile.orEmpty()
            DeckPileTab.EXHAUST -> fight?.exhaustPile.orEmpty()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceSlate,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = if (fight != null) {
                    listOf(
                        DeckPileTab.DECK to "${context.getString(R.string.inspector_tab_deck)} (${fullDeck.size})",
                        DeckPileTab.DRAW to "${context.getString(R.string.inspector_tab_draw)} (${fight.drawPile.size})",
                        DeckPileTab.DISCARD to "${context.getString(R.string.inspector_tab_discard)} (${fight.discardPile.size})",
                        DeckPileTab.EXHAUST to "${context.getString(R.string.inspector_tab_exhaust)} (${fight.exhaustPile.size})"
                    )
                } else {
                    listOf(
                        DeckPileTab.DECK to "${context.getString(R.string.inspector_tab_deck)} (${fullDeck.size})"
                    )
                }
                tabs.forEach { (tab, label) ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.gildedGold.copy(alpha = 0.22f),
                            selectedLabelColor = palette.goldHighlight,
                            labelColor = palette.textSecondary
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == tab) palette.gildedGold else palette.outline
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cardsToShow.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = context.getString(R.string.inspector_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cardsToShow, key = { "${activeTab.name}_${it.uid}" }) { card ->
                        Box(contentAlignment = Alignment.Center) {
                            TarotCardView(
                                card = card,
                                size = TarotCardSize.COMPACT,
                                playable = true,
                                onClick = { inspectedCard = card }
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedCard?.let { card ->
        AlertDialog(
            onDismissRequest = { inspectedCard = null },
            containerColor = palette.surfaceSlate,
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TarotCardView(
                        card = card,
                        size = TarotCardSize.LARGE,
                        playable = true,
                        selected = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedCard = null }) {
                    Text(
                        text = context.getString(R.string.action_close),
                        color = palette.goldHighlight
                    )
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
