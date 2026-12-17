package com.newrozSoft.rojhejmer.calendar

import com.newrozSoft.rojhejmer.data.DiDirokeDeIroProvider
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KurdishCalendarHelperTest {

    @Test
    fun testNewrozConversion() {
        val fullDate = KurdishCalendarHelper.getFullCalendarDateFromGregorian(2026, 3, 21)
        assertEquals(2726, fullDate.kurdishDate.year)
        assertEquals(1, fullDate.kurdishDate.month)
        assertEquals(1, fullDate.kurdishDate.day)
    }

    @Test
    fun testBeforeNewrozConversion() {
        val fullDate = KurdishCalendarHelper.getFullCalendarDateFromGregorian(2026, 3, 20)
        assertEquals(2725, fullDate.kurdishDate.year)
        assertEquals(12, fullDate.kurdishDate.month)
    }

    @Test
    fun testRoundTripConversion() {
        val jdnOriginal = KurdishCalendarHelper.gregorianToJdn(2026, 5, 15)
        val kDate = KurdishCalendarHelper.jdnToKurdish(jdnOriginal)
        val jdnConverted = KurdishCalendarHelper.kurdishToJdn(kDate.year, kDate.month, kDate.day)
        assertEquals(jdnOriginal, jdnConverted)
    }

    @Test
    fun testAll365DaysHaveEventsInBothLanguages() {
        val allEvents = KurdishEventsProvider.events
        assertTrue(allEvents.size >= 365)

        val monthDays = listOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
        for (m in 1..12) {
            val daysInMonth = monthDays[m - 1]
            for (d in 1..daysInMonth) {
                val dayEvents = KurdishEventsProvider.getEventsForDay(m, d)
                assertTrue("Day ($m, $d) should have at least one event", dayEvents.isNotEmpty())
                for (event in dayEvents) {
                    assertTrue("Sorani title should not be blank", event.titleSorani.isNotBlank())
                    assertTrue("Kurmanji title should not be blank", event.titleKurmanji.isNotBlank())
                    assertTrue("Sorani description should not be blank", event.descriptionSorani.isNotBlank())
                    assertTrue("Kurmanji description should not be blank", event.descriptionKurmanji.isNotBlank())
                }
            }
        }
    }

    @Test
    fun testMassiveHistoricalEventsDatabaseFor365Days() {
        val allHistorical = DiDirokeDeIroProvider.allHistoricalEvents
        assertTrue("Massive historical events database should contain at least 1000 entries", allHistorical.size >= 1000)

        val monthDays = listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        for (m in 1..12) {
            val daysInMonth = monthDays[m - 1]
            for (d in 1..daysInMonth) {
                val dayHistorical = DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(m, d)
                assertTrue("Day ($m, $d) should have historical events", dayHistorical.isNotEmpty())
                for (hEvent in dayHistorical) {
                    assertTrue("Category Sorani should not be blank", hEvent.categorySorani.isNotBlank())
                    assertTrue("Category Kurmanji should not be blank", hEvent.categoryKurmanji.isNotBlank())
                    assertTrue("Sorani text should not be blank", hEvent.textSorani.isNotBlank())
                    assertTrue("Kurmanji text should not be blank", hEvent.textKurmanji.isNotBlank())
                }
            }
        }
    }
}
