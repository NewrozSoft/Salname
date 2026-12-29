package com.newrozSoft.rojhejmer.data

import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerCalculationMethod(
    val code: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int = 0,
    val maghribAngle: Double = 0.0 // 0.0 means Sunset
) {
    MWL("mwl", 18.0, 17.0),                   // Muslim World League - Standard Sunni
    MAKKAH("makkah", 18.5, 0.0, 90),           // Umm al-Qura University, Makkah
    EGYPTIAN("egyptian", 19.5, 17.5),         // Egyptian General Authority of Survey
    DIYANET("diyanet", 18.0, 17.0),           // Diyanet İşleri Başkanlığı (Turkey)
    KARACHI("karachi", 18.0, 18.0),            // University of Islamic Sciences, Karachi
    TEHRAN("tehran", 17.7, 14.0, 0, 4.5),     // Institute of Geophysics, Tehran
    ISNA("isna", 15.0, 15.0)                  // ISNA
}

enum class PrayerAsrMethod(val shadowFactor: Double) {
    SHAFI_STANDARD(1.0), // Shafi'i, Maliki, Hanbali (Standard Sunni)
    HANAFI(2.0)          // Hanafi
}

enum class HighLatitudeRule {
    MIDDLE_OF_NIGHT,
    ONE_SEVENTH,
    ANGLE_BASED
}

enum class PrayerType {
    FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA
}

data class PrayerTimes(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val fajrDate: Date,
    val sunriseDate: Date,
    val dhuhrDate: Date,
    val asrDate: Date,
    val maghribDate: Date,
    val ishaDate: Date,
    val fromTable: Boolean = false
)

data class NextPrayerInfo(
    val nextPrayer: PrayerType,
    val timeRemainingMillis: Long,
    val formattedRemaining: String
)

object PrayerTimesCalculator {

