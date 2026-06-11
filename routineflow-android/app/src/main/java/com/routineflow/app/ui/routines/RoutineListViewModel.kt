package com.routineflow.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routineflow.app.data.Routine
import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.data.RoutineWithSteps
import com.routineflow.app.domain.StreakCalculator
import com.routineflow.app.timer.RoutineSessionManager
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineListItem(
    val data: RoutineWithSteps,
    val streakDays: Int,
    val doneToday: Boolean,
    val isActive: Boolean
)

class RoutineListViewModel(
    private val repository: RoutineRepository,
    sessionManager: RoutineSessionManager
) : ViewModel() {

    val items: StateFlow<List<RoutineListItem>> = combine(
        repository.observeRoutines(),
        repository.observeCompletions(),
        sessionManager.state
    ) { routines, completions, session ->
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val daysByRoutine = completions
            .groupBy { it.routineId }
            .mapValues { (_, list) ->
                list.map { Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate() }
                    .toSet()
            }
        routines.map { routine ->
            val days = daysByRoutine[routine.routine.id].orEmpty()
            RoutineListItem(
                data = routine,
                streakDays = StreakCalculator.currentStreak(days, today),
                doneToday = today in days,
                isActive = session != null &&
                    session.routineId == routine.routine.id &&
                    !session.isFinished
            )
        }
    }.stateIn(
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
