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

    val farsiMonthsTurkish = listOf(
        "Fervardin", "Ordibeheşt", "Hordad", "Tir", "Mordad", "Şehriver",
        "Mehr", "Aban", "Azer", "Dey", "Behmen", "Esfend"
    )

    val kurmanjiDays = listOf("Şemî", "Yekşem", "Duşem", "Sêşem", "Çarşem", "Pêncşem", "În")
    val soraniDays = listOf("شەممە", "یەکشەممە", "دووشەممە", "سێشەممە", "چوارشەممە", "پێنجشەممە", "هەینی")
    val persianDays = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    val turkishDays = listOf("Cumartesi", "Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma")

    // Abbreviated weekday names shown in the calendar page header.
    val kurmanjiShortDays = listOf("Şe", "Ye", "Du", "Sê", "Ça", "Pê", "În")
    val soraniShortDays = listOf("ش", "ی", "د", "س", "چ", "پ", "ه")
    val persianShortDays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val turkishShortDays = listOf("Cmt", "Paz", "Pzt", "Sal", "Çar", "Per", "Cum")

    val gregorianMonthsSorani = listOf(
        "کانوونی دووەم", "شوبات", "ئادار", "نیسان", "ئایار", "حوزەیران",
        "تەممووز", "ئاب", "ئەیلوول", "تشرینی یەکەم", "تشرینی دووەم", "کانوونی یەکەم"
    )
    val gregorianMonthsKurmanji = listOf(
        "Rêbendan", "Reşemî", "Adar", "Nîsan", "Gulan", "Cuhêran",
        "Tîrmeh", "Tebax", "Îlon", "Cotmeh", "Mijdar", "Kanûn"
    )
    val gregorianMonthsPersian = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "می", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )
    val gregorianMonthsTurkish = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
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
    val hijriMonthsPersian = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی",
        "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذیقعده", "ذیحجه"
    )
    val hijriMonthsTurkish = listOf(
        "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir",
        "Cemaziyelevvel", "Cemaziyelahir", "Recep", "Şaban",
        "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    fun getKurdishMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiMonths[idx]
            AppLanguage.SORANI -> soraniMonths[idx]
            AppLanguage.PERSIAN -> soraniMonths[idx]
            AppLanguage.TURKISH -> kurmanjiMonths[idx]
        }
    }

    fun getPersianMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> farsiMonthsKurmanji[idx]
            AppLanguage.SORANI -> farsiMonthsSorani[idx]
            AppLanguage.PERSIAN -> farsiMonthsSorani[idx]
            AppLanguage.TURKISH -> farsiMonthsTurkish[idx]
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
            AppLanguage.PERSIAN -> gregorianMonthsPersian[idx]
            AppLanguage.TURKISH -> gregorianMonthsTurkish[idx]
        }
    }

    fun getHijriMonthName(month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.KURMANJI -> hijriMonthsKurmanji[idx]
            AppLanguage.SORANI -> hijriMonthsSorani[idx]
            AppLanguage.PERSIAN -> hijriMonthsPersian[idx]
            AppLanguage.TURKISH -> hijriMonthsTurkish[idx]
        }
    }

    fun getDaysOfWeek(lang: AppLanguage): List<String> {
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiDays
            AppLanguage.SORANI -> soraniDays
            AppLanguage.PERSIAN -> persianDays
            AppLanguage.TURKISH -> turkishDays
        }
    }

    fun getShortDaysOfWeek(lang: AppLanguage): List<String> {
        return when (lang) {
            AppLanguage.KURMANJI -> kurmanjiShortDays
            AppLanguage.SORANI -> soraniShortDays
            AppLanguage.PERSIAN -> persianShortDays
            AppLanguage.TURKISH -> turkishShortDays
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
            AppLanguage.PERSIAN -> "سالنامه کردی"
            AppLanguage.TURKISH -> "Kürtçe Takvim"
        }
    }

    fun getTabCalendar(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salname"
            AppLanguage.SORANI -> "ساڵنامە"
            AppLanguage.PERSIAN -> "تقویم"
            AppLanguage.TURKISH -> "Takvim"
        }
    }

    fun getTabConverter(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Guhervana dîrokê"
            AppLanguage.SORANI -> "بەروار گۆڕینەر"
            AppLanguage.PERSIAN -> "تبدیل تاریخ"
            AppLanguage.TURKISH -> "Tarih Dönüştürücü"
        }
    }

    fun getTabEvents(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Bûyer"
            AppLanguage.SORANI -> "بۆنەکان"
            AppLanguage.PERSIAN -> "رویدادها"
            AppLanguage.TURKISH -> "Etkinlikler"
        }
    }

    fun getLeapYearLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salê Kebese"
            AppLanguage.SORANI -> "ساڵی کژەت"
            AppLanguage.PERSIAN -> "سال کبیسه"
            AppLanguage.TURKISH -> "Artık Yıl"
        }
    }

    fun getTodayLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Îro"
            AppLanguage.SORANI -> "ئەمڕۆ"
            AppLanguage.PERSIAN -> "امروز"
            AppLanguage.TURKISH -> "Bugün"
        }
    }

    fun getEventsLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Cejn û Bûyer"
            AppLanguage.SORANI -> "جەژن و بۆنەکان"
            AppLanguage.PERSIAN -> "جشن‌ها و رویدادها"
            AppLanguage.TURKISH -> "Bayramlar ve Etkinlikler"
        }
    }

    fun getHistoricalLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Di dîrokê de îro"
            AppLanguage.SORANI -> "لە مێژوودا ئەمڕۆ"
            AppLanguage.PERSIAN -> "امروز در تاریخ"
            AppLanguage.TURKISH -> "Tarihte Bugün"
        }
    }

    fun getNotesLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Têbînî"
            AppLanguage.SORANI -> "تێبینییەکان"
            AppLanguage.PERSIAN -> "یادداشت‌ها"
            AppLanguage.TURKISH -> "Notlar"
        }
    }

    fun getCalendarName(calendarType: ActiveCalendarType, lang: AppLanguage): String {
        return when (calendarType) {
            ActiveCalendarType.KURDISH -> when (lang) {
                AppLanguage.KURMANJI -> "Kurdî"
                AppLanguage.SORANI -> "کوردی"
                AppLanguage.PERSIAN -> "کردی"
                AppLanguage.TURKISH -> "Kürtçe"
            }
            ActiveCalendarType.PERSIAN -> when (lang) {
                AppLanguage.KURMANJI -> "Şemsî"
                AppLanguage.SORANI -> "شمسی"
                AppLanguage.PERSIAN -> "شمسی"
                AppLanguage.TURKISH -> "Hicri Şemsi"
            }
            ActiveCalendarType.GREGORIAN -> when (lang) {
                AppLanguage.KURMANJI -> "Zayînî"
                AppLanguage.SORANI -> "زایینی"
                AppLanguage.PERSIAN -> "میلادی"
                AppLanguage.TURKISH -> "Miladi"
            }
        }
    }

    /**
     * Permanent Rule for Date Formatting across all 4 calendars:
     * - Latin / LTR languages (Kurmanji, Turkish): "Day Month Year (Type)"
     * - Non-Latin / RTL languages (Sorani, Persian): "Year Month Day (Type)"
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
            // Non-Latin / RTL (Sorani, Persian): Year Month Day (Type)
            "\u2067$yStr $monthName $dStr$typeSuffix\u2069"
        } else {
            // Latin / LTR (Kurmanji, Turkish): Day Month Year (Type)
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
        val typeLabel = if (showType) {
            when (lang) {
                AppLanguage.KURMANJI -> "Hicrî"
                AppLanguage.SORANI -> "قمری"
                AppLanguage.PERSIAN -> "قمری"
                AppLanguage.TURKISH -> "Hicri"
            }
        } else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }
}
