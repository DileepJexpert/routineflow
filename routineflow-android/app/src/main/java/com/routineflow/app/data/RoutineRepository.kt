package com.routineflow.app.data

import kotlinx.coroutines.flow.Flow

class RoutineRepository(private val dao: RoutineDao) {

    fun observeRoutines(): Flow<List<RoutineWithSteps>> = dao.observeRoutinesWithSteps()

    fun observeRoutine(routineId: Long): Flow<RoutineWithSteps?> =
        dao.observeRoutineWithSteps(routineId)

    fun observeCompletions(): Flow<List<RoutineCompletion>> = dao.observeAllCompletions()

    suspend fun createRoutine(name: String, icon: String, steps: List<Pair<String, Int>>): Long =
        dao.insertRoutineWithSteps(Routine(name = name.trim(), icon = icon), steps.toEntities())

    suspend fun updateRoutine(
        routineId: Long,
        name: String,
        icon: String,
        steps: List<Pair<String, Int>>
    ) = dao.replaceRoutineWithSteps(routineId, name.trim(), icon, steps.toEntities())

    suspend fun deleteRoutine(routine: Routine) = dao.deleteRoutine(routine)

    suspend fun recordCompletion(routineId: Long) =
        dao.insertCompletion(
            RoutineCompletion(routineId = routineId, completedAt = System.currentTimeMillis())
        )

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

    private fun List<Pair<String, Int>>.toEntities(): List<RoutineStep> =
        mapIndexed { index, (stepName, durationSeconds) ->
            RoutineStep(
                routineId = 0,
                name = stepName.trim(),
                durationSeconds = durationSeconds,
                position = index
            )
        }
}
