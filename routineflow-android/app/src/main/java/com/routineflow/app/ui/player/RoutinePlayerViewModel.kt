package com.routineflow.app.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.data.RoutineStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PlayerUiState(
    val routineName: String,
    val steps: List<RoutineStep>,
    val currentStepIndex: Int = 0,
    val remainingSeconds: Int = 0,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false
) {
    val currentStep: RoutineStep? = steps.getOrNull(currentStepIndex)
    val nextStep: RoutineStep? = steps.getOrNull(currentStepIndex + 1)
    val remainingFraction: Float =
        currentStep?.let { remainingSeconds.toFloat() / it.durationSeconds } ?: 0f
}

class RoutinePlayerViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RoutineRepository
) : ViewModel() {

    private val routineId: Long = checkNotNull(savedStateHandle["routineId"])

    private val _uiState = MutableStateFlow<PlayerUiState?>(null)
    val uiState: StateFlow<PlayerUiState?> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val routine = repository.observeRoutine(routineId).filterNotNull().first()
            val steps = routine.orderedSteps
            _uiState.value = PlayerUiState(
                routineName = routine.routine.name,
                steps = steps,
                remainingSeconds = steps.firstOrNull()?.durationSeconds ?: 0,
                isFinished = steps.isEmpty()
            )
            runTicker()
        }
    }

    private suspend fun runTicker() {
        while (true) {
            delay(1_000)
            val state = _uiState.value ?: continue
            if (state.isFinished || state.isPaused) continue
            if (state.remainingSeconds > 1) {
                _uiState.value = state.copy(remainingSeconds = state.remainingSeconds - 1)
            } else {
                advance(state)
            }
        }
    }

    private fun advance(state: PlayerUiState) {
        val nextIndex = state.currentStepIndex + 1
        _uiState.value = if (nextIndex < state.steps.size) {
            state.copy(
                currentStepIndex = nextIndex,
                remainingSeconds = state.steps[nextIndex].durationSeconds
            )
        } else {
            state.copy(isFinished = true, remainingSeconds = 0)
        }
    }

    fun togglePause() {
        _uiState.value = _uiState.value?.let { it.copy(isPaused = !it.isPaused) }
    }

    fun skipStep() {
        _uiState.value?.let { if (!it.isFinished) advance(it) }
    }
}
