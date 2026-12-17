package com.newrozSoft.rojhejmer.data

import com.newrozSoft.rojhejmer.model.LanguageDialect

object KurdishLocalization {

    val soraniMonths = listOf(
        "خاکەلێوە",
        "گوڵان",
        "جۆزەردان",
        "پۆشپەڕ",
        "گەلاوێژ",
        "خەرمانان",
        "ڕەزبەر",
        "گەڵاڕێزان",
        "سەرماوەز",
        "بەفرانبار",
        "ڕێبەندان",
        "ڕەشەمە"
    )

    val kurmanjiMonths = listOf(
        "Xakelêve",
        "Gulan",
        "Cozerdan",
        "Pûşper",
        "Gelawêj",
        "Xermanan",
        "Rezber",
        "Gellarêzan",
        "Sermawez",
        "Befranbar",
        "Rêbendan",
        "Reşeme"
    )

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

    val soraniDaysOfWeek = listOf(
        "شەممە",
        "یەکشەممە",
        "دووشەممە",
        "سێشەممە",
        "چوارشەممە",
        "پێنجشەممە",
        "هەینی"
    )

    val kurmanjiDaysOfWeek = listOf(
        "Şemî",
        "Yekşem",
        "Duşem",
        "Sêşem",
        "Çarşem",
        "Pêncşem",
        "În"
    )

    fun getMonthName(month: Int, dialect: LanguageDialect): String {
        val index = (month - 1).coerceIn(0, 11)
        return if (dialect == LanguageDialect.SORANI) soraniMonths[index] else kurmanjiMonths[index]
    }

    fun getDayOfWeekName(dayOfWeek: Int, dialect: LanguageDialect): String {
        val index = dayOfWeek.coerceIn(0, 6)
        return if (dialect == LanguageDialect.SORANI) soraniDaysOfWeek[index] else kurmanjiDaysOfWeek[index]
    }

    fun formatNumber(number: Int, dialect: LanguageDialect): String {
        // Always show Latin (Western) digits, regardless of dialect.
        return number.toString()
    }
}
