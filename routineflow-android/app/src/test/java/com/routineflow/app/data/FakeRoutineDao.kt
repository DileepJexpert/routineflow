package com.routineflow.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeRoutineDao(vararg initial: RoutineWithSteps) : RoutineDao {

    private val routines = MutableStateFlow(initial.toList())
    private val completionsFlow = MutableStateFlow<List<RoutineCompletion>>(emptyList())
    private var nextId = (initial.maxOfOrNull { it.routine.id } ?: 0) + 1

    val completions: List<RoutineCompletion> get() = completionsFlow.value

    override fun observeRoutinesWithSteps(): Flow<List<RoutineWithSteps>> = routines

    override fun observeRoutineWithSteps(routineId: Long): Flow<RoutineWithSteps?> =
        routines.map { list -> list.find { it.routine.id == routineId } }

    override suspend fun insertRoutine(routine: Routine): Long {
        val id = nextId++
        routines.value += RoutineWithSteps(routine.copy(id = id), emptyList())
        return id
    }

    override suspend fun insertSteps(steps: List<RoutineStep>) {
        routines.value = routines.value.map { existing ->
            val added = steps.filter { it.routineId == existing.routine.id }
            if (added.isEmpty()) existing else existing.copy(steps = existing.steps + added)
        }
    }

    override suspend fun deleteRoutine(routine: Routine) {
        routines.value = routines.value.filterNot { it.routine.id == routine.id }
        completionsFlow.value = completionsFlow.value.filterNot { it.routineId == routine.id }
    }

    override suspend fun updateRoutine(routineId: Long, name: String, icon: String) {
        routines.value = routines.value.map { existing ->
            if (existing.routine.id == routineId) {
                existing.copy(routine = existing.routine.copy(name = name, icon = icon))
            } else {
                existing
            }
        }
    }

    override suspend fun deleteStepsForRoutine(routineId: Long) {
        routines.value = routines.value.map { existing ->
            if (existing.routine.id == routineId) existing.copy(steps = emptyList()) else existing
        }
    }

    override fun observeAllCompletions(): Flow<List<RoutineCompletion>> = completionsFlow

    override suspend fun insertCompletion(completion: RoutineCompletion) {
        completionsFlow.value += completion
    }
}
