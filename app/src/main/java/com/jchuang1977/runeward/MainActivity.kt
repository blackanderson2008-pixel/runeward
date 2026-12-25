package com.jchuang1977.runeward

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.jchuang1977.runeward.data.AppSettings
import com.jchuang1977.runeward.data.AppThemeMode
import com.jchuang1977.runeward.ui.navigation.RunewardNavHost
import com.jchuang1977.runeward.ui.theme.RunewardAppTheme

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        (application as RunewardApplication).container.audioEngine.onForegroundChanged(true)
    }

    override fun onStop() {
        super.onStop()
        (application as RunewardApplication).container.audioEngine.onForegroundChanged(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as RunewardApplication).container

        setContent {
            val settings by container.settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = AppSettings())

            LaunchedEffect(settings.soundEnabled, settings.bgmEnabled, settings.hapticsEnabled) {
                container.audioEngine.soundEnabled = settings.soundEnabled
                container.audioEngine.bgmEnabled = settings.bgmEnabled
                container.audioEngine.hapticsEnabled = settings.hapticsEnabled
            }

            LaunchedEffect(settings.themeMode) {
                val isDark = settings.themeMode == AppThemeMode.OBSIDIAN_DARK
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            RunewardAppTheme(
                themeMode = settings.themeMode,
                language = settings.language,
                reducedMotion = settings.reducedMotion
            ) {
                val navController = rememberNavController()
                RunewardNavHost(
                    navController = navController,
                    container = container
                )
            }
        }
    }
}
