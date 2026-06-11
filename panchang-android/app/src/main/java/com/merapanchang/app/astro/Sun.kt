package com.merapanchang.app.astro

import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2

/**
 * Solar position from Meeus, "Astronomical Algorithms" ch. 25 — apparent
 * longitude good to ~0.01°, which moves a tithi boundary by under a minute.
 */
object Sun {

    /** Apparent geocentric (tropical) longitude of the sun, degrees. */
    fun apparentLongitude(jd: Double): Double {
        val t = julianCenturies(jd)
        val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
        val m = 357.52911 + 35999.05029 * t - 0.0001537 * t * t
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sinDeg(m) +
            (0.019993 - 0.000101 * t) * sinDeg(2 * m) +
            0.000289 * sinDeg(3 * m)
        val trueLongitude = l0 + c
        val omega = 125.04 - 1934.136 * t
        return norm360(trueLongitude - 0.00569 - 0.00478 * sinDeg(omega))
    }

    private fun obliquity(t: Double): Double {
        val omega = 125.04 - 1934.136 * t
        return 23.43929111 - 0.0130042 * t + 0.00256 * cosDeg(omega)
    }

    /** Solar declination in degrees at the given instant. */
    fun declination(jd: Double): Double {
        val t = julianCenturies(jd)
        val lambda = apparentLongitude(jd)
        return Math.toDegrees(asin(sinDeg(obliquity(t)) * sinDeg(lambda)))
    }

    /** Equation of time in minutes (apparent − mean solar time). */
    fun equationOfTimeMinutes(jd: Double): Double {
        val t = julianCenturies(jd)
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val lambda = apparentLongitude(jd)
        val eps = obliquity(t)
        val alpha = norm360(
            Math.toDegrees(
                atan2(cosDeg(eps) * sinDeg(lambda), cosDeg(lambda))
            )
        )
        var delta = l0 - 0.0057183 - alpha
        delta -= Math.round(delta / 360.0) * 360.0
        return 4.0 * delta
    }

    /**
     * Hour angle of sunrise/sunset for [latitude], degrees; null in polar
     * day/night. Uses the standard 90.833° zenith (refraction + semidiameter).
     */
    fun sunriseHourAngle(latitude: Double, declination: Double): Double? {
        val cosH = (cosDeg(90.833) - sinDeg(latitude) * sinDeg(declination)) /
            (cosDeg(latitude) * cosDeg(declination))
        if (cosH < -1.0 || cosH > 1.0) return null
        return Math.toDegrees(acos(cosH))
    }
}
