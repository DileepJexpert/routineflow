package com.merapanchang.app.astro

/**
 * Lunar longitude from the truncated ELP series in Meeus ch. 47. The 44 terms
 * kept here are good to ~0.005°; the moon gains 12° on the sun per day, so a
 * tithi boundary lands within roughly a minute of full-precision ephemerides.
 */
object Moon {

    // Each row: D, M, M', F multipliers and the sine coefficient (1e-6 deg).
    private val LONGITUDE_TERMS = arrayOf(
        intArrayOf(0, 0, 1, 0) to 6288774.0,
        intArrayOf(2, 0, -1, 0) to 1274027.0,
        intArrayOf(2, 0, 0, 0) to 658314.0,
        intArrayOf(0, 0, 2, 0) to 213618.0,
        intArrayOf(0, 1, 0, 0) to -185116.0,
        intArrayOf(0, 0, 0, 2) to -114332.0,
        intArrayOf(2, 0, -2, 0) to 58793.0,
        intArrayOf(2, -1, -1, 0) to 57066.0,
        intArrayOf(2, 0, 1, 0) to 53322.0,
        intArrayOf(2, -1, 0, 0) to 45758.0,
        intArrayOf(0, 1, -1, 0) to -40923.0,
        intArrayOf(1, 0, 0, 0) to -34720.0,
        intArrayOf(0, 1, 1, 0) to -30383.0,
        intArrayOf(2, 0, 0, -2) to 15327.0,
        intArrayOf(0, 0, 1, 2) to -12528.0,
        intArrayOf(0, 0, 1, -2) to 10980.0,
        intArrayOf(4, 0, -1, 0) to 10675.0,
        intArrayOf(0, 0, 3, 0) to 10034.0,
        intArrayOf(4, 0, -2, 0) to 8548.0,
        intArrayOf(2, 1, -1, 0) to -7888.0,
        intArrayOf(2, 1, 0, 0) to -6766.0,
        intArrayOf(1, 0, -1, 0) to -5163.0,
        intArrayOf(1, 1, 0, 0) to 4987.0,
        intArrayOf(2, -1, 1, 0) to 4036.0,
        intArrayOf(2, 0, 2, 0) to 3994.0,
        intArrayOf(4, 0, 0, 0) to 3861.0,
        intArrayOf(2, 0, -3, 0) to 3665.0,
        intArrayOf(0, 1, -2, 0) to -2689.0,
        intArrayOf(2, 0, -1, 2) to -2602.0,
        intArrayOf(2, -1, -2, 0) to 2390.0,
        intArrayOf(1, 0, 1, 0) to -2348.0,
        intArrayOf(2, -2, 0, 0) to 2236.0,
        intArrayOf(0, 1, 2, 0) to -2120.0,
        intArrayOf(0, 2, 0, 0) to -2069.0,
        intArrayOf(2, -2, -1, 0) to 2048.0,
        intArrayOf(2, 0, 1, -2) to -1773.0,
        intArrayOf(2, 0, 0, 2) to -1595.0,
        intArrayOf(4, -1, -1, 0) to 1215.0,
        intArrayOf(0, 0, 2, 2) to -1110.0,
        intArrayOf(3, 0, -1, 0) to -892.0,
        intArrayOf(2, 1, 1, 0) to -810.0,
        intArrayOf(4, -1, -2, 0) to 759.0,
        intArrayOf(0, 2, -1, 0) to -713.0,
        intArrayOf(2, 2, -1, 0) to -700.0
    )

    /** Apparent geocentric (tropical) longitude of the moon, degrees. */
    fun apparentLongitude(jd: Double): Double {
        val t = julianCenturies(jd)
        val lp = norm360(
            218.3164477 + 481267.88123421 * t - 0.0015786 * t * t +
                t * t * t / 538841.0 - t * t * t * t / 65194000.0
        )
        val d = norm360(
            297.8501921 + 445267.1114034 * t - 0.0018819 * t * t +
                t * t * t / 545868.0 - t * t * t * t / 113065000.0
        )
        val m = norm360(
            357.5291092 + 35999.0502909 * t - 0.0001536 * t * t +
                t * t * t / 24490000.0
        )
        val mp = norm360(
            134.9633964 + 477198.8675055 * t + 0.0087414 * t * t +
                t * t * t / 69699.0 - t * t * t * t / 14712000.0
        )
        val f = norm360(
            93.2720950 + 483202.0175233 * t - 0.0036539 * t * t -
                t * t * t / 3526000.0 + t * t * t * t / 863310000.0
        )
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t

        var sumL = 0.0
        for ((args, coefficient) in LONGITUDE_TERMS) {
            val argument = args[0] * d + args[1] * m + args[2] * mp + args[3] * f
            var term = coefficient * sinDeg(argument)
            when (kotlin.math.abs(args[1])) {
                1 -> term *= e
                2 -> term *= e * e
            }
            sumL += term
        }
        val a1 = 119.75 + 131.849 * t
        val a2 = 53.09 + 479264.290 * t
        sumL += 3958.0 * sinDeg(a1) + 1962.0 * sinDeg(lp - f) + 318.0 * sinDeg(a2)

        return norm360(lp + sumL / 1_000_000.0)
    }
}
