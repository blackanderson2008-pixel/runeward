package com.jchuang1977.runeward.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.jchuang1977.runeward.data.AppLanguage
import com.jchuang1977.runeward.data.AppThemeMode
import java.util.Locale

val LocalRunewardPalette = staticCompositionLocalOf { ObsidianGrimoirePalette }
val LocalReducedMotion = staticCompositionLocalOf { false }

object RunewardTheme {
    val palette: RunewardPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalRunewardPalette.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

@Composable
fun RunewardAppTheme(
    themeMode: AppThemeMode = AppThemeMode.OBSIDIAN_DARK,
    language: AppLanguage = AppLanguage.SYSTEM,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = when (themeMode) {
        AppThemeMode.OBSIDIAN_DARK -> ObsidianGrimoirePalette
        AppThemeMode.PARCHMENT_LIGHT -> IlluminatedParchmentPalette
    }

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.gildedGold,
            onPrimary = Color(0xFF1B1406),
            primaryContainer = palette.surfaceRaised,
            onPrimaryContainer = palette.goldHighlight,
            secondary = palette.sklGlow,
            onSecondary = Color(0xFF061626),
            tertiary = palette.atkGlow,
            background = palette.bgObsidian,
            onBackground = palette.textPrimary,
            surface = palette.surfaceSlate,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.outline,
            error = palette.hpRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.gildedGold,
            onPrimary = Color.White,
            primaryContainer = palette.surfaceRaised,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.sklDeep,
            onSecondary = Color.White,
            tertiary = palette.atkDeep,
            background = palette.bgObsidian,
            onBackground = palette.textPrimary,
            surface = palette.surfaceSlate,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.outline,
            error = palette.hpRed,
            onError = Color.White
        )
    }

    val baseContext = LocalContext.current
    val localizedContext: Context = remember(baseContext, language) {
        when (language) {
            AppLanguage.SYSTEM -> baseContext
            AppLanguage.ZH_TW -> baseContext.createLocaleContext(Locale.TRADITIONAL_CHINESE)
            AppLanguage.EN -> baseContext.createLocaleContext(Locale.ENGLISH)
        }
    }

    CompositionLocalProvider(
        LocalRunewardPalette provides palette,
        LocalReducedMotion provides reducedMotion,
        LocalContext provides localizedContext
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RunewardTypography,
            shapes = RunewardShapes,
            content = content
        )
    }
}

private fun Context.createLocaleContext(locale: Locale): Context {
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    return createConfigurationContext(config)
}
