package com.newrozSoft.rojhejmer.calendar

import com.newrozSoft.rojhejmer.model.FullCalendarDate
import com.newrozSoft.rojhejmer.model.GregorianDate
import com.newrozSoft.rojhejmer.model.HijriDate
import com.newrozSoft.rojhejmer.model.KurdishDate
import com.newrozSoft.rojhejmer.model.PersianDate

object KurdishCalendarHelper {

    // Kurdish Year = Jalali (Solar Hijri) Year + 1321
    const val KURDISH_JALALI_OFFSET = 1321

    /**
     * User correction for the tabular Hijri calendar, to match local moon sighting.
     * Loaded from preferences in SalnameApp, so widgets and receivers see it too.
     */
    @Volatile
    var hijriOffsetDays: Int = 0

    /**
     * Converts Gregorian date to Jalali (Solar Hijri) date (jy, jm, jd).
     */
    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int): Triple<Int, Int, Int> {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy = gYear - 1600
        val gm = gMonth - 1
        val gd = gDay - 1

        var gDayNo = 365L * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
        gDayNo += gDaysInMonth[gm] + gd
        if (gm > 1 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) {
            gDayNo++
        }

        val jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        val jDayNoRem = jDayNo % 12053
        var jy = 979 + 33 * jNp + 4 * (jDayNoRem / 1461)

        var jDayInCycle = jDayNoRem % 1461
        if (jDayInCycle >= 366) {
            jy += (jDayInCycle - 1) / 365
            jDayInCycle = (jDayInCycle - 1) % 365
        }

        val jm: Int
        val jd: Int
        if (jDayInCycle < 186) {
            jm = 1 + (jDayInCycle / 31).toInt()
            jd = 1 + (jDayInCycle % 31).toInt()
        } else {
            jm = 7 + ((jDayInCycle - 186) / 30).toInt()
            jd = 1 + ((jDayInCycle - 186) % 30).toInt()
        }

        return Triple(jy.toInt(), jm, jd)
    }

    /**
     * Converts Jalali (Solar Hijri) date to Gregorian date.
     */
    fun jalaliToGregorian(jYear: Int, jMonth: Int, jDay: Int): GregorianDate {
        val jy = jYear - 979
        val jm = jMonth - 1
        val jd = jDay - 1

        var jDayNo = 365L * jy + (jy / 33) * 8 + (jy % 33 + 3) / 4
        jDayNo += if (jm < 6) jm * 31 else jm * 30 + 6
        jDayNo += jd

        val gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        var gDayNoRem = gDayNo % 146097

        var leap = true
        if (gDayNoRem >= 36525) {
            gDayNoRem--
            gy += 100 * (gDayNoRem / 36524)
            gDayNoRem %= 36524

            if (gDayNoRem >= 365) {
                gDayNoRem++
            } else {
                leap = false
            }
        }

        gy += 4 * (gDayNoRem / 1461)
        gDayNoRem %= 1461

        if (gDayNoRem >= 366) {
            leap = false
            gDayNoRem--
            gy += gDayNoRem / 365
            gDayNoRem %= 365
        }

        val gDaysInMonth = if (leap) {
            intArrayOf(0, 31, 60, 91, 121, 152, 182, 213, 244, 274, 305, 335, 366)
        } else {
            intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334, 365)
        }

        var gm = 0
        while (gm < 12 && gDayNoRem >= gDaysInMonth[gm + 1]) {
            gm++
        }
        val gd = gDayNoRem - gDaysInMonth[gm] + 1

        return GregorianDate(gy.toInt(), gm + 1, gd.toInt())
    }

    /**
     * Converts Gregorian date to Julian Day Number (JDN)
     */
    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045
    }

    /**
     * Converts Julian Day Number (JDN) to Gregorian date
     */
    fun jdnToGregorian(jdn: Long): GregorianDate {
        val l = jdn + 68569
        val n = (4 * l) / 146097
        val l1 = l - (146097 * n + 3) / 4
        val i = (4000 * (l1 + 1)) / 1464001
        val l2 = l1 - (1461 * i) / 4 + 31
        val j = (80 * l2) / 2447
        val day = (l2 - (2447 * j) / 80).toInt()
        val l3 = j / 11
        val month = (j + 2 - 12 * l3).toInt()
        val year = (100 * (n - 49) + i + l3).toInt()
        return GregorianDate(year, month, day)
    }

    /**
     * Check if a Jalali (Solar Hijri / Persian / Kurdish) year is a leap year.
     */
    fun isJalaliLeapYear(jy: Int): Boolean {
        val r = jy % 33
        return r == 1 || r == 5 || r == 9 || r == 13 || r == 17 || r == 22 || r == 26 || r == 30
    }

    /**
     * Check if a Gregorian year is a leap year.
     */
    fun isGregorianLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    /**
     * Returns the number of days in a given Kurdish or Persian (Jalali) month.
     * Months 1..6 have 31 days.
     * Months 7..11 have 30 days.
     * Month 12 has 29 days in normal years, 30 days in leap years.
     */
    fun getJalaliMonthDays(jalaliYear: Int, month: Int): Int {
        if (month in 1..6) return 31
        if (month in 7..11) return 30
        if (month == 12) {
            return if (isJalaliLeapYear(jalaliYear)) 30 else 29
        }
        return 30
    }

    fun getKurdishMonthDays(kurdishYear: Int, month: Int): Int {
        return getJalaliMonthDays(kurdishYear - KURDISH_JALALI_OFFSET, month)
    }

    fun getGregorianMonthDays(gregorianYear: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isGregorianLeapYear(gregorianYear)) 29 else 28
            else -> 30
        }
    }

    /**
     * Converts Kurdish Date to JDN.
     */
    fun kurdishToJdn(kurdishYear: Int, month: Int, day: Int): Long {
        val jalaliYear = kurdishYear - KURDISH_JALALI_OFFSET
        val gDate = jalaliToGregorian(jalaliYear, month, day)
        return gregorianToJdn(gDate.year, gDate.month, gDate.day)
    }

    /**
     * Converts Persian (Jalali) Date to JDN.
     */
    fun persianToJdn(persianYear: Int, month: Int, day: Int): Long {
        val gDate = jalaliToGregorian(persianYear, month, day)
        return gregorianToJdn(gDate.year, gDate.month, gDate.day)
    }

    /**
     * Converts JDN to Kurdish Date.
     */
    fun jdnToKurdish(jdn: Long): KurdishDate {
        val gDate = jdnToGregorian(jdn)
        val (jy, jm, jd) = gregorianToJalali(gDate.year, gDate.month, gDate.day)
        val kurdishYear = jy + KURDISH_JALALI_OFFSET
        return KurdishDate(kurdishYear, jm, jd)
    }

    /**
     * Converts JDN to Persian Date.
     */
    fun jdnToPersian(jdn: Long): PersianDate {
        val gDate = jdnToGregorian(jdn)
        val (jy, jm, jd) = gregorianToJalali(gDate.year, gDate.month, gDate.day)
        return PersianDate(jy, jm, jd)
    }

    /**
     * Converts JDN to Lunar Hijri date.
     */
    fun jdnToHijri(jdn: Long): HijriDate {
        val l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        val l1 = l - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l2) / 709
        val d = l2 - (709 * m) / 24
        val y = 30 * n + j - 30
        return HijriDate(y.toInt(), m.toInt(), d.toInt())
    }

    /**
     * Gets full calendar info for a given JDN.
     * Day of week: 0 = Saturday (شەممە / Şemî / شنبه), ..., 6 = Friday (هەینی / În / جمعه).
     */
    fun getFullCalendarDateFromJdn(jdn: Long): FullCalendarDate {
        val kDate = jdnToKurdish(jdn)
        val pDate = jdnToPersian(jdn)
        val gDate = jdnToGregorian(jdn)
        val hDate = jdnToHijri(jdn + hijriOffsetDays)
        val dow = ((jdn + 2) % 7).toInt() // 0 = Saturday, 1 = Sunday, ..., 6 = Friday
        return FullCalendarDate(kDate, pDate, gDate, hDate, dow, jdn)
    }

    fun getFullCalendarDateFromGregorian(year: Int, month: Int, day: Int): FullCalendarDate {
        val jdn = gregorianToJdn(year, month, day)
        return getFullCalendarDateFromJdn(jdn)
    }

    fun getFullCalendarDateFromKurdish(year: Int, month: Int, day: Int): FullCalendarDate {
        val jdn = kurdishToJdn(year, month, day)
        return getFullCalendarDateFromJdn(jdn)
    }

    fun getFullCalendarDateFromPersian(year: Int, month: Int, day: Int): FullCalendarDate {
        val jdn = persianToJdn(year, month, day)
        return getFullCalendarDateFromJdn(jdn)
    }
}
