package com.merapanchang.app.panchang

import com.merapanchang.app.data.cityById
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PanchangCalculatorTest {

    private val delhi = cityById("delhi")

    @Test
    fun `full moon eclipse day is purnima at delhi sunrise`() {
        // Total lunar eclipse 3 Mar 2026 11:34 UTC; at Delhi sunrise (~01:15
        // UTC) the moon is still a few degrees short of opposition.
        val day = PanchangCalculator.calculate(LocalDate.of(2026, 3, 3), delhi)
        assertEquals(14, day.tithiIndex)
        assertTrue(day.isShuklaPaksha)
        assertTrue(day.moonIlluminatedFraction > 0.97)
    }

    @Test
    fun `diwali day is amavasya at delhi sunrise`() {
        val day = PanchangCalculator.calculate(LocalDate.of(2025, 10, 21), delhi)
        assertEquals(29, day.tithiIndex)
        assertTrue(!day.isShuklaPaksha)
        assertTrue(day.moonIlluminatedFraction < 0.03)
    }

    @Test
    fun `every limb is produced with valid ranges and end times`() {
        val day = PanchangCalculator.calculate(LocalDate.of(2026, 6, 11), delhi)
        assertTrue(day.tithiIndex in 0..29)
        assertTrue(day.nakshatraIndex in 0..26)
        assertTrue(day.yogaIndex in 0..26)
        assertTrue(day.karanaIndex in 0..10)
        assertTrue(day.moonIlluminatedFraction in 0.0..1.0)
        assertNotNull(day.sunrise)
        assertNotNull(day.sunset)
        assertNotNull(day.tithiEndsAt)
        assertNotNull(day.nakshatraEndsAt)
        assertTrue(day.tithiEndsAt!!.toInstant().isAfter(day.sunrise!!.toInstant()))
    }

    @Test
    fun `tithi advances by roughly one per day`() {
        val first = PanchangCalculator.calculate(LocalDate.of(2026, 6, 10), delhi)
        val second = PanchangCalculator.calculate(LocalDate.of(2026, 6, 11), delhi)
        val step = ((second.tithiIndex - first.tithiIndex) + 30) % 30
        assertTrue("tithi stepped by $step", step in 1..2)
    }
}
