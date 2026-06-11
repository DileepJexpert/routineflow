package com.merapanchang.app.astro

/**
 * Lahiri (Chitrapaksha) ayanamsa, linearized around J2000: 23.85675° plus
 * ~50.29″/year of precession. Within ~0.02° of the official value for
 * 1950–2050, i.e. nakshatra boundaries shift by under five minutes.
 */
object Ayanamsa {

    fun lahiri(jd: Double): Double {
        val years = (jd - 2_451_545.0) / 365.25
        return 23.85675 + 0.0139697 * years
    }
}
