package com.routineflow.app.domain

import java.time.LocalDate

/**
 * No-shame streak: today counts as soon as the routine is completed, but an
 * unfinished today never breaks yesterday's streak — the count only resets
 * once a full day has been missed.
 */
object StreakCalculator {

    fun currentStreak(completionDays: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in completionDays) today else today.minusDays(1)
        var streak = 0
        while (day in completionDays) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }
}
