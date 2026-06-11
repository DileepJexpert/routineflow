package com.dosemate.app.ui.meds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dosemate.app.data.Medication
import com.dosemate.app.data.MedRepository
import com.dosemate.app.data.MedicationWithTimes
import com.dosemate.app.reminders.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedListViewModel(
    private val repository: MedRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    val meds: StateFlow<List<MedicationWithTimes>> = repository.observeMedsWithTimes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            repository.deleteMedication(medication)
            alarmScheduler.refresh()
        }
    }
}
