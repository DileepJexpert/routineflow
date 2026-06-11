package com.dosemate.app.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dosemate.app.data.MedRepository
import com.dosemate.app.reminders.AlarmScheduler
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MedEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MedRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val medicationId: Long = savedStateHandle["medicationId"] ?: NEW_MEDICATION_ID
    val isEditing: Boolean = medicationId != NEW_MEDICATION_ID

    var name by mutableStateOf("")
        private set

    var dosage by mutableStateOf("")
        private set

    var isSaving by mutableStateOf(false)
        private set

    val times = mutableListOf<Int>().toMutableStateList()

    init {
        if (isEditing) {
            viewModelScope.launch {
                val med = repository.observeMedWithTimes(medicationId).filterNotNull().first()
                name = med.medication.name
                dosage = med.medication.dosage
                times.clear()
                times.addAll(med.sortedMinutes)
            }
        }
    }

    val canSave: Boolean
        get() = name.isNotBlank() && times.isNotEmpty() && !isSaving

    fun onNameChange(value: String) {
        name = value
    }

    fun onDosageChange(value: String) {
        dosage = value
    }

    fun addTime(minuteOfDay: Int) {
        if (minuteOfDay !in times) {
            times.add(minuteOfDay)
            times.sort()
        }
    }

    fun removeTime(minuteOfDay: Int) {
        times.remove(minuteOfDay)
    }

    fun save(onSaved: () -> Unit) {
        if (!canSave) return
        isSaving = true
        viewModelScope.launch {
            if (isEditing) {
                repository.updateMedication(medicationId, name, dosage, times.toList())
            } else {
                repository.createMedication(name, dosage, times.toList())
            }
            alarmScheduler.refresh()
            onSaved()
        }
    }

    companion object {
        const val NEW_MEDICATION_ID = -1L
    }
}
