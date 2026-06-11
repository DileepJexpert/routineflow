package com.dosemate.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "med_times",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId")]
)
data class MedTime(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationId: Long,
    val minuteOfDay: Int
)

/**
 * One row per scheduled dose actually acted on; a missing row means the dose
 * is still pending. The composite key makes Taken/Skipped taps idempotent.
 */
@Entity(
    tableName = "dose_logs",
    primaryKeys = ["medicationId", "epochDay", "minuteOfDay"],
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId"), Index("epochDay")]
)
data class DoseLog(
    val medicationId: Long,
    val epochDay: Long,
    val minuteOfDay: Int,
    val status: String,
    val actionAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_TAKEN = "TAKEN"
        const val STATUS_SKIPPED = "SKIPPED"
    }
}

data class MedicationWithTimes(
    @Embedded val medication: Medication,
    @Relation(parentColumn = "id", entityColumn = "medicationId")
    val times: List<MedTime>
) {
    val sortedMinutes: List<Int> get() = times.map { it.minuteOfDay }.sorted()
}
