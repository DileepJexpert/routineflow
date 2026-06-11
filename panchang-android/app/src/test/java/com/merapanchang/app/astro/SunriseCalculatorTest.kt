package com.merapanchang.app.astro

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SunriseCalculatorTest {

    private val delhiLat = 28.6139
    private val delhiLon = 77.2090
    private val ist = ZoneId.of("Asia/Kolkata")

    @Test
    fun `delhi equinox day is about twelve hours, sunrise near six`() {
        val times = SunriseCalculator.sunTimes(LocalDate.of(2026, 3, 20), delhiLat, delhiLon, ist)
        val sunrise = times.sunrise
        val sunset = times.sunset
        assertNotNull(sunrise)
        assertNotNull(sunset)
        val riseTime = sunrise!!.toLocalTime()
        assertTrue(
            "sunrise was $riseTime",
            riseTime.isAfter(LocalTime.of(5, 50)) && riseTime.isBefore(LocalTime.of(6, 50))
        )
        val dayLengthMinutes = Duration.between(sunrise.toInstant(), sunset!!.toInstant()).toMinutes()
        assertTrue("day length was $dayLengthMinutes min", dayLengthMinutes in 710..745)
    }

    @Test
    fun `delhi summer solstice day is close to fourteen hours`() {
        val times = SunriseCalculator.sunTimes(LocalDate.of(2026, 6, 21), delhiLat, delhiLon, ist)
        val sunrise = times.sunrise!!
        val sunset = times.sunset!!
        val riseTime = sunrise.toLocalTime()
        assertTrue(
            "sunrise was $riseTime",
            riseTime.isAfter(LocalTime.of(5, 10)) && riseTime.isBefore(LocalTime.of(5, 50))
        )
        val dayLengthMinutes = Duration.between(sunrise.toInstant(), sunset.toInstant()).toMinutes()
        assertTrue("day length was $dayLengthMinutes min", dayLengthMinutes in 800..860)
    }
}
