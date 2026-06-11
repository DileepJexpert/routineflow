package com.merapanchang.app.panchang

import java.time.MonthDay

/**
 * A festival is matched by its udaya tithi inside a Gregorian window (the
 * window stands in for the lunar-month determination), or by the sun entering
 * a sidereal longitude for solar festivals. `offsetDays` covers observances
 * tied to the day after a tithi (Holi follows Holika Dahan's purnima).
 *
 * Known MVP limits, documented in the README: ±1 day vs regional conventions
 * that use midnight/pradosh prevailing-tithi rules, and adhik-maas years can
 * shift a window edge.
 */
sealed class FestivalRule(
    val key: String,
    val windowStart: MonthDay,
    val windowEnd: MonthDay,
    val offsetDays: Long
) {
    class Lunar(
        key: String,
        val tithiIndex: Int,
        windowStart: MonthDay,
        windowEnd: MonthDay,
        offsetDays: Long = 0
    ) : FestivalRule(key, windowStart, windowEnd, offsetDays)

    class Solar(
        key: String,
        val siderealLongitude: Double,
        windowStart: MonthDay,
        windowEnd: MonthDay
    ) : FestivalRule(key, windowStart, windowEnd, 0)
}

private fun md(month: Int, day: Int) = MonthDay.of(month, day)

// Tithi indices: 0..13 Shukla 1–14, 14 Purnima, 15..28 Krishna 1–14, 29 Amavasya.
val FESTIVAL_RULES: List<FestivalRule> = listOf(
    FestivalRule.Solar("makar_sankranti", 270.0, md(1, 12), md(1, 17)),
    FestivalRule.Lunar("vasant_panchami", 4, md(1, 22), md(2, 17)),
    FestivalRule.Lunar("maha_shivaratri", 28, md(2, 10), md(3, 12)),
    FestivalRule.Lunar("holi", 14, md(2, 25), md(3, 28), offsetDays = 1),
    FestivalRule.Lunar("ram_navami", 8, md(3, 15), md(4, 20)),
    FestivalRule.Lunar("hanuman_jayanti", 14, md(3, 29), md(4, 27)),
    FestivalRule.Lunar("akshaya_tritiya", 2, md(4, 15), md(5, 15)),
    FestivalRule.Lunar("guru_purnima", 14, md(6, 25), md(7, 25)),
    FestivalRule.Lunar("raksha_bandhan", 14, md(8, 1), md(8, 31)),
    FestivalRule.Lunar("janmashtami", 22, md(8, 13), md(9, 8)),
    FestivalRule.Lunar("ganesh_chaturthi", 3, md(8, 22), md(9, 19)),
    FestivalRule.Lunar("navratri_begin", 0, md(9, 20), md(10, 24)),
    FestivalRule.Lunar("dussehra", 9, md(9, 28), md(10, 28)),
    FestivalRule.Lunar("sharad_purnima", 14, md(9, 28), md(10, 31)),
    FestivalRule.Lunar("karwa_chauth", 18, md(10, 8), md(11, 12)),
    FestivalRule.Lunar("dhanteras", 27, md(10, 15), md(11, 15)),
    FestivalRule.Lunar("diwali", 29, md(10, 15), md(11, 18)),
    FestivalRule.Lunar("bhai_dooj", 1, md(10, 20), md(11, 20)),
    FestivalRule.Lunar("chhath_puja", 5, md(10, 25), md(11, 22)),
    FestivalRule.Lunar("guru_nanak_jayanti", 14, md(11, 1), md(12, 2))
)
