package com.jchuang1977.runeward.ui.screens.rules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.model.NodeKind
import com.jchuang1977.runeward.ui.assets.RunewardAssets
import com.jchuang1977.runeward.ui.assets.StatusKind
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    onBack: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current

    Scaffold(
        containerColor = palette.bgObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = context.getString(R.string.rules_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.goldHighlight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = context.getString(R.string.action_back),
                            tint = palette.goldHighlight
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.surfaceSlate
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Three-Act Climb
            RuleSectionCard(title = context.getString(R.string.rules_sec_climb_title)) {
                Text(
                    text = context.getString(R.string.rules_sec_climb_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary
                )
            }

            // 2. Combat & Controls
            RuleSectionCard(title = context.getString(R.string.rules_sec_combat_title)) {
                Text(
                    text = context.getString(R.string.rules_sec_combat_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary
                )
            }

            // 3. Status Effects
            RuleSectionCard(title = context.getString(R.string.rules_sec_status_title)) {
                val statuses = listOf(
                    StatusKind.BURN to palette.burnOrange,
                    StatusKind.WEAK to palette.weakLime,
                    StatusKind.EXPO to palette.expoMagenta,
                    StatusKind.MIGHT to palette.mightRed,
                    StatusKind.FORT to palette.fortAzure,
                    StatusKind.PYRE to palette.pyreGold
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    statuses.forEach { (kind, tint) ->
                        IconRuleRow(
                            iconRes = RunewardAssets.statusIcon(kind),
                            tint = tint,
                            title = context.getString(RunewardAssets.statusNameRes(kind)),
                            description = context.getString(RunewardAssets.statusDescRes(kind))
                        )
                    }
                }
            }

            // 4. Map Nodes
            RuleSectionCard(title = context.getString(R.string.rules_sec_nodes_title)) {
                val nodes = listOf(
                    Triple(NodeKind.FIGHT, palette.textPrimary, R.string.rules_node_fight_desc),
                    Triple(NodeKind.ELITE, palette.atkGlow, R.string.rules_node_elite_desc),
                    Triple(NodeKind.REST, palette.burnOrange, R.string.rules_node_rest_desc),
                    Triple(NodeKind.SHOP, palette.goldHighlight, R.string.rules_node_shop_desc),
                    Triple(NodeKind.CHEST, palette.powGlow, R.string.rules_node_chest_desc),
                    Triple(NodeKind.EVENT, palette.expoMagenta, R.string.rules_node_event_desc),
                    Triple(NodeKind.BOSS, palette.hpRed, R.string.rules_node_boss_desc)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    nodes.forEach { (kind, tint, descRes) ->
                        IconRuleRow(
                            iconRes = RunewardAssets.nodeIcon(kind),
                            tint = tint,
                            title = context.getString(RunewardAssets.nodeNameRes(kind)),
                            description = context.getString(descRes)
                        )
                    }
                }
            }

            // 5. Scoring Formula
            RuleSectionCard(title = context.getString(R.string.rules_sec_score_title)) {
                Text(
                    text = context.getString(R.string.rules_sec_score_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.goldHighlight
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RuleSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = RunewardTheme.palette
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceSlate,
        border = BorderStroke(1.dp, palette.gildedGold.copy(alpha = 0.40f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.goldHighlight
            )
            content()
        }
    }
}

@Composable
private fun IconRuleRow(
    iconRes: Int,
    tint: Color,
    title: String,
    description: String
) {
    val palette = RunewardTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = tint.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, tint.copy(alpha = 0.8f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = tint
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}
