package com.dosemate.app.data

import kotlinx.coroutines.flow.Flow

class MedRepository(private val dao: MedicationDao) {

    fun observeMedsWithTimes(): Flow<List<MedicationWithTimes>> = dao.observeMedsWithTimes()

    fun observeMedWithTimes(medicationId: Long): Flow<MedicationWithTimes?> =
        dao.observeMedWithTimes(medicationId)

    suspend fun getMedsWithTimes(): List<MedicationWithTimes> = dao.getMedsWithTimes()

    fun observeLogsForDay(epochDay: Long): Flow<List<DoseLog>> = dao.observeLogsForDay(epochDay)

    fun observeLogsSince(sinceEpochDay: Long): Flow<List<DoseLog>> =
        dao.observeLogsSince(sinceEpochDay)

    suspend fun createMedication(name: String, dosage: String, minutes: List<Int>): Long =
        dao.insertMedicationWithTimes(
            Medication(name = name.trim(), dosage = dosage.trim()),
            minutes.distinct().sorted()
        )

    suspend fun updateMedication(medicationId: Long, name: String, dosage: String, minutes: List<Int>) =
        dao.replaceMedicationWithTimes(
            medicationId,
            name.trim(),
            dosage.trim(),
            minutes.distinct().sorted()
        )

    suspend fun deleteMedication(medication: Medication) = dao.deleteMedication(medication)

    suspend fun setDoseStatus(medicationId: Long, epochDay: Long, minuteOfDay: Int, status: String) =
        dao.upsertLog(
            DoseLog(
                medicationId = medicationId,
                epochDay = epochDay,
                minuteOfDay = minuteOfDay,
                status = status
            )
        )

    suspend fun clearDoseStatus(medicationId: Long, epochDay: Long, minuteOfDay: Int) =
        dao.deleteLog(medicationId, epochDay, minuteOfDay)
}
