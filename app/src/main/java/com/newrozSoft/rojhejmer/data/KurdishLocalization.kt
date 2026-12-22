package com.newrozSoft.rojhejmer.data

import com.newrozSoft.rojhejmer.model.LanguageDialect

object KurdishLocalization {

    val soraniMonths = AppLocalization.soraniMonths
    val kurmanjiMonths = AppLocalization.kurmanjiMonths

    val gregorianMonthsSorani = AppLocalization.gregorianMonthsSorani
    val gregorianMonthsKurmanji = AppLocalization.gregorianMonthsKurmanji

    val hijriMonthsSorani = AppLocalization.hijriMonthsSorani
    val hijriMonthsKurmanji = AppLocalization.hijriMonthsKurmanji

    val soraniDaysOfWeek = AppLocalization.soraniDays
    val kurmanjiDaysOfWeek = AppLocalization.kurmanjiDays

    fun getMonthName(month: Int, dialect: LanguageDialect): String {
        return AppLocalization.getKurdishMonthName(month, dialect.toAppLanguage())
    }

    fun getDayOfWeekName(dayOfWeek: Int, dialect: LanguageDialect): String {
        return AppLocalization.getDayOfWeekName(dayOfWeek, dialect.toAppLanguage())
    }

    fun formatNumber(number: Int, dialect: LanguageDialect): String {
        // Always show Latin (Western) digits, regardless of dialect.
        return number.toString()
    }
}
