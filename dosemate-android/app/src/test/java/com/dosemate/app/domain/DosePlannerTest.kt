package com.dosemate.app.domain

import com.dosemate.app.data.DoseLog
import com.dosemate.app.data.MedTime
import com.dosemate.app.data.Medication
import com.dosemate.app.data.MedicationWithTimes
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DosePlannerTest {

    private fun med(id: Long, name: String, vararg minutes: Int) = MedicationWithTimes(
        medication = Medication(id = id, name = name, dosage = "1 tablet", createdAt = 0),
        times = minutes.map { MedTime(medicationId = id, minuteOfDay = it) }
    )

    private val morning = 8 * 60
    private val noon = 13 * 60
    private val evening = 20 * 60

    @Test
    fun `dosesForDay joins logs and sorts by time then name`() {
        val meds = listOf(
            med(1, "Metformin", evening, morning),
            med(2, "Amlodipine", morning)
        )
        val logs = listOf(
            DoseLog(
                medicationId = 1,
                epochDay = 0,
                minuteOfDay = morning,
                status = DoseLog.STATUS_TAKEN
            )
        )

        val doses = DosePlanner.dosesForDay(meds, logs)

        assertEquals(3, doses.size)
        assertEquals("Amlodipine", doses[0].medication.name)
        assertEquals("Metformin", doses[1].medication.name)
        assertEquals(DoseLog.STATUS_TAKEN, doses[1].status)
        assertTrue(doses[0].isPending)
        assertEquals(evening, doses[2].minuteOfDay)
    }

    @Test
    fun `nextDoseAt picks the next time later today`() {
        val meds = listOf(med(1, "Metformin", morning, evening), med(2, "Amlodipine", noon))
        val after = LocalDateTime.of(2026, 6, 11, 9, 30)

        assertEquals(
            LocalDateTime.of(2026, 6, 11, 13, 0),
            DosePlanner.nextDoseAt(meds, after)
        )
    }

    @Test
    fun `nextDoseAt rolls over to tomorrow's earliest time`() {
        val meds = listOf(med(1, "Metformin", morning, noon))
        val after = LocalDateTime.of(2026, 6, 11, 21, 0)

        assertEquals(
            LocalDateTime.of(2026, 6, 12, 8, 0),
            DosePlanner.nextDoseAt(meds, after)
        )
    }

    @Test
    fun `nextDoseAt is strictly after the given moment`() {
        val meds = listOf(med(1, "Metformin", morning))
        val exactlyMorning = LocalDateTime.of(2026, 6, 11, 8, 0)

        assertEquals(
            LocalDateTime.of(2026, 6, 12, 8, 0),
            DosePlanner.nextDoseAt(meds, exactlyMorning)
        )
    }

    @Test
    fun `nextDoseAt is null without any reminder times`() {
        assertNull(DosePlanner.nextDoseAt(emptyList(), LocalDateTime.of(2026, 6, 11, 9, 0)))
        assertNull(
            DosePlanner.nextDoseAt(
                listOf(med(1, "Metformin")),
                LocalDateTime.of(2026, 6, 11, 9, 0)
            )
        )
    }

    @Test
    fun `dosesAtMinute returns every medication scheduled at that time`() {
        val meds = listOf(
            med(1, "Metformin", morning, evening),
            med(2, "Amlodipine", morning),
            med(3, "Atorvastatin", evening)
        )

        val atMorning = DosePlanner.dosesAtMinute(meds, morning)

        assertEquals(listOf(1L, 2L), atMorning.map { it.id })
    }
}
