package com.merapanchang.app.panchang

import com.merapanchang.app.data.cityById
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FestivalCalculatorTest {

    private val delhi = cityById("delhi")

    private fun findDate(from: LocalDate, key: String, days: Int = 400): LocalDate {
        val match = FestivalCalculator.upcoming(from, delhi, days = days)
            .firstOrNull { it.key == key }
        assertTrue("no occurrence found for $key from $from", match != null)
        return match!!.date
    }

    @Test
    fun `diwali 2025 is 21 october`() {
        assertEquals(LocalDate.of(2025, 10, 21), findDate(LocalDate.of(2025, 9, 1), "diwali", 120))
    }

    @Test
    fun `dussehra 2025 is 2 october`() {
        assertEquals(LocalDate.of(2025, 10, 2), findDate(LocalDate.of(2025, 9, 1), "dussehra", 90))
    }

    @Test
    fun `holi 2026 is 4 march`() {
        assertEquals(LocalDate.of(2026, 3, 4), findDate(LocalDate.of(2026, 1, 20), "holi", 90))
    }

    @Test
    fun `raksha bandhan 2026 falls on the august full moon`() {
        assertEquals(
            LocalDate.of(2026, 8, 28),
            findDate(LocalDate.of(2026, 7, 1), "raksha_bandhan", 90)
        )
    }

    @Test
    fun `makar sankranti 2026 is mid january`() {
        val date = findDate(LocalDate.of(2025, 12, 20), "makar_sankranti", 60)
        assertTrue(
            "sankranti computed as $date",
            date == LocalDate.of(2026, 1, 14) || date == LocalDate.of(2026, 1, 15)
        )
    }

    @Test
    fun `janmashtami 2026 is early september`() {
        val date = findDate(LocalDate.of(2026, 8, 1), "janmashtami", 60)
        assertTrue(
            "janmashtami computed as $date",
            date in listOf(
                LocalDate.of(2026, 9, 3),
                LocalDate.of(2026, 9, 4),
                LocalDate.of(2026, 9, 5)
            )
        )
    }

    @Test
    fun `every rule resolves within a year`() {
        val occurrences = FestivalCalculator.upcoming(LocalDate.of(2026, 1, 1), delhi, days = 380)
        val keys = occurrences.map { it.key }.toSet()
        for (rule in FESTIVAL_RULES) {
            assertTrue("missing ${rule.key}", rule.key in keys)
        }
        assertEquals(occurrences, occurrences.sortedBy { it.date })
    }
}
