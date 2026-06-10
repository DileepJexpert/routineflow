package com.routineflow.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.data.Routine
import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.data.RoutineWithSteps
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoutineListViewModel(private val repository: RoutineRepository) : ViewModel() {

    val routines: StateFlow<List<RoutineWithSteps>> = repository.observeRoutines()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch { repository.deleteRoutine(routine) }
    }

    fun addSampleRoutine() {
        viewModelScope.launch { repository.createSampleRoutine() }
    }
}
