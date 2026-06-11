package com.routineflow.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {

    @Transaction
    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    fun observeRoutinesWithSteps(): Flow<List<RoutineWithSteps>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :routineId")
    fun observeRoutineWithSteps(routineId: Long): Flow<RoutineWithSteps?>

    @Insert
    suspend fun insertRoutine(routine: Routine): Long

    @Insert
    suspend fun insertSteps(steps: List<RoutineStep>)

    @Delete
    suspend fun deleteRoutine(routine: Routine)

    @Query("UPDATE routines SET name = :name, icon = :icon WHERE id = :routineId")
    suspend fun updateRoutine(routineId: Long, name: String, icon: String)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: Long)

    @Query("SELECT * FROM routine_completions")
    fun observeAllCompletions(): Flow<List<RoutineCompletion>>

    @Insert
    suspend fun insertCompletion(completion: RoutineCompletion)

    @Transaction
    suspend fun insertRoutineWithSteps(routine: Routine, steps: List<RoutineStep>): Long {
        val routineId = insertRoutine(routine)
        insertSteps(steps.map { it.copy(routineId = routineId) })
        return routineId
    }

    @Transaction
    suspend fun replaceRoutineWithSteps(
        routineId: Long,
        name: String,
        icon: String,
        steps: List<RoutineStep>
    ) {
        updateRoutine(routineId, name, icon)
        deleteStepsForRoutine(routineId)
        insertSteps(steps.map { it.copy(routineId = routineId) })
    }
}
