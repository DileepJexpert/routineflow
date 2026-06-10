package com.routineflow.app.ui.builder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.data.RoutineRepository
import kotlinx.coroutines.launch

data class StepDraft(
    val name: String = "",
    val minutesText: String = "5"
) {
    val minutes: Int? get() = minutesText.toIntOrNull()?.takeIf { it in 1..240 }
    val isValid: Boolean get() = name.isNotBlank() && minutes != null
}

class RoutineBuilderViewModel(private val repository: RoutineRepository) : ViewModel() {

    var routineName by mutableStateOf("")
        private set

    val steps = mutableListOf(StepDraft()).toMutableStateList()

    val canSave: Boolean
        get() = routineName.isNotBlank() && steps.isNotEmpty() && steps.all { it.isValid }

    fun onNameChange(value: String) {
        routineName = value
    }

    fun onStepChange(index: Int, step: StepDraft) {
        steps[index] = step
    }

    fun addStep() {
        steps.add(StepDraft())
    }

    fun removeStep(index: Int) {
        if (steps.size > 1) steps.removeAt(index)
    }

    fun save(onSaved: () -> Unit) {
        if (!canSave) return
        viewModelScope.launch {
            repository.createRoutine(
                name = routineName,
                icon = "⭐",
                steps = steps.map { it.name to (it.minutes ?: 5) * 60 }
            )
            onSaved()
        }
    }
}
