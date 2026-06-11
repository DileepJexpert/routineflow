package com.merapanchang.app.astro

import java.time.Instant
import kotlin.math.cos
import kotlin.math.sin

fun norm360(degrees: Double): Double {
    val d = degrees % 360.0
    return if (d < 0) d + 360.0 else d
}

fun sinDeg(degrees: Double): Double = sin(Math.toRadians(degrees))

fun cosDeg(degrees: Double): Double = cos(Math.toRadians(degrees))

/** Julian Day for an instant (UT). */
fun julianDay(instant: Instant): Double =
    instant.toEpochMilli() / 86_400_000.0 + 2_440_587.5

/** Julian centuries since J2000.0. */
fun julianCenturies(jd: Double): Double = (jd - 2_451_545.0) / 36_525.0
