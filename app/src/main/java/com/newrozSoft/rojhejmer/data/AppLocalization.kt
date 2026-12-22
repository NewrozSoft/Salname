package com.newrozSoft.rojhejmer.data

import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType

object AppLocalization {

    val kurmanjiMonths = listOf(
        "Xakelêve", "Gulan", "Cozerdan", "Pûşper", "Gelawêj", "Xermanan",
        "Rezber", "Gellarêzan", "Sermawez", "Befranbar", "Rêbendan", "Reşeme"
    )

    val soraniMonths = listOf(
        "خاکەلێوە", "گوڵان", "جۆزەردان", "پۆشپەڕ", "گەلاوێژ", "خەرمانان",
        "ڕەزبەر", "گەڵاڕێزان", "سەرماوەز", "بەفرانبار", "ڕێبەندان", "ڕەشەمە"
    )

    val farsiMonthsSorani = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val farsiMonthsKurmanji = listOf(
        "Fervardîn", "Ordîbeheşt", "Xordad", "Tîr", "Mordad", "Şehrîver",
        "Mehr", "Aban", "Azer", "Dey", "Behmen", "Esfend"
    )

    val kurmanjiDays = listOf("Şemî", "Yekşem", "Duşem", "Sêşem", "Çarşem", "Pêncşem", "În")
    val soraniDays = listOf("شەممە", "یەکشەممە", "دووشەممە", "سێشەممە", "چوارشەممە", "پێنجشەممە", "هەینی")

    // Abbreviated weekday names shown in the calendar page header.
    val kurmanjiShortDays = listOf("Şe", "Ye", "Du", "Sê", "Ça", "Pê", "În")
    val soraniShortDays = listOf("ش", "ی", "د", "س", "چ", "پ", "ه")

    val gregorianMonthsSorani = listOf(
        "کانوونی دووەم", "شوبات", "ئادار", "نیسان", "ئایار", "حوزەیران",
        "تەممووز", "ئاب", "ئەیلوول", "تشرینی یەکەم", "تشرینی دووەم", "کانوونی یەکەم"
    )
    val gregorianMonthsKurmanji = listOf(
        "Rêbendan", "Reşemî", "Adar", "Nîsan", "Gulan", "Cuhêran",
        "Tîrmeh", "Tebax", "Îlon", "Cotmeh", "Mijdar", "Kanûn"
    )

    val hijriMonthsSorani = listOf(
        "موحەڕڕەم", "سەفەر", "ڕەبیعولئەووەل", "ڕەبیعولسانی",
        "جومادەلئولا", "جومادەلئاخیڕە", "ڕەجەب", "شەعبان",
        "ڕەمەزان", "شەووال", "زولقەعدە", "زولحیججە"
    )
    val hijriMonthsKurmanji = listOf(
        "Muherem", "Sefer", "Rebîul-Evwel", "Rebîul-Axir",
        "Cemadîul-Ula", "Cemadîul-Axire", "Receb", "Şeban",
        "Remezan", "Şevval", "Zulqede", "Zulhice"
    )

