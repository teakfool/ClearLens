package com.clearlens.app

import android.app.Application
import com.clearlens.app.data.LensSettingsRepository

class ClearLensApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LensSettingsRepository.initialize(this)
    }
}
