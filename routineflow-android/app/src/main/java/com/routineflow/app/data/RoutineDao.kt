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
}