    fun getKurdishMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiMonths[idx]
            AppLanguage.SORANI -> soraniMonths[idx]
        }
    }

    fun getPersianMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> farsiMonthsKurmanji[idx]
            AppLanguage.SORANI -> farsiMonthsSorani[idx]
        }
    }

    fun getMonthName(month: Int, lang: AppLanguage, activeCalendar: ActiveCalendarType = ActiveCalendarType.KURDISH): String {
        return when (activeCalendar) {
            ActiveCalendarType.KURDISH -> getKurdishMonthName(month, lang)
            ActiveCalendarType.PERSIAN -> getPersianMonthName(month, lang)
            ActiveCalendarType.GREGORIAN -> getGregorianMonthName(month, lang)
        }
    }

    fun getGregorianMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> gregorianMonthsKurmanji[idx]
            AppLanguage.SORANI -> gregorianMonthsSorani[idx]
        }
    }

    fun getHijriMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> hijriMonthsKurmanji[idx]
            AppLanguage.SORANI -> hijriMonthsSorani[idx]
        }
    }

    fun getDaysOfWeek(lang: AppLanguage): List<String> {
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiDays
            AppLanguage.SORANI -> soraniDays
        }
    }

    fun getShortDaysOfWeek(lang: AppLanguage): List<String> {
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiShortDays
            AppLanguage.SORANI -> soraniShortDays
        }
    }

    fun getDayOfWeekName(dayOfWeek: Int, lang: AppLanguage): String {
        val idx = dayOfWeek.coerceIn(0, 6)
        return getDaysOfWeek(lang)[idx]
    }

    fun formatNumber(number: Int, lang: AppLanguage): String {
        return formatNumber(number.toString(), lang)
    }

    fun formatNumber(number: Int, digitType: DigitType): String {
        return formatNumber(number.toString(), digitType)
    }

    fun formatNumber(numberStr: String, lang: AppLanguage): String {
        // All app numbers use Latin (Western) digits, regardless of the UI language.
        return formatNumber(numberStr, DigitType.LATIN)
    }

    fun formatNumber(numberStr: String, digitType: DigitType): String {
        if (digitType == DigitType.LATIN) {
            return toLatinDigits(numberStr)
        }
        val easternDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder()
        for (ch in numberStr) {
            if (ch in '0'..'9') {
                sb.append(easternDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Converts any Eastern/Persian digits inside a text string to Latin digits. */
    fun toLatinDigits(text: String): String {
        if (text.none { it in '۰'..'۹' }) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(
                if (ch in '۰'..'۹') ('0'.code + (ch - '۰')).toChar() else ch
            )
        }
        return sb.toString()
    }

    fun getAppTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salnameya Kurdî"
            AppLanguage.SORANI -> "ساڵنامەی کوردی"
        }
    }

    fun getTabCalendar(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salname"
            AppLanguage.SORANI -> "ساڵنامە"
        }
    }

    fun getTabConverter(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Gûhartin"
            AppLanguage.SORANI -> "گۆڕینی بەروار"
        }
    }

    fun getTabEvents(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Bûyer"
            AppLanguage.SORANI -> "بۆنەکان"
        }
    }

    fun getLeapYearLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salê Kebese"
            AppLanguage.SORANI -> "ساڵی کژەت"
        }
    }

    fun getTodayLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Îro"
            AppLanguage.SORANI -> "ئەمڕۆ"
        }
    }

    fun getEventsLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Cejn û Bûyer"
            AppLanguage.SORANI -> "جەژن و بۆنەکان"
        }
    }

    fun getHistoricalLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Di dîrokê de îro"
            AppLanguage.SORANI -> "لە مێژوودا ئەمڕۆ"
        }
    }

    fun getNotesLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Têbînî"
            AppLanguage.SORANI -> "تێبینییەکان"
        }
    }

    fun getCalendarName(calendarType: ActiveCalendarType, lang: AppLanguage): String {
        return when (calendarType) {
            ActiveCalendarType.KURDISH -> when (lang) {
                AppLanguage.KURMANJI -> "Kurdî"
                AppLanguage.SORANI -> "کوردی"
            }
            ActiveCalendarType.PERSIAN -> when (lang) {
                AppLanguage.KURMANJI -> "Şemsî"
                AppLanguage.SORANI -> "شمسی"
            }
            ActiveCalendarType.GREGORIAN -> when (lang) {
                AppLanguage.KURMANJI -> "Zayînî"
                AppLanguage.SORANI -> "زایینی"
            }
        }
    }

    /**
     * Permanent Rule for Date Formatting across all 4 calendars:
     * - Latin / LTR languages (Kurmanji): "Day Month Year (Type)"
     * - Non-Latin / RTL languages (Sorani): "Year Month Day (Type)"
     */
    fun formatDate(
        day: Int,
        monthName: String,
        year: Int,
        typeLabel: String?,
        digits: DigitType,
        lang: AppLanguage
    ): String {
        val dStr = formatNumber(day, digits)
        val yStr = formatNumber(year, digits)
        val typeSuffix = if (!typeLabel.isNullOrBlank()) " ($typeLabel)" else ""
        return if (lang.isRtl) {
            // Non-Latin / RTL (Sorani): Year Month Day (Type)
            "\u2067$yStr $monthName $dStr$typeSuffix\u2069"
        } else {
            // Latin / LTR (Kurmanji): Day Month Year (Type)
            "\u2066$dStr $monthName $yStr$typeSuffix\u2069"
        }
    }

    fun formatKurdishDate(day: Int, month: Int, year: Int, digits: DigitType, lang: AppLanguage, showType: Boolean = true): String {
        val mName = getKurdishMonthName(month, lang)
        val typeLabel = if (showType) getCalendarName(ActiveCalendarType.KURDISH, lang) else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }

    fun formatGregorianDate(day: Int, month: Int, year: Int, digits: DigitType, lang: AppLanguage, showType: Boolean = true): String {
        val mName = getGregorianMonthName(month, lang)
        val typeLabel = if (showType) getCalendarName(ActiveCalendarType.GREGORIAN, lang) else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }

    fun formatPersianDate(day: Int, month: Int, year: Int, digits: DigitType, lang: AppLanguage, showType: Boolean = true): String {
        val mName = getPersianMonthName(month, lang)
        val typeLabel = if (showType) getCalendarName(ActiveCalendarType.PERSIAN, lang) else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }

    fun formatHijriDate(day: Int, month: Int, year: Int, digits: DigitType, lang: AppLanguage, showType: Boolean = true): String {
        val mName = getHijriMonthName(month, lang)
        val typeLabel = if (showType) (if (lang == AppLanguage.KURMANJI) "Hicrî" else "قمری") else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }
}