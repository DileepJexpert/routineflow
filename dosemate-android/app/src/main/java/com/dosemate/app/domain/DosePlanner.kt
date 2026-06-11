package com.dosemate.app.domain

import com.dosemate.app.data.DoseLog
import com.dosemate.app.data.Medication
import com.dosemate.app.data.MedicationWithTimes
import java.time.LocalDateTime

data class DoseInstance(
    val medication: Medication,
    val minuteOfDay: Int,
    val status: String?
) {
    val isPending: Boolean get() = status == null
}

object DosePlanner {

    /** Every dose scheduled for one day, joined with its log, ordered by time. */
    fun dosesForDay(
        meds: List<MedicationWithTimes>,
        logs: List<DoseLog>
    ): List<DoseInstance> {
        val logByKey = logs.associateBy { it.medicationId to it.minuteOfDay }
        return meds.flatMap { med ->
            med.times.map { time ->
                DoseInstance(
                    medication = med.medication,
                    minuteOfDay = time.minuteOfDay,
                    status = logByKey[med.medication.id to time.minuteOfDay]?.status
                )
            }
        }.sortedWith(compareBy({ it.minuteOfDay }, { it.medication.name }))
    }

    /**
     * The next moment any dose is due strictly after [after] — today's
     * remaining times, otherwise the earliest time tomorrow. Null when no
     * medication has a reminder time.
     */
    fun nextDoseAt(meds: List<MedicationWithTimes>, after: LocalDateTime): LocalDateTime? {
        val minutes = meds.flatMap { it.times.map { time -> time.minuteOfDay } }
            .distinct()
            .sorted()
        if (minutes.isEmpty()) return null
        val afterMinute = after.toLocalTime().hour * 60 + after.toLocalTime().minute
        val todayNext = minutes.firstOrNull { it > afterMinute }
        return if (todayNext != null) {
            after.toLocalDate().atTime(todayNext / 60, todayNext % 60)
        } else {
            after.toLocalDate().plusDays(1).atTime(minutes.first() / 60, minutes.first() % 60)
        }
    }

    /** All doses scheduled exactly at [minuteOfDay], for the alarm receiver. */
    fun dosesAtMinute(meds: List<MedicationWithTimes>, minuteOfDay: Int): List<Medication> =
        meds.filter { med -> med.times.any { it.minuteOfDay == minuteOfDay } }
            .map { it.medication }
}
