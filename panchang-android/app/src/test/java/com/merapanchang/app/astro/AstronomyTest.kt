package com.merapanchang.app.astro

import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AstronomyTest {

    private fun jdAtUtc(year: Int, month: Int, day: Int, hour: Int, minute: Int): Double =
        julianDay(
            ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZoneOffset.UTC).toInstant()
        )

    private fun elongation(jd: Double): Double =
        norm360(Moon.apparentLongitude(jd) - Sun.apparentLongitude(jd))

    @Test
    fun `sun longitude is zero at the March 2026 equinox`() {
        val jd = jdAtUtc(2026, 3, 20, 14, 46)
        val longitude = Sun.apparentLongitude(jd)
        assertTrue(
            "expected ~0°, got $longitude",
            min(longitude, 360.0 - longitude) < 0.3
        )
    }

    @Test
    fun `sun longitude is 90 at the June 2025 solstice`() {
        val jd = jdAtUtc(2025, 6, 21, 2, 42)
        assertEquals(90.0, Sun.apparentLongitude(jd), 0.3)
    }

    // Eclipses pin the syzygies: a lunar eclipse is a full moon (elongation
    // 180°), a solar eclipse a new moon (elongation 0°), to within minutes.

    @Test
    fun `full moon at the total lunar eclipse of 3 March 2026`() {
        val jd = jdAtUtc(2026, 3, 3, 11, 34)
        assertEquals(180.0, elongation(jd), 1.5)
    }

    @Test
    fun `full moon at the total lunar eclipse of 7 September 2025`() {
        val jd = jdAtUtc(2025, 9, 7, 18, 12)
        assertEquals(180.0, elongation(jd), 1.5)
    }

    @Test
    fun `new moon at the annular solar eclipse of 17 February 2026`() {
        val e = elongation(jdAtUtc(2026, 2, 17, 12, 12))
        assertTrue("expected ~0°, got $e", min(e, 360.0 - e) < 1.5)
    }

    @Test
    fun `new moon at the total solar eclipse of 12 August 2026`() {
        val e = elongation(jdAtUtc(2026, 8, 12, 17, 46))
        assertTrue("expected ~0°, got $e", min(e, 360.0 - e) < 1.5)
    }

    @Test
    fun `moon gains roughly 12 degrees on the sun per day`() {
        val jd = jdAtUtc(2026, 6, 1, 0, 0)
        val daily = norm360(elongation(jd + 1.0) - elongation(jd))
        assertEquals(12.19, daily, 1.6)
    }

    @Test
    fun `lahiri ayanamsa is about 24 point 2 degrees in 2026`() {
        assertEquals(24.22, Ayanamsa.lahiri(jdAtUtc(2026, 6, 11, 0, 0)), 0.1)
    }
}
