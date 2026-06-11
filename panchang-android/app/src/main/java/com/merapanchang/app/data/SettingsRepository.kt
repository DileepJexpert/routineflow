package com.merapanchang.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _city = MutableStateFlow(cityById(prefs.getString(KEY_CITY, null)))
    val city: StateFlow<City> = _city.asStateFlow()

    fun setCity(city: City) {
        prefs.edit().putString(KEY_CITY, city.id).apply()
        _city.value = city
    }

    private companion object {
        const val KEY_CITY = "city_id"
    }
}
