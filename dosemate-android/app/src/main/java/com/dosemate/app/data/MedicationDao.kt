package com.dosemate.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Transaction
    @Query("SELECT * FROM medications ORDER BY name")
    fun observeMedsWithTimes(): Flow<List<MedicationWithTimes>>

    @Transaction
    @Query("SELECT * FROM medications WHERE id = :medicationId")
    fun observeMedWithTimes(medicationId: Long): Flow<MedicationWithTimes?>

    @Transaction
    @Query("SELECT * FROM medications ORDER BY name")
    suspend fun getMedsWithTimes(): List<MedicationWithTimes>

    @Query("SELECT * FROM dose_logs WHERE epochDay = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE epochDay >= :sinceEpochDay")
    fun observeLogsSince(sinceEpochDay: Long): Flow<List<DoseLog>>

    @Insert
    suspend fun insertMedication(medication: Medication): Long

    @Insert
    suspend fun insertTimes(times: List<MedTime>)

    @Query("UPDATE medications SET name = :name, dosage = :dosage WHERE id = :medicationId")
    suspend fun updateMedication(medicationId: Long, name: String, dosage: String)

    @Query("DELETE FROM med_times WHERE medicationId = :medicationId")
    suspend fun deleteTimesForMedication(medicationId: Long)

    @Delete
    suspend fun deleteMedication(medication: Medication)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DoseLog)

    @Query(
        "DELETE FROM dose_logs WHERE medicationId = :medicationId " +
            "AND epochDay = :epochDay AND minuteOfDay = :minuteOfDay"
    )
    suspend fun deleteLog(medicationId: Long, epochDay: Long, minuteOfDay: Int)

    @Transaction
    suspend fun insertMedicationWithTimes(medication: Medication, minutes: List<Int>): Long {
        val medicationId = insertMedication(medication)
        insertTimes(minutes.map { MedTime(medicationId = medicationId, minuteOfDay = it) })
        return medicationId
    }

    @Transaction
    suspend fun replaceMedicationWithTimes(
        medicationId: Long,
        name: String,
        dosage: String,
        minutes: List<Int>
    ) {
        updateMedication(medicationId, name, dosage)
        deleteTimesForMedication(medicationId)
        insertTimes(minutes.map { MedTime(medicationId = medicationId, minuteOfDay = it) })
    }
}
