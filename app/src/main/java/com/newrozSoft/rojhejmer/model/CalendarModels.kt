package com.newrozSoft.rojhejmer.model

import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization

enum class ActiveCalendarType(val id: String) {
    KURDISH("kurdish"),
    PERSIAN("persian"),
    GREGORIAN("gregorian")
}

enum class DigitType(val id: String) {
    EASTERN("eastern"), // ۰۱۲۳۴۵۶۷۸۹
    LATIN("latin")      // 0123456789
}

enum class LanguageDialect(val code: String, val displayName: String, val isRtl: Boolean) {
    SORANI("ckb", "سۆرانی", true),
    KURMANJI("kmr", "Kurmancî", false),
    PERSIAN("fa", "فارسی", true),
    TURKISH("tr", "Türkçe", false);

    fun toAppLanguage(): AppLanguage {
        return when (this) {
            SORANI -> AppLanguage.SORANI
            KURMANJI -> AppLanguage.KURMANJI
            PERSIAN -> AppLanguage.PERSIAN
            TURKISH -> AppLanguage.TURKISH
        }
    }
}

data class KurdishDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class PersianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class FullCalendarDate(
    val kurdishDate: KurdishDate,
    val persianDate: PersianDate,
    val gregorianDate: GregorianDate,
    val hijriDate: HijriDate,
    val dayOfWeek: Int, // 0 = Saturday (Şemî/شنبه), ..., 6 = Friday (În/جمعه)
    val jdn: Long
)

enum class EventCategory(val id: String) {
    HISTORICAL("historical"),
    KURDISH("kurdish"),
    GLOBAL("global"),
    BIRTH("birth"),
    DEATH("death"),
    HOLIDAY("holiday")
}

data class KurdishEvent(
    val id: String,
    val month: Int, // Kurdish month (1..12)
    val day: Int,   // Kurdish day
    val titleSorani: String,
    val titleKurmanji: String,
    val descriptionSorani: String = "",
    val descriptionKurmanji: String = "",
    val isHoliday: Boolean = false,
    val category: EventCategory = EventCategory.KURDISH
)

data class HistoricalEvent(
    val id: String,
    val month: Int, // Gregorian month (1..12)
    val day: Int,   // Gregorian day (1..31)
    val categorySorani: String = "ڕووداوەکان",
    val categoryKurmanji: String = "Bûyer",
    val textSorani: String,
    val textKurmanji: String,
    val category: EventCategory = EventCategory.HISTORICAL
) {
    fun getCategoryName(lang: AppLanguage): String {
        return AppLocalization.getHistoricalCategoryName(categorySorani, categoryKurmanji, lang)
    }

    fun getText(lang: AppLanguage): String {
        return if (lang.isRtl) textSorani else textKurmanji
    }
}

data class UserNote(
    val id: String,
    val kurdishYear: Int,
    val kurdishMonth: Int,
    val kurdishDay: Int,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
