package com.merapanchang.app.ui.festivals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.merapanchang.app.data.City
import com.merapanchang.app.data.SettingsRepository
import com.merapanchang.app.panchang.FestivalCalculator
import com.merapanchang.app.panchang.FestivalOccurrence
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

data class FestivalsUiState(
    val city: City,
    val today: LocalDate,
    val festivals: List<FestivalOccurrence>
)

@OptIn(ExperimentalCoroutinesApi::class)
class FestivalsViewModel(settings: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<FestivalsUiState?> = settings.city
        .mapLatest { city ->
            withContext(Dispatchers.Default) {
                val today = LocalDate.now()
                FestivalsUiState(
                    city = city,
                    today = today,
                    // Start the scan a day early so a festival happening today
                    // still shows.
                    festivals = FestivalCalculator.upcoming(today.minusDays(1), city)
                        .filter { it.date >= today }
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
}
