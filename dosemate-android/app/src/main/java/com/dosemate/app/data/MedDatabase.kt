package com.dosemate.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Medication::class, MedTime::class, DoseLog::class],
    version = 1,
    exportSchema = true
)
abstract class MedDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao

    companion object {
        @Volatile
        private var instance: MedDatabase? = null

        fun getInstance(context: Context): MedDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedDatabase::class.java,
                    "dosemate.db"
                ).build().also { instance = it }
            }
    }
}
