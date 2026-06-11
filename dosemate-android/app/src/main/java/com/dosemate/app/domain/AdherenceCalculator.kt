package com.dosemate.app.domain

import com.dosemate.app.data.DoseLog
import com.dosemate.app.data.MedicationWithTimes

data class AdherenceSummary(val taken: Int, val expected: Int)

object AdherenceCalculator {

    /**
     * Trailing-week adherence: full days for the past [days]-1 days plus
     * today's doses that are already due ([nowMinuteOfDay]). Assumes the
     * current schedule applied across the window — good enough for a gentle
     * at-a-glance number, not a medical report.
     */
    fun lastDays(
        meds: List<MedicationWithTimes>,
        logs: List<DoseLog>,
        todayEpochDay: Long,
        nowMinuteOfDay: Int,
        days: Int = 7
    ): AdherenceSummary {
        val minutes = meds.flatMap { it.times.map { time -> time.minuteOfDay } }
        val fullDays = days - 1
        val expectedPastDays = minutes.size * fullDays
        val expectedToday = minutes.count { it <= nowMinuteOfDay }
        val windowStart = todayEpochDay - fullDays
        val taken = logs.count {
            it.status == DoseLog.STATUS_TAKEN && it.epochDay in windowStart..todayEpochDay
        }
        return AdherenceSummary(
            taken = taken,
            expected = expectedPastDays + expectedToday
        )
    }
}
