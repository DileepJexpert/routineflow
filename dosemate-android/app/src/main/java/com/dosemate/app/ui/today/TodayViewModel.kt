package com.dosemate.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dosemate.app.data.MedRepository
import com.dosemate.app.domain.AdherenceCalculator
import com.dosemate.app.domain.AdherenceSummary
import com.dosemate.app.domain.DoseInstance
import com.dosemate.app.domain.DosePlanner
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val date: LocalDate,
    val doses: List<DoseInstance>,
    val adherence: AdherenceSummary,
    val hasMeds: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(private val repository: MedRepository) : ViewModel() {

    // Re-resolves "today" so the screen rolls over at midnight without a restart.
    private val dateTicker: Flow<LocalDate> = flow {
        while (true) {
            emit(LocalDate.now())
            delay(30_000)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<TodayUiState?> = dateTicker.flatMapLatest { date ->
        val epochDay = date.toEpochDay()
        combine(
            repository.observeMedsWithTimes(),
            repository.observeLogsForDay(epochDay),
            repository.observeLogsSince(epochDay - 6)
        ) { meds, todayLogs, weekLogs ->
            val now = LocalTime.now()
            TodayUiState(
                date = date,
                doses = DosePlanner.dosesForDay(meds, todayLogs),
                adherence = AdherenceCalculator.lastDays(
                    meds = meds,
                    logs = weekLogs,
                    todayEpochDay = epochDay,
                    nowMinuteOfDay = now.hour * 60 + now.minute
                ),
                hasMeds = meds.isNotEmpty()
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun markDose(dose: DoseInstance, status: String) {
        viewModelScope.launch {
            repository.setDoseStatus(
                medicationId = dose.medication.id,
                epochDay = LocalDate.now().toEpochDay(),
                minuteOfDay = dose.minuteOfDay,
                status = status
            )
        }
    }

    fun undoDose(dose: DoseInstance) {
        viewModelScope.launch {
            repository.clearDoseStatus(
                medicationId = dose.medication.id,
                epochDay = LocalDate.now().toEpochDay(),
                minuteOfDay = dose.minuteOfDay
            )
        }
    }
}
