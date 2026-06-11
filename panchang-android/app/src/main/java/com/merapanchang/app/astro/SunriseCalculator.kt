package com.merapanchang.app.astro

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class SunTimes(val sunrise: ZonedDateTime?, val sunset: ZonedDateTime?)

object SunriseCalculator {

    /**
     * NOAA-style sunrise/sunset for a civil date at a location, refined with
     * one iteration; agrees with published tables to a minute or two.
     */
    fun sunTimes(date: LocalDate, latitude: Double, longitude: Double, zone: ZoneId): SunTimes {
        val noonUtcGuess = date.atStartOfDay(zone).plusHours(12).toInstant()
        val sunriseMinutes = solveEventMinutesUtc(date, latitude, longitude, noonUtcGuess, rise = true)
        val sunsetMinutes = solveEventMinutesUtc(date, latitude, longitude, noonUtcGuess, rise = false)
        return SunTimes(
            sunrise = sunriseMinutes?.let { utcMinutesToZoned(date, it, zone) },
            sunset = sunsetMinutes?.let { utcMinutesToZoned(date, it, zone) }
        )
    }

    private fun solveEventMinutesUtc(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        firstGuess: Instant,
        rise: Boolean
    ): Double? {
        var estimate = firstGuess
        var minutes: Double? = null
        repeat(2) {
            val jd = julianDay(estimate)
            val declination = Sun.declination(jd)
            val hourAngle = Sun.sunriseHourAngle(latitude, declination) ?: return null
            val equationOfTime = Sun.equationOfTimeMinutes(jd)
            val noonUtc = 720.0 - 4.0 * longitude - equationOfTime
            val eventUtc = if (rise) noonUtc - 4.0 * hourAngle else noonUtc + 4.0 * hourAngle
            minutes = eventUtc
            estimate = date.atStartOfDay(ZoneId.of("UTC")).toInstant()
                .plusSeconds((eventUtc * 60).toLong())
        }
        return minutes
    }

    private fun utcMinutesToZoned(date: LocalDate, minutesUtc: Double, zone: ZoneId): ZonedDateTime =
        date.atStartOfDay(ZoneId.of("UTC"))
            .plusSeconds((minutesUtc * 60).toLong())
            .toInstant()
            .atZone(zone)
}
