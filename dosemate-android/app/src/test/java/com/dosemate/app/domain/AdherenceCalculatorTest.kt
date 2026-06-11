package com.dosemate.app.domain

import com.dosemate.app.data.DoseLog
import com.dosemate.app.data.MedTime
import com.dosemate.app.data.Medication
import com.dosemate.app.data.MedicationWithTimes
import org.junit.Assert.assertEquals
import org.junit.Test

class AdherenceCalculatorTest {

    private fun med(id: Long, vararg minutes: Int) = MedicationWithTimes(
        medication = Medication(id = id, name = "Med $id", dosage = "", createdAt = 0),
        times = minutes.map { MedTime(medicationId = id, minuteOfDay = it) }
    )

    private fun taken(medId: Long, epochDay: Long, minute: Int) =
        DoseLog(medId, epochDay, minute, DoseLog.STATUS_TAKEN, actionAt = 0)

    private fun skipped(medId: Long, epochDay: Long, minute: Int) =
        DoseLog(medId, epochDay, minute, DoseLog.STATUS_SKIPPED, actionAt = 0)

    private val today = 20_000L
    private val morning = 8 * 60
    private val evening = 20 * 60

    @Test
    fun `no medications means nothing expected`() {
        val summary = AdherenceCalculator.lastDays(
            meds = emptyList(),
            logs = emptyList(),
            todayEpochDay = today,
            nowMinuteOfDay = 12 * 60
        )
        assertEquals(AdherenceSummary(taken = 0, expected = 0), summary)
    }

    @Test
    fun `expected counts six full days plus today's doses already due`() {
        val meds = listOf(med(1, morning, evening))
        // At 9:00, only the morning dose is due today: 2×6 + 1 = 13.
        val summary = AdherenceCalculator.lastDays(
            meds = meds,
            logs = emptyList(),
            todayEpochDay = today,
            nowMinuteOfDay = 9 * 60
        )
        assertEquals(13, summary.expected)
        assertEquals(0, summary.taken)
    }

    @Test
    fun `only taken doses inside the window count`() {
        val meds = listOf(med(1, morning))
        val logs = listOf(
            taken(1, today, morning),
            taken(1, today - 1, morning),
            skipped(1, today - 2, morning),
            taken(1, today - 7, morning),
            taken(1, today - 30, morning)
        )
        val summary = AdherenceCalculator.lastDays(
            meds = meds,
            logs = logs,
            todayEpochDay = today,
            nowMinuteOfDay = 9 * 60
        )
        assertEquals(2, summary.taken)
        assertEquals(7, summary.expected)
    }
}
