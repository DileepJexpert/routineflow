package com.merapanchang.app.panchang

import com.merapanchang.app.astro.Ayanamsa
import com.merapanchang.app.astro.Moon
import com.merapanchang.app.astro.Sun
import com.merapanchang.app.astro.SunriseCalculator
import com.merapanchang.app.astro.julianDay
import com.merapanchang.app.astro.norm360
import com.merapanchang.app.data.City
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * The five limbs of the panchang for one civil day, reckoned — as printed
 * panchangs do — at local sunrise (udaya).
 */
data class PanchangDay(
    val date: LocalDate,
    val sunrise: ZonedDateTime?,
    val sunset: ZonedDateTime?,
    val tithiIndex: Int,
    val tithiEndsAt: ZonedDateTime?,
    val nakshatraIndex: Int,
    val nakshatraEndsAt: ZonedDateTime?,
    val yogaIndex: Int,
    val karanaIndex: Int,
    val moonIlluminatedFraction: Double,
    val isWaxing: Boolean
) {
    val isShuklaPaksha: Boolean get() = tithiIndex < 15
}

object PanchangCalculator {

    private const val TITHI_ARC = 12.0
    private const val NAKSHATRA_ARC = 360.0 / 27.0

    fun elongation(jd: Double): Double =
        norm360(Moon.apparentLongitude(jd) - Sun.apparentLongitude(jd))

    fun tithiIndexAt(jd: Double): Int =
        (elongation(jd) / TITHI_ARC).toInt().coerceIn(0, 29)

    fun nakshatraIndexAt(jd: Double): Int {
        val sidereal = norm360(Moon.apparentLongitude(jd) - Ayanamsa.lahiri(jd))
        return (sidereal / NAKSHATRA_ARC).toInt().coerceIn(0, 26)
    }

    fun yogaIndexAt(jd: Double): Int {
        val ayanamsa = Ayanamsa.lahiri(jd)
        val sum = norm360(
            norm360(Sun.apparentLongitude(jd) - ayanamsa) +
                norm360(Moon.apparentLongitude(jd) - ayanamsa)
        )
        return (sum / NAKSHATRA_ARC).toInt().coerceIn(0, 26)
    }

    /**
     * Karana from the half-tithi number: Kimstughna opens the month, seven
     * movable karanas repeat eight times, three fixed ones close it.
     * Indices follow the karana name table (0..6 movable, 7..9 fixed end,
     * 10 Kimstughna).
     */
    fun karanaIndexAt(jd: Double): Int {
        val half = (elongation(jd) / 6.0).toInt().coerceIn(0, 59)
        return when {
            half == 0 -> 10
            half >= 57 -> 7 + (half - 57)
            else -> (half - 1) % 7
        }
    }

    fun calculate(date: LocalDate, city: City): PanchangDay {
        val times = SunriseCalculator.sunTimes(date, city.latitude, city.longitude, city.zone)
        val reference: Instant = times.sunrise?.toInstant()
            ?: date.atStartOfDay(city.zone).plusHours(6).toInstant()
        val jd = julianDay(reference)

        val tithiIndex = tithiIndexAt(jd)
        val nakshatraIndex = nakshatraIndexAt(jd)
        val elongationNow = elongation(jd)

        return PanchangDay(
            date = date,
            sunrise = times.sunrise,
            sunset = times.sunset,
            tithiIndex = tithiIndex,
            tithiEndsAt = findIndexChange(reference, city) { tithiIndexAt(it) != tithiIndex },
            nakshatraIndex = nakshatraIndex,
            nakshatraEndsAt = findIndexChange(reference, city) { nakshatraIndexAt(it) != nakshatraIndex },
            yogaIndex = yogaIndexAt(jd),
            karanaIndex = karanaIndexAt(jd),
            moonIlluminatedFraction = (1.0 - kotlin.math.cos(Math.toRadians(elongationNow))) / 2.0,
            isWaxing = elongationNow < 180.0
        )
    }

    /**
     * First moment within ~40 hours when [changed] flips: coarse hourly scan,
     * then bisection down to the minute.
     */
    private fun findIndexChange(
        from: Instant,
        city: City,
        changed: (Double) -> Boolean
    ): ZonedDateTime? {
        var low = from
        var high: Instant? = null
        for (hour in 1..40) {
            val candidate = from.plusSeconds(hour * 3600L)
            if (changed(julianDay(candidate))) {
                high = candidate
                break
            }
            low = candidate
        }
        var upper = high ?: return null
        while (upper.epochSecond - low.epochSecond > 60) {
            val mid = Instant.ofEpochSecond((upper.epochSecond + low.epochSecond) / 2)
            if (changed(julianDay(mid))) upper = mid else low = mid
        }
        return upper.atZone(city.zone)
    }
}
