package com.merapanchang.app

import android.app.Application
import com.merapanchang.app.data.SettingsRepository

class PanchangApp : Application() {

    val settings: SettingsRepository by lazy { SettingsRepository(this) }
}
