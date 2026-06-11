package com.routineflow.app.ui.builder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.data.RoutineRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class StepDraft(
    val name: String = "",
    val minutesText: String = "5"
) {
    val minutes: Int? get() = minutesText.toIntOrNull()?.takeIf { it in 1..240 }
    val isValid: Boolean get() = name.isNotBlank() && minutes != null
}

val ROUTINE_ICONS = listOf("⭐", "🚀", "☀️", "🌙", "💪", "🧘", "📚", "🧹", "🍳", "🛁", "💼", "🎒")

class RoutineBuilderViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RoutineRepository
) : ViewModel() {

    private val routineId: Long = savedStateHandle["routineId"] ?: NEW_ROUTINE_ID
    val isEditing: Boolean = routineId != NEW_ROUTINE_ID

    var routineName by mutableStateOf("")
        private set

    var icon by mutableStateOf(ROUTINE_ICONS.first())
        private set

    var isSaving by mutableStateOf(false)
        private set

    val steps = mutableListOf(StepDraft()).toMutableStateList()

    init {
        if (isEditing) {
            viewModelScope.launch {
                val routine = repository.observeRoutine(routineId).filterNotNull().first()
                routineName = routine.routine.name
                icon = routine.routine.icon
                val drafts = routine.orderedSteps.map {
                    StepDraft(
                        name = it.name,
                        minutesText = ((it.durationSeconds + 59) / 60).coerceAtLeast(1).toString()
                    )
                }
                steps.clear()
                steps.addAll(drafts.ifEmpty { listOf(StepDraft()) })
            }
        }
    }

    val canSave: Boolean
        get() = routineName.isNotBlank() && steps.isNotEmpty() && steps.all { it.isValid } &&
            !isSaving

    fun onNameChange(value: String) {
        routineName = value
    }

    fun onIconChange(value: String) {
        icon = value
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

    fun moveStep(index: Int, delta: Int) {
        val target = index + delta
        if (index in steps.indices && target in steps.indices) {
            val item = steps.removeAt(index)
            steps.add(target, item)
        }
    }

    fun save(onSaved: () -> Unit) {
        if (!canSave) return
        isSaving = true
        viewModelScope.launch {
            val payload = steps.map { it.name to (it.minutes ?: DEFAULT_MINUTES) * 60 }
            if (isEditing) {
                repository.updateRoutine(routineId, routineName, icon, payload)
            } else {
                repository.createRoutine(routineName, icon, payload)
            }
            onSaved()
        }
    }

    companion object {
        const val NEW_ROUTINE_ID = -1L
        private const val DEFAULT_MINUTES = 5
    }
}
