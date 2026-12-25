package com.jchuang1977.runeward

import android.app.Application
import com.jchuang1977.runeward.audio.RunewardAudioEngine
import com.jchuang1977.runeward.data.DataStoreRunRepository
import com.jchuang1977.runeward.data.DataStoreSettingsRepository
import com.jchuang1977.runeward.data.RunRepository
import com.jchuang1977.runeward.data.SettingsRepository

class AppContainer(app: Application) {
    val runRepository: RunRepository = DataStoreRunRepository(app)
    val settingsRepository: SettingsRepository = DataStoreSettingsRepository(app)
    val audioEngine: RunewardAudioEngine = RunewardAudioEngine(app)
}

class RunewardApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
