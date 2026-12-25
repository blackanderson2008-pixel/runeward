package com.jchuang1977.runeward.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.data.AppLanguage
import com.jchuang1977.runeward.data.AppSettings
import com.jchuang1977.runeward.data.AppThemeMode
import com.jchuang1977.runeward.ui.theme.RunewardTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsContent(
        settings = settings,
        onBack = onBack,
        onSelectLanguage = viewModel::setLanguage,
        onSelectTheme = viewModel::setThemeMode,
        onToggleSound = viewModel::setSoundEnabled,
        onToggleBgm = viewModel::setBgmEnabled,
        onToggleHaptics = viewModel::setHapticsEnabled,
        onToggleReducedMotion = viewModel::setReducedMotion,
        onClearAllData = viewModel::clearAllData
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    settings: AppSettings,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleBgm: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onClearAllData: () -> Unit
) {
    val palette = RunewardTheme.palette
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = palette.bgObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = context.getString(R.string.settings_title),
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Language Section
            SettingsCard(title = context.getString(R.string.settings_language)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppLanguage.SYSTEM to R.string.settings_lang_system,
                        AppLanguage.ZH_TW to R.string.settings_lang_zh,
                        AppLanguage.EN to R.string.settings_lang_en
                    ).forEach { (lang, labelRes) ->
                        val selected = settings.language == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(context.getString(labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.gildedGold.copy(alpha = 0.24f),
                                selectedLabelColor = palette.goldHighlight,
                                labelColor = palette.textSecondary
                            ),
                            border = BorderStroke(1.dp, if (selected) palette.gildedGold else palette.outline)
                        )
                    }
                }
            }

            // Visual Theme Section
            SettingsCard(title = context.getString(R.string.settings_theme)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppThemeMode.OBSIDIAN_DARK to R.string.settings_theme_dark,
                        AppThemeMode.PARCHMENT_LIGHT to R.string.settings_theme_light
                    ).forEach { (mode, labelRes) ->
                        val selected = settings.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTheme(mode) },
                            label = { Text(context.getString(labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.gildedGold.copy(alpha = 0.24f),
                                selectedLabelColor = palette.goldHighlight,
                                labelColor = palette.textSecondary
                            ),
                            border = BorderStroke(1.dp, if (selected) palette.gildedGold else palette.outline)
                        )
                    }
                }
            }

            // Audio & Comfort Section
            SettingsCard(title = context.getString(R.string.settings_audio_section)) {
                ToggleRow(
                    label = context.getString(R.string.settings_sound),
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound
                )
                ToggleRow(
                    label = context.getString(R.string.settings_bgm),
                    checked = settings.bgmEnabled,
                    onCheckedChange = onToggleBgm
                )
                ToggleRow(
                    label = context.getString(R.string.settings_haptics),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics
                )
                ToggleRow(
                    label = context.getString(R.string.settings_reduced_motion),
                    checked = settings.reducedMotion,
                    onCheckedChange = onToggleReducedMotion
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showClearDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.hpRed.copy(alpha = 0.75f))
            ) {
                Text(
                    text = context.getString(R.string.settings_clear_data),
                    color = palette.atkGlow
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = palette.surfaceSlate,
            titleContentColor = palette.atkGlow,
            textContentColor = palette.textSecondary,
            title = { Text(context.getString(R.string.settings_clear_data)) },
            text = { Text(context.getString(R.string.settings_clear_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    }
                ) {
                    Text(context.getString(R.string.action_confirm), color = palette.atkGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(context.getString(R.string.action_cancel), color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = RunewardTheme.palette
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceSlate,
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldHighlight
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = RunewardTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.bgObsidian,
                checkedTrackColor = palette.gildedGold
            )
        )
    }
}
