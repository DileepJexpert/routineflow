package com.merapanchang.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.merapanchang.app.data.City
import com.merapanchang.app.data.SettingsRepository
import com.merapanchang.app.panchang.PanchangCalculator
import com.merapanchang.app.panchang.PanchangDay
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

data class TodayUiState(val city: City, val panchang: PanchangDay)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(private val settings: SettingsRepository) : ViewModel() {

    private val dateTicker: Flow<LocalDate> = flow {
        while (true) {
            emit(LocalDate.now())
            delay(60_000)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<TodayUiState?> =
        combine(settings.city, dateTicker) { city, date -> city to date }
            .mapLatest { (city, date) ->
                withContext(Dispatchers.Default) {
                    TodayUiState(city, PanchangCalculator.calculate(date, city))
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    fun setCity(city: City) = settings.setCity(city)
}
