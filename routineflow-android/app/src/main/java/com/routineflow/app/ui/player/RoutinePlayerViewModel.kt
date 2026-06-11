package com.routineflow.app.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.timer.PlayerUiState
import com.routineflow.app.timer.RoutineSessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class RoutinePlayerViewModel(
    savedStateHandle: SavedStateHandle,
    private val sessionManager: RoutineSessionManager
) : ViewModel() {

    private val routineId: Long = checkNotNull(savedStateHandle["routineId"])

    val uiState: StateFlow<PlayerUiState?> = sessionManager.state
        .map { state -> state?.takeIf { it.routineId == routineId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        sessionManager.startIfNeeded(routineId)
    }

    fun togglePause() = sessionManager.togglePause()

    fun skipStep() = sessionManager.skipStep()

    fun endSession() = sessionManager.clear()
}
