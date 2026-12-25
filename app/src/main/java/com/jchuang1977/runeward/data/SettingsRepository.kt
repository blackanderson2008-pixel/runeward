package com.jchuang1977.runeward.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "runeward_settings")

enum class AppLanguage {
    SYSTEM,
    ZH_TW,
    EN
}

enum class AppThemeMode {
    OBSIDIAN_DARK,
    PARCHMENT_LIGHT
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.OBSIDIAN_DARK,
    val soundEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false
)

interface SettingsRepository {
    val settingsFlow: Flow<AppSettings>
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setThemeMode(themeMode: AppThemeMode)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setBgmEnabled(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setReducedMotion(enabled: Boolean)
}

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    private val languageKey = stringPreferencesKey("app_language")
    private val themeKey = stringPreferencesKey("app_theme_mode")
    private val soundKey = booleanPreferencesKey("sound_enabled")
    private val bgmKey = booleanPreferencesKey("bgm_enabled")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val reducedMotionKey = booleanPreferencesKey("reduced_motion")

    override val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data
        .map { prefs ->
            AppSettings(
                language = prefs[languageKey]?.let {
                    runCatching { AppLanguage.valueOf(it) }.getOrNull()
                } ?: AppLanguage.SYSTEM,
                themeMode = prefs[themeKey]?.let {
                    runCatching { AppThemeMode.valueOf(it) }.getOrNull()
                } ?: AppThemeMode.OBSIDIAN_DARK,
                soundEnabled = prefs[soundKey] ?: true,
                bgmEnabled = prefs[bgmKey] ?: true,
                hapticsEnabled = prefs[hapticsKey] ?: true,
                reducedMotion = prefs[reducedMotionKey] ?: false
            )
        }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(AppSettings())
        }

    override suspend fun setLanguage(language: AppLanguage) = editPref { it[languageKey] = language.name }

    override suspend fun setThemeMode(themeMode: AppThemeMode) = editPref { it[themeKey] = themeMode.name }

    override suspend fun setSoundEnabled(enabled: Boolean) = editPref { it[soundKey] = enabled }

    override suspend fun setBgmEnabled(enabled: Boolean) = editPref { it[bgmKey] = enabled }

    override suspend fun setHapticsEnabled(enabled: Boolean) = editPref { it[hapticsKey] = enabled }

    override suspend fun setReducedMotion(enabled: Boolean) = editPref { it[reducedMotionKey] = enabled }

    private suspend fun editPref(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                context.settingsDataStore.edit(block)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // ignore
            }
        }
    }
}
