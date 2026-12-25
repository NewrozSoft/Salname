package com.newrozSoft.rojhejmer.ui.theme

import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import java.util.Calendar

enum class AppThemeMode(val id: String) {
    AUTO("auto"),
    SPRING("spring"),
    SUMMER("summer"),
    AUTUMN("autumn"),
    WINTER("winter");

    companion object {
        /**
         * Calculates the active season based on the user's current device date.
         * Kurdish/Jalali Solar Calendar Months:
         * 1 (Xakelêve), 2 (Gulan), 3 (Cozerdan) -> SPRING 🌸
         * 4 (Pûşper), 5 (Gelawêj), 6 (Xermanan) -> SUMMER ☀️
         * 7 (Rezber), 8 (Gellarêzan), 9 (Sermawez) -> AUTUMN 🍁
         * 10 (Befranbar), 11 (Rêbendan), 12 (Reşeme) -> WINTER ❄️
         */
        fun getCurrentSeason(): AppThemeMode {
            val cal = Calendar.getInstance()
            val gYear = cal.get(Calendar.YEAR)
            val gMonth = cal.get(Calendar.MONTH) + 1
            val gDay = cal.get(Calendar.DAY_OF_MONTH)
            val (_, kMonth, _) = KurdishCalendarHelper.gregorianToJalali(gYear, gMonth, gDay)

            return when (kMonth) {
                1, 2, 3 -> SPRING
                4, 5, 6 -> SUMMER
                7, 8, 9 -> AUTUMN
                10, 11, 12 -> WINTER
                else -> SPRING
            }
        }
    }

    /**
     * Resolves the actual seasonal theme to apply.
     * If AUTO, derives the season from the user's current device date.
     */
    fun resolveSeason(): AppThemeMode {
        return if (this == AUTO) getCurrentSeason() else this
    }
}
