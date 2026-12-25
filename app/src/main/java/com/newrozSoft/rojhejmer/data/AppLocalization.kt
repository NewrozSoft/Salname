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
            AppLanguage.SORANI -> "گۆڕینی بەروار"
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

    fun getHistoricalCategoryName(categorySorani: String, categoryKurmanji: String, lang: AppLanguage): String {
        val soraniClean = categorySorani.trim()
        val kurmanjiClean = categoryKurmanji.trim()

        return when {
            soraniClean.contains("ڕووداو") || kurmanjiClean.equals("Bûyer", ignoreCase = true) -> when (lang) {
                AppLanguage.KURMANJI -> "Bûyer"
                AppLanguage.SORANI -> "ڕووداوەکان"
                AppLanguage.PERSIAN -> "رویدادها"
                AppLanguage.TURKISH -> "Olaylar"
            }
            soraniClean.contains("لەدایکبوون") || kurmanjiClean.startsWith("Jidayîk", ignoreCase = true) || kurmanjiClean.startsWith("Jidayik", ignoreCase = true) -> when (lang) {
                AppLanguage.KURMANJI -> "Jidayîkbûn"
                AppLanguage.SORANI -> "لەدایکبوون"
                AppLanguage.PERSIAN -> "زادروزها"
                AppLanguage.TURKISH -> "Doğumlar"
            }
            soraniClean.contains("کۆچی") || soraniClean.contains("مردن") || kurmanjiClean.equals("Mirin", ignoreCase = true) -> when (lang) {
                AppLanguage.KURMANJI -> "Mirin"
                AppLanguage.SORANI -> "کۆچی دوایی"
                AppLanguage.PERSIAN -> "درگذشت‌ها"
                AppLanguage.TURKISH -> "Vefatlar"
            }
            soraniClean.contains("بۆنە") || kurmanjiClean.contains("taybet", ignoreCase = true) -> when (lang) {
                AppLanguage.KURMANJI -> "Bûyerên Taybet"
                AppLanguage.SORANI -> "بۆنە و ڕۆژە تایبەتەکان"
                AppLanguage.PERSIAN -> "مناسبت‌ها و روزهای خاص"
                AppLanguage.TURKISH -> "Özel Günler"
            }
            else -> when (lang) {
                AppLanguage.KURMANJI -> kurmanjiClean.ifEmpty { "Bûyer" }
                AppLanguage.SORANI -> soraniClean.ifEmpty { "ڕووداوەکان" }
                AppLanguage.PERSIAN -> soraniClean.ifEmpty { "رویدادها" }
                AppLanguage.TURKISH -> kurmanjiClean.ifEmpty { "Olaylar" }
            }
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
     * - Non-Latin / RTL languages (Sorani, Persian): "Day Month Year (Type)"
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
            // Non-Latin / RTL (Sorani, Persian): Day Month Year (Type)
            // RLE…PDF (legacy embeddings) are supported by Android notification/View
            // text renderers where Unicode isolates (RLI…PDI) may be ignored.
            "\u202B$dStr $monthName $yStr$typeSuffix\u202C"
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
                AppLanguage.SORANI -> "کۆچی"
                AppLanguage.PERSIAN -> "قمری"
                AppLanguage.TURKISH -> "Hicri"
            }
        } else null
        return formatDate(day, mName, year, typeLabel, digits, lang)
    }

    // --- Prayer Times Localization ---

    fun getPrayerTimesTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Demên nimêjê"
            AppLanguage.SORANI -> "کاتەکانی نوێژ"
            AppLanguage.PERSIAN -> "اوقات شرعی"
            AppLanguage.TURKISH -> "Namaz Vakitleri"
        }
    }

    fun getPrayerName(type: PrayerType, lang: AppLanguage): String {
        return when (type) {
            PrayerType.FAJR -> when (lang) {
                AppLanguage.KURMANJI -> "Berbang"
                AppLanguage.SORANI -> "بەیانی"
                AppLanguage.PERSIAN -> "اذان صبح"
                AppLanguage.TURKISH -> "İmsak"
            }
            PrayerType.SUNRISE -> when (lang) {
                AppLanguage.KURMANJI -> "Rojhilatin"
                AppLanguage.SORANI -> "ڕۆژهەڵاتن"
                AppLanguage.PERSIAN -> "طلوع آفتاب"
                AppLanguage.TURKISH -> "Güneş"
            }
            PrayerType.DHUHR -> when (lang) {
                AppLanguage.KURMANJI -> "Nîvro"
                AppLanguage.SORANI -> "نیوەڕۆ"
                AppLanguage.PERSIAN -> "اذان ظهر"
                AppLanguage.TURKISH -> "Öğle"
            }
            PrayerType.ASR -> when (lang) {
                AppLanguage.KURMANJI -> "Êvar"
                AppLanguage.SORANI -> "عەسر"
                AppLanguage.PERSIAN -> "اذان عصر"
                AppLanguage.TURKISH -> "İkindi"
            }
            PrayerType.MAGHRIB -> when (lang) {
                AppLanguage.KURMANJI -> "Mexrib"
                AppLanguage.SORANI -> "مەغریب"
                AppLanguage.PERSIAN -> "اذان مغرب"
                AppLanguage.TURKISH -> "Akşam"
            }
            PrayerType.ISHA -> when (lang) {
                AppLanguage.KURMANJI -> "Îşa"
                AppLanguage.SORANI -> "عیشا"
                AppLanguage.PERSIAN -> "اذان عشاء"
                AppLanguage.TURKISH -> "Yatsı"
            }
        }
    }

    fun getCalculationMethodName(method: PrayerCalculationMethod, lang: AppLanguage): String {
        return when (method) {
            PrayerCalculationMethod.MWL -> when (lang) {
                AppLanguage.KURMANJI -> "Rabiteta Cîhana Îslamî (MWL - Ahl el-Sunne)"
                AppLanguage.SORANI -> "رابطة العالم الإسلامي (MWL - ئەهل سوننەت)"
                AppLanguage.PERSIAN -> "رابطة العالم الإسلامي (MWL - استاندارد اهل سنت)"
                AppLanguage.TURKISH -> "Müslüman Dünya Ligi (MWL - Sünni)"
            }
            PrayerCalculationMethod.MAKKAH -> when (lang) {
                AppLanguage.KURMANJI -> "Zankoya Um al-Qura (Makkah)"
                AppLanguage.SORANI -> "زانکۆی ئوم ئەلقورا (مەککەی مکڕڕەمە)"
                AppLanguage.PERSIAN -> "جامعة أم القرى (مکه مکرمه)"
                AppLanguage.TURKISH -> "Ümmül Kurra Üniversitesi (Mekke)"
            }
            PrayerCalculationMethod.EGYPTIAN -> when (lang) {
                AppLanguage.KURMANJI -> "Desteya Giştî ya Misrê"
                AppLanguage.SORANI -> "دەستەی گشتی رووپێوی میسر"
                AppLanguage.PERSIAN -> "الهيئة المصرية العامة للمساحة (مصر)"
                AppLanguage.TURKISH -> "Mısır Genel Araştırma Kurumu"
            }
            PrayerCalculationMethod.DIYANET -> when (lang) {
                AppLanguage.KURMANJI -> "Serokatiya Karên Dînî (Diyanet)"
                AppLanguage.SORANI -> "سەرۆکایەتی کاروباری ئایینی (دیانەت)"
                AppLanguage.PERSIAN -> "ریاست امور دینی ترکیه (دیانت)"
                AppLanguage.TURKISH -> "Diyanet İşleri Başkanlığı"
            }
            PrayerCalculationMethod.KARACHI -> when (lang) {
                AppLanguage.KURMANJI -> "Zankoya Zanistên Îslamî ya Karachî"
                AppLanguage.SORANI -> "زانکۆی زانستە ئیسلامییەکان (کراچی)"
                AppLanguage.PERSIAN -> "دانشگاه علوم اسلامی کراچی"
                AppLanguage.TURKISH -> "Karaçi İslam İlimleri Üniversitesi"
            }
            PrayerCalculationMethod.TEHRAN -> when (lang) {
                AppLanguage.KURMANJI -> "Zankoya Tehranê (Geofîzîk)"
                AppLanguage.SORANI -> "مۆسسەی ژئۆفیزیکی زانکۆی تاران"
                AppLanguage.PERSIAN -> "مؤسسه ژئوفیزیک دانشگاه تهران"
                AppLanguage.TURKISH -> "Tahran Üniversitesi Jeofizik Enstitüsü"
            }
            PrayerCalculationMethod.ISNA -> when (lang) {
                AppLanguage.KURMANJI -> "ISNA (Amerîkaya Bakur)"
                AppLanguage.SORANI -> "ISNA (ئەمریکای باکوور)"
                AppLanguage.PERSIAN -> "ISNA (آمریکای شمالی)"
                AppLanguage.TURKISH -> "ISNA (Kuzey Amerika)"
            }
        }
    }

    fun getAsrMethodName(asrMethod: PrayerAsrMethod, lang: AppLanguage): String {
        return when (asrMethod) {
            PrayerAsrMethod.SHAFI_STANDARD -> when (lang) {
                AppLanguage.KURMANJI -> "Şafîî / Hanbelî / Malikî (Standart)"
                AppLanguage.SORANI -> "شافعی / حەنبەلی / مالیکی (ستاندارد)"
                AppLanguage.PERSIAN -> "شافعی / حنبلی / مالکی (اکثریت اهل سنت)"
                AppLanguage.TURKISH -> "Şafiî / Hanbelî / Malikî (Standart)"
            }
            PrayerAsrMethod.HANAFI -> when (lang) {
                AppLanguage.KURMANJI -> "Henefî"
                AppLanguage.SORANI -> "حەنەفی"
                AppLanguage.PERSIAN -> "حنفی"
                AppLanguage.TURKISH -> "Hanefî"
            }
        }
    }

    fun getNextPrayerLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Nimêja Pişt Re:"
            AppLanguage.SORANI -> "نوێژی دواتر:"
            AppLanguage.PERSIAN -> "اذان بعدی:"
            AppLanguage.TURKISH -> "Sonraki Vakit:"
        }
    }

    fun getPrayerSettingsTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Rêkxistina Demên Nimêjê"
            AppLanguage.SORANI -> "ڕێکخستنی کاتەکانی نوێژ"
            AppLanguage.PERSIAN -> "تنظیمات اوقات شرعی"
            AppLanguage.TURKISH -> "Ezan Vakitleri Ayarları"
        }
    }

    fun getPrayerOffsetsTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Guhartina Demên Nimêjê (Deqîqe)"
            AppLanguage.SORANI -> "دەستکاریکردنی کاتەکانی نوێژ (خولەک)"
            AppLanguage.PERSIAN -> "تنظیم انحراف زمان اذان (دقیقه)"
            AppLanguage.TURKISH -> "Vakit Düzeltmeleri (Dakika)"
        }
    }

    fun getGpsSuccessMessage(cityName: String, lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Cih hat dîtin: $cityName"
            AppLanguage.SORANI -> "شارەکە دۆزراوەتەوە: $cityName"
            AppLanguage.PERSIAN -> "موقعیت با موفقیت یافت شد: $cityName"
            AppLanguage.TURKISH -> "Konum başarıyla bulundu: $cityName"
        }
    }

    fun formatOffsetMinutes(offset: Int, lang: AppLanguage): String {
        val numStr = if (offset > 0) "+$offset" else offset.toString()
        val unit = when (lang) {
            AppLanguage.KURMANJI -> "deq"
            AppLanguage.SORANI -> "خولەک"
            AppLanguage.PERSIAN -> "دقیقه"
            AppLanguage.TURKISH -> "dk"
        }
        return "$numStr $unit"
    }

    fun getAboutUsTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Derbarê Me"
            AppLanguage.SORANI -> "دەربارەی ئێمە"
            AppLanguage.PERSIAN -> "درباره ما"
            AppLanguage.TURKISH -> "Hakkımızda"
        }
    }

    fun getAboutUsTagline(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Dem, dîrok û çanda me"
            AppLanguage.SORANI -> "کات، مێژوو و فەرهەنگی ئێمە"
            AppLanguage.PERSIAN -> "زمان، تاریخ و فرهنگ ما"
            AppLanguage.TURKISH -> "Zaman, tarih ve kültürümüz"
        }
    }

    fun getAboutUsDescription(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Salnameya Kurdî ji bo naskirin, parastin û zindîkirina dîrok û çanda me hatiye pêşxistin. Armanca me pêşkêşkirina amûrek nûjen e ku dem, dîrok û çanda Kurdî bi hev ve girêdide."
            AppLanguage.SORANI -> "ساڵنامەی کوردی بۆ ناساندن، پاراستن و زیندووکردنەوەی مێژوو و فەرهەنگی ئێمە گەشەی پێدراوە. ئامانجمان پێشکەشکردنی ئامرازێکی نوێجەنە کە کات، مێژوو و فەرهەنگی کوردی بە یەکەوە دەبەستێتەوە."
            AppLanguage.PERSIAN -> "سالنامه کردی برای شناخت، حفظ و زنده‌نگه‌داشتن تاریخ و فرهنگ ما توسعه یافته است. هدف ما ارائه ابزاری مدرن است که زمان، تاریخ و فرهنگ کردی را به هم پیوند می‌دهد."
            AppLanguage.TURKISH -> "Kürtçe Takvim, tarihimizi ve kültürümüzü tanıtmak, korumak ve yaşatmak için geliştirilmiştir. Amacımız zamanı, Kürt tarihini ve kültürünü birbirine bağlayan modern bir araç sunmaktır."
        }
    }

    fun getAboutUsDeveloperLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Geşepêder"
            AppLanguage.SORANI -> "گەشەپێدەر"
            AppLanguage.PERSIAN -> "توسعه‌دهنده"
            AppLanguage.TURKISH -> "Geliştirici"
        }
    }

    fun getAboutUsDesignerDevLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Sêwiraner û Geşepêder"
            AppLanguage.SORANI -> "دیزاینەر و گەشەپێدەر"
            AppLanguage.PERSIAN -> "طراح و توسعه‌دهنده"
            AppLanguage.TURKISH -> "Tasarımcı ve Geliştirici"
        }
    }

    fun getAboutUsEmailLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "E-posta"
            AppLanguage.SORANI -> "ئیمەیڵ"
            AppLanguage.PERSIAN -> "ایمیل"
            AppLanguage.TURKISH -> "E-posta"
        }
    }

    fun getAboutUsContactUs(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Têkiliyê bi me re deyne"
            AppLanguage.SORANI -> "پەیوەندیمان پێوە بکە"
            AppLanguage.PERSIAN -> "تماس با ما"
            AppLanguage.TURKISH -> "Bize Ulaşın"
        }
    }

    fun getAboutUsOtherProducts(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Berhemên din"
            AppLanguage.SORANI -> "بەرهەمەکانی تر"
            AppLanguage.PERSIAN -> "سایر محصولات"
            AppLanguage.TURKISH -> "Diğer Ürünler"
        }
    }

    fun getAboutUsRateApp(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Nirxandina vê bernameyê"
            AppLanguage.SORANI -> "هەڵسەنگاندنی ئەم بەرنامەیە"
            AppLanguage.PERSIAN -> "امتیاز به این برنامه"
            AppLanguage.TURKISH -> "Uygulamayı Puanla"
        }
    }

    fun getAboutUsVersion(lang: AppLanguage, versionName: String): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Guherto $versionName"
            AppLanguage.SORANI -> "وەشانی $versionName"
            AppLanguage.PERSIAN -> "نسخه $versionName"
            AppLanguage.TURKISH -> "Sürüm $versionName"
        }
    }

    fun getAboutUsBackLabel(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> "Veger"
            AppLanguage.SORANI -> "گەڕانەوە"
            AppLanguage.PERSIAN -> "بازگشت"
            AppLanguage.TURKISH -> "Geri"
        }
    }
}
