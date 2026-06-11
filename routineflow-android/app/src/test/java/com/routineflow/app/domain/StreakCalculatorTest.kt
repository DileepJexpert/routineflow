package com.routineflow.app.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    private val today: LocalDate = LocalDate.of(2026, 6, 11)

    @Test
    fun `no completions means no streak`() {
        assertEquals(0, StreakCalculator.currentStreak(emptySet(), today))
    }

    @Test
    fun `single completion today is a one-day streak`() {
        assertEquals(1, StreakCalculator.currentStreak(setOf(today), today))
    }

    @Test
    fun `consecutive days count up`() {
        val days = setOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, StreakCalculator.currentStreak(days, today))
    }

    @Test
    fun `unfinished today does not break yesterday's streak`() {
        val days = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, StreakCalculator.currentStreak(days, today))
    }

    @Test
    fun `a fully missed day resets the streak`() {
        val days = setOf(today.minusDays(2), today.minusDays(3))
        assertEquals(0, StreakCalculator.currentStreak(days, today))
    }

    @Test
    fun `gap behind today only counts the recent run`() {
        val days = setOf(today, today.minusDays(2), today.minusDays(3))
        assertEquals(1, StreakCalculator.currentStreak(days, today))
    }
}
