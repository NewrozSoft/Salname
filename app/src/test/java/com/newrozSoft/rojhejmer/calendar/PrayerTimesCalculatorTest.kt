package com.newrozSoft.rojhejmer.calendar

import com.newrozSoft.rojhejmer.data.PrayerAsrMethod
import com.newrozSoft.rojhejmer.data.PrayerCalculationMethod
import com.newrozSoft.rojhejmer.data.PrayerTimesCalculator
import com.newrozSoft.rojhejmer.data.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class PrayerTimesCalculatorTest {

    @Test
    fun testSunnitePrayerTimesCalculationErbil() {
        // Erbil (Hewlêr): Lat 36.19, Lng 44.01, Timezone +3.0
        val times = PrayerTimesCalculator.calculatePrayerTimes(
            year = 2026,
            month = 3,
            day = 21,
            latitude = 36.19,
            longitude = 44.01,
            timeZoneOffsetHours = 3.0,
            method = PrayerCalculationMethod.MWL,
            asrMethod = PrayerAsrMethod.SHAFI_STANDARD
        )

        assertNotNull(times.fajr)
        assertNotNull(times.sunrise)
        assertNotNull(times.dhuhr)
        assertNotNull(times.asr)
        assertNotNull(times.maghrib)
        assertNotNull(times.isha)

        // Verify chronological order: Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha
        assertTrue("Fajr should be before Sunrise", times.fajrDate.before(times.sunriseDate))
        assertTrue("Sunrise should be before Dhuhr", times.sunriseDate.before(times.dhuhrDate))
        assertTrue("Dhuhr should be before Asr", times.dhuhrDate.before(times.asrDate))
        assertTrue("Asr should be before Maghrib", times.asrDate.before(times.maghribDate))
        assertTrue("Maghrib should be before Isha", times.maghribDate.before(times.ishaDate))
    }

    @Test
    fun testAllSunniCalculationMethods() {
        val methods = PrayerCalculationMethod.entries
        for (m in methods) {
            val times = PrayerTimesCalculator.calculatePrayerTimes(
                year = 2026,
                month = 6,
                day = 15,
                latitude = 36.19,
                longitude = 44.01,
                timeZoneOffsetHours = 3.0,
                method = m,
                asrMethod = PrayerAsrMethod.SHAFI_STANDARD
            )

            assertNotNull(times.fajr)
            assertNotNull(times.isha)
            assertTrue("Fajr should be valid time string", times.fajr.contains(":"))
            assertTrue("Isha should be valid time string", times.isha.contains(":"))
        }
    }

    @Test
    fun testNextPrayerInfo() {
        val times = PrayerTimesCalculator.calculatePrayerTimes(
            year = 2026,
            month = 3,
            day = 21,
            latitude = 36.19,
            longitude = 44.01,
            timeZoneOffsetHours = 3.0,
            method = PrayerCalculationMethod.MWL,
            asrMethod = PrayerAsrMethod.SHAFI_STANDARD
        )

        // Mock current time between Dhuhr and Asr
        val mockTime = Date(times.dhuhrDate.time + 30 * 60 * 1000L) // 30 mins after Dhuhr
        val nextInfo = PrayerTimesCalculator.getNextPrayerInfo(times, mockTime)

        assertEquals(PrayerType.ASR, nextInfo.nextPrayer)
        assertTrue("Remaining time should be positive", nextInfo.timeRemainingMillis > 0)
        assertTrue("Formatted remaining should not be blank", nextInfo.formattedRemaining.isNotBlank())
    }

    @Test
    fun testKurdishCitiesDatabaseAndPrayerTimes() {
        val allCities = com.newrozSoft.rojhejmer.data.KurdishCitiesDatabase.cities
        assertTrue("Database should contain all Kurdish cities across the 4 provinces", allCities.size >= 40)

        for (c in allCities) {
            val pTimes = PrayerTimesCalculator.calculatePrayerTimes(
                year = 2026,
                month = 4,
                day = 1,
                latitude = c.latitude,
                longitude = c.longitude,
                timeZoneOffsetHours = 3.5,
                method = PrayerCalculationMethod.MWL,
                asrMethod = PrayerAsrMethod.SHAFI_STANDARD
            )
            assertNotNull("Fajr should not be null for ${c.namePersian}", pTimes.fajr)
            assertNotNull("Dhuhr should not be null for ${c.namePersian}", pTimes.dhuhr)
            assertTrue("Fajr before Sunrise for ${c.namePersian}", pTimes.fajrDate.before(pTimes.sunriseDate))
        }
    }

    @Test
    fun testPrintUrmiaPrayerTimes() {
        val mwlTimes = PrayerTimesCalculator.calculatePrayerTimes(
            year = 2026,
            month = 4,
            day = 1,
            latitude = 37.5527,
            longitude = 45.0766,
            timeZoneOffsetHours = 3.5,
            method = PrayerCalculationMethod.MWL,
            asrMethod = PrayerAsrMethod.SHAFI_STANDARD
        )

        val tehranTimes = PrayerTimesCalculator.calculatePrayerTimes(
            year = 2026,
            month = 4,
            day = 1,
            latitude = 37.5527,
            longitude = 45.0766,
            timeZoneOffsetHours = 3.5,
            method = PrayerCalculationMethod.TEHRAN,
            asrMethod = PrayerAsrMethod.SHAFI_STANDARD
        )

        println("Urmia MWL Times: Fajr=${mwlTimes.fajr}, Sunrise=${mwlTimes.sunrise}, Dhuhr=${mwlTimes.dhuhr}, Asr=${mwlTimes.asr}, Maghrib=${mwlTimes.maghrib}, Isha=${mwlTimes.isha}")
        println("Urmia Tehran Times: Fajr=${tehranTimes.fajr}, Sunrise=${tehranTimes.sunrise}, Dhuhr=${tehranTimes.dhuhr}, Asr=${tehranTimes.asr}, Maghrib=${tehranTimes.maghrib}, Isha=${tehranTimes.isha}")

        assertNotNull(mwlTimes.dhuhr)
        assertNotNull(tehranTimes.dhuhr)
    }

    @Test
    fun testUrmiaWinterPrayerTimes() {
        val winterTimes = PrayerTimesCalculator.calculatePrayerTimes(
            year = 2026,
            month = 1,
            day = 10,
            latitude = 37.5527,
            longitude = 45.0766,
            timeZoneOffsetHours = 3.5,
            method = PrayerCalculationMethod.MWL,
            asrMethod = PrayerAsrMethod.SHAFI_STANDARD
        )
        println("Urmia Winter Times (Jan 10): Fajr=${winterTimes.fajr}, Sunrise=${winterTimes.sunrise}, Dhuhr=${winterTimes.dhuhr}, Asr=${winterTimes.asr}, Maghrib=${winterTimes.maghrib}, Isha=${winterTimes.isha}")
    }
}