    fun calculatePrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone = TimeZone.getDefault(),
        // The offset of the requested date, not of today, so daylight saving is right.
        timeZoneOffsetHours: Double = Calendar.getInstance(timeZone).run {
            set(year, month - 1, day, 12, 0)
            timeZone.getOffset(timeInMillis) / 3600000.0
        },
        method: PrayerCalculationMethod = PrayerCalculationMethod.MWL,
        asrMethod: PrayerAsrMethod = PrayerAsrMethod.SHAFI_STANDARD,
        highLatRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        fajrOffsetMinutes: Int = 0,
        dhuhrOffsetMinutes: Int = 0,
        asrOffsetMinutes: Int = 0,
        maghribOffsetMinutes: Int = 0,
        ishaOffsetMinutes: Int = 0
    ): PrayerTimes {
        // Compute base Julian Day at 0h UT
        val julianDayBase = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        // Initial estimates for times (local hours)
        var tFajr = 5.0
        var tSunrise = 6.0
        var tDhuhr = 12.0
        var tAsr = 15.0
        var tSunset = 18.0
        var tMaghrib = 18.0
        var tIsha = 19.5

        // Two iterations of PrayTimes.js algorithm to refine times based on sun position at each prayer time
        repeat(2) {
            // Dhuhr
            val sunDhuhr = sunPosition(julianDayBase + tDhuhr / 24.0)
            tDhuhr = fixHour(12.0 + timeZoneOffsetHours - (longitude / 15.0) - sunDhuhr.second)

            // Sunrise & Sunset
            val sunSunrise = sunPosition(julianDayBase + tSunrise / 24.0)
            val sunriseHA = hourAngle(-0.8333, latitude, sunSunrise.first)
            tSunrise = fixHour(tDhuhr - sunriseHA / 15.0)

            val sunSunset = sunPosition(julianDayBase + tSunset / 24.0)
            val sunsetHA = hourAngle(-0.8333, latitude, sunSunset.first)
            tSunset = fixHour(tDhuhr + sunsetHA / 15.0)

            // Maghrib
            tMaghrib = if (method.maghribAngle > 0.0) {
                val sunMaghrib = sunPosition(julianDayBase + tMaghrib / 24.0)
                val maghribHA = hourAngle(-method.maghribAngle, latitude, sunMaghrib.first)
                fixHour(tDhuhr + maghribHA / 15.0)
            } else {
                tSunset
            }

            // Fajr
            val sunFajr = sunPosition(julianDayBase + tFajr / 24.0)
            val fajrHA = hourAngle(-method.fajrAngle, latitude, sunFajr.first)
            tFajr = fixHour(tDhuhr - fajrHA / 15.0)

            // Isha
            if (method.ishaIntervalMinutes > 0) {
                tIsha = fixHour(tMaghrib + method.ishaIntervalMinutes / 60.0)
            } else {
                val sunIsha = sunPosition(julianDayBase + tIsha / 24.0)
                val ishaHA = hourAngle(-method.ishaAngle, latitude, sunIsha.first)
                tIsha = fixHour(tDhuhr + ishaHA / 15.0)
            }

            // Asr
            val sunAsr = sunPosition(julianDayBase + tAsr / 24.0)
            val asrAngleRad = atan(1.0 / (asrMethod.shadowFactor + tan(Math.toRadians(abs(latitude - sunAsr.first)))))
            val asrAngleDeg = Math.toDegrees(asrAngleRad)
            val asrHA = hourAngle(asrAngleDeg, latitude, sunAsr.first)
            tAsr = fixHour(tDhuhr + asrHA / 15.0)
        }

        // Apply High Latitude rules if needed
        val nightDuration = fixHour(tSunrise - tSunset + 24.0)
        val fajrHA = hourAngle(-method.fajrAngle, latitude, sunPosition(julianDayBase + tFajr / 24.0).first)
        if (fajrHA == 0.0 || fajrHA == 180.0) {
            val portion = nightPortion(highLatRule, method.fajrAngle, nightDuration)
            tFajr = fixHour(tSunrise - portion)
        }
        if (method.ishaIntervalMinutes <= 0) {
            val ishaHA = hourAngle(-method.ishaAngle, latitude, sunPosition(julianDayBase + tIsha / 24.0).first)
            if (ishaHA == 0.0 || ishaHA == 180.0) {
                val portion = nightPortion(highLatRule, method.ishaAngle, nightDuration)
                tIsha = fixHour(tSunset + portion)
            }
        }

        // Apply manual offsets
        val fajrFinal = fixHour(tFajr + fajrOffsetMinutes / 60.0)
        val sunriseFinal = tSunrise
        val dhuhrFinal = fixHour(tDhuhr + dhuhrOffsetMinutes / 60.0)
        val asrFinal = fixHour(tAsr + asrOffsetMinutes / 60.0)
        val maghribFinal = fixHour(tMaghrib + maghribOffsetMinutes / 60.0)
        val ishaFinal = fixHour(tIsha + ishaOffsetMinutes / 60.0)

        val fajrDate = hoursToDate(year, month, day, fajrFinal, timeZone)
        val sunriseDate = hoursToDate(year, month, day, sunriseFinal, timeZone)
        val dhuhrDate = hoursToDate(year, month, day, dhuhrFinal, timeZone)
        val asrDate = hoursToDate(year, month, day, asrFinal, timeZone)
        val maghribDate = hoursToDate(year, month, day, maghribFinal, timeZone)
        val ishaDate = hoursToDate(year, month, day, ishaFinal, timeZone)

        return PrayerTimes(
            fajr = formatTime(fajrFinal),
            sunrise = formatTime(sunriseFinal),
            dhuhr = formatTime(dhuhrFinal),
            asr = formatTime(asrFinal),
            maghrib = formatTime(maghribFinal),
            isha = formatTime(ishaFinal),
            fajrDate = fajrDate,
            sunriseDate = sunriseDate,
            dhuhrDate = dhuhrDate,
            asrDate = asrDate,
            maghribDate = maghribDate,
            ishaDate = ishaDate
        )
    }

    fun getNextPrayerInfo(prayerTimes: PrayerTimes, currentTime: Date = Date()): NextPrayerInfo {
        val times = listOf(
            PrayerType.FAJR to prayerTimes.fajrDate,
            PrayerType.SUNRISE to prayerTimes.sunriseDate,
            PrayerType.DHUHR to prayerTimes.dhuhrDate,
            PrayerType.ASR to prayerTimes.asrDate,
            PrayerType.MAGHRIB to prayerTimes.maghribDate,
            PrayerType.ISHA to prayerTimes.ishaDate
        )

        val next = times.firstOrNull { it.second.after(currentTime) }

        val remainingMillis: Long
        val nextType: PrayerType

        if (next != null) {
            nextType = next.first
            remainingMillis = next.second.time - currentTime.time
        } else {
            nextType = PrayerType.FAJR
            val cal = Calendar.getInstance().apply {
                time = prayerTimes.fajrDate
                add(Calendar.DAY_OF_YEAR, 1)
            }
            remainingMillis = (cal.timeInMillis - currentTime.time).coerceAtLeast(0L)
        }

        val totalSecs = remainingMillis / 1000
        val hours = totalSecs / 3600
        val minutes = (totalSecs % 3600) / 60
        val seconds = totalSecs % 60

        val formatted = if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }

        return NextPrayerInfo(
            nextPrayer = nextType,
            timeRemainingMillis = remainingMillis,
            formattedRemaining = formatted
        )
    }

    private fun nightPortion(rule: HighLatitudeRule, angle: Double, nightDuration: Double): Double {
        return when (rule) {
            HighLatitudeRule.MIDDLE_OF_NIGHT -> nightDuration / 2.0
            HighLatitudeRule.ONE_SEVENTH -> nightDuration / 7.0
            HighLatitudeRule.ANGLE_BASED -> (angle / 60.0) * nightDuration
        }
    }

    private fun hourAngle(angle: Double, latitude: Double, declination: Double): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(declination)
        val angleRad = Math.toRadians(angle)

        val cosH = (sin(angleRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))

        return if (cosH > 1.0) {
            0.0
        } else if (cosH < -1.0) {
            180.0
        } else {
            Math.toDegrees(acos(cosH))
        }
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2.0 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val declination = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))

        var eqTime = (q / 15.0) - fixHour(ra)
        while (eqTime > 12.0) eqTime -= 24.0
        while (eqTime < -12.0) eqTime += 24.0

        return Pair(declination, eqTime)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(angle: Double): Double {
        val a = angle % 360.0
        return if (a < 0) a + 360.0 else a
    }

    private fun fixHour(hour: Double): Double {
        val h = hour % 24.0
        return if (h < 0) h + 24.0 else h
    }

    private fun hoursToDate(year: Int, month: Int, day: Int, hours: Double, zone: TimeZone): Date {
        val cal = Calendar.getInstance(zone)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, day)

        val totalMinutes = Math.round(hours * 60.0).toInt()
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val s = 0

        cal.set(Calendar.HOUR_OF_DAY, h)
        cal.set(Calendar.MINUTE, m)
        cal.set(Calendar.SECOND, s)
        cal.set(Calendar.MILLISECOND, 0)

        return cal.time
    }

    private fun formatTime(hours: Double): String {
        val totalMinutes = Math.round(hours * 60.0).toInt()
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun formatDbTimeWithOffset(timeStr: String, offsetMinutes: Int): String {
        if (offsetMinutes == 0) return timeStr
        val parts = timeStr.split(":")
        var h = if (parts.isNotEmpty()) parts[0].toIntOrNull() ?: 0 else 0
        var m = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0
        val totalMinutes = (h * 60 + m + offsetMinutes + 1440) % 1440
        h = totalMinutes / 60
        m = totalMinutes % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun parseDbTimeToDate(year: Int, month: Int, day: Int, timeStr: String, offsetMinutes: Int = 0, zone: TimeZone = TimeZone.getDefault()): Date {
        val parts = timeStr.split(":")
        var h = if (parts.isNotEmpty()) parts[0].toIntOrNull() ?: 0 else 0
        var m = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0
        
        // apply offset
        val totalMinutes = h * 60 + m + offsetMinutes
        h = (totalMinutes / 60) % 24
        m = totalMinutes % 60

        val cal = Calendar.getInstance(zone)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, day)
        cal.set(Calendar.HOUR_OF_DAY, h)
        cal.set(Calendar.MINUTE, m)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }
}
