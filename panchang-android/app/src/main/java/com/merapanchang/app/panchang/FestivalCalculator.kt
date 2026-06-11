package com.merapanchang.app.panchang

import com.merapanchang.app.astro.Ayanamsa
import com.merapanchang.app.astro.Sun
import com.merapanchang.app.astro.SunriseCalculator
import com.merapanchang.app.astro.julianDay
import com.merapanchang.app.astro.norm360
import com.merapanchang.app.data.City
import java.time.LocalDate
import java.time.MonthDay

data class FestivalOccurrence(val key: String, val date: LocalDate)

object FestivalCalculator {

    /**
     * Scans the next [days] days and resolves each rule to a date. Lunar rules
     * take the first day inside their window whose sunrise tithi matches;
     * solar rules take the day the sun crosses the target sidereal longitude.
     */
    fun upcoming(
        from: LocalDate,
        city: City,
        rules: List<FestivalRule> = FESTIVAL_RULES,
        days: Int = 400
    ): List<FestivalOccurrence> {
        val matchedWindows = mutableSetOf<String>()
        val occurrences = mutableListOf<FestivalOccurrence>()

        var previousSolarLongitude = sunSiderealAtSunrise(from, city)
        for (offset in 1..days) {
            val date = from.plusDays(offset.toLong())
            val sunriseJd = sunriseJd(date, city)
            val tithi = PanchangCalculator.tithiIndexAt(sunriseJd)
            val solarLongitude = norm360(Sun.apparentLongitude(sunriseJd) - Ayanamsa.lahiri(sunriseJd))

            for (rule in rules) {
                if (!inWindow(date, rule.windowStart, rule.windowEnd)) continue
                val windowKey = "${rule.key}:${windowYear(date, rule.windowStart)}"
                if (windowKey in matchedWindows) continue
                val matches = when (rule) {
                    is FestivalRule.Lunar -> tithi == rule.tithiIndex
                    is FestivalRule.Solar -> crossed(
                        previousSolarLongitude, solarLongitude, rule.siderealLongitude
                    )
                }
                if (matches) {
                    matchedWindows += windowKey
                    occurrences += FestivalOccurrence(rule.key, date.plusDays(rule.offsetDays))
                }
            }
            previousSolarLongitude = solarLongitude
        }
        return occurrences.sortedBy { it.date }
    }

    private fun sunriseJd(date: LocalDate, city: City): Double {
        val sunrise = SunriseCalculator.sunTimes(date, city.latitude, city.longitude, city.zone)
            .sunrise?.toInstant()
            ?: date.atStartOfDay(city.zone).plusHours(6).toInstant()
        return julianDay(sunrise)
    }

    private fun sunSiderealAtSunrise(date: LocalDate, city: City): Double {
        val jd = sunriseJd(date, city)
        return norm360(Sun.apparentLongitude(jd) - Ayanamsa.lahiri(jd))
    }

    private fun inWindow(date: LocalDate, start: MonthDay, end: MonthDay): Boolean {
        val day = MonthDay.from(date)
        return day >= start && day <= end
    }

    /** The window is identified by the year its start falls in. */
    private fun windowYear(date: LocalDate, start: MonthDay): Int = date.year

    /** True when the sun moved across [target] between two consecutive sunrises. */
    private fun crossed(previous: Double, current: Double, target: Double): Boolean {
        val before = norm360(target - previous)
        val travelled = norm360(current - previous)
        return before <= travelled && before > 0.0
    }
}
