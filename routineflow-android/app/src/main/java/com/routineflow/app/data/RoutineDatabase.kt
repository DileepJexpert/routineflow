package com.routineflow.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Routine::class, RoutineStep::class],
    version = 1,
    exportSchema = false
)
abstract class RoutineDatabase : RoomDatabase() {

    abstract fun routineDao(): RoutineDao

    companion object {
        @Volatile
        private var instance: RoutineDatabase? = null

        fun getInstance(context: Context): RoutineDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoutineDatabase::class.java,
                    "routineflow.db"
                ).build().also { instance = it }
            }
    }
}
