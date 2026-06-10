package com.routineflow.app.data

import kotlinx.coroutines.flow.Flow

class RoutineRepository(private val dao: RoutineDao) {

    fun observeRoutines(): Flow<List<RoutineWithSteps>> = dao.observeRoutinesWithSteps()

    fun observeRoutine(routineId: Long): Flow<RoutineWithSteps?> =
        dao.observeRoutineWithSteps(routineId)

    suspend fun createRoutine(name: String, icon: String, steps: List<Pair<String, Int>>): Long {
        val routineId = dao.insertRoutine(Routine(name = name.trim(), icon = icon))
        dao.insertSteps(
            steps.mapIndexed { index, (stepName, durationSeconds) ->
                RoutineStep(
                    routineId = routineId,
                    name = stepName.trim(),
                    durationSeconds = durationSeconds,
                    position = index
                )
            }
        )
        return routineId
    }

    suspend fun deleteRoutine(routine: Routine) = dao.deleteRoutine(routine)

    suspend fun createSampleRoutine(): Long = createRoutine(
        name = "Morning Launch",
        icon = "🚀",
        steps = listOf(
            "Wake-up stretch" to 3 * 60,
            "Drink water" to 2 * 60,
            "Shower" to 10 * 60,
            "Get dressed" to 5 * 60,
            "Breakfast" to 15 * 60,
            "Meds & vitamins" to 2 * 60,
            "Pack bag" to 5 * 60
        )
    )
}
