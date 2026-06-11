package com.routineflow.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String = "⭐",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routine_steps",
    foreignKeys = [
        ForeignKey(
            entity = Routine::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId")]
)
data class RoutineStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val name: String,
    val durationSeconds: Int,
    val position: Int
)

@Entity(
    tableName = "routine_completions",
    foreignKeys = [
        ForeignKey(
            entity = Routine::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId")]
)
data class RoutineCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val completedAt: Long
)

data class RoutineWithSteps(
    @Embedded val routine: Routine,
    @Relation(parentColumn = "id", entityColumn = "routineId")
    val steps: List<RoutineStep>
) {
    val orderedSteps: List<RoutineStep> get() = steps.sortedBy { it.position }
    val totalSeconds: Int get() = steps.sumOf { it.durationSeconds }
}
