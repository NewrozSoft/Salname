package com.newrozSoft.rojhejmer.data

import com.newrozSoft.rojhejmer.model.EventCategory
import com.newrozSoft.rojhejmer.model.KurdishEvent

object KurdishEventsProvider {

    private val soraniMonths = listOf(
        "خاکەلێوە", "گوڵان", "جۆزەردان", "پۆشپەڕ", "گەلاوێژ", "خەرمانان",
        "ڕەزبەر", "گەڵاڕێزان", "سەرماوەز", "بەفرانبار", "ڕێبەندان", "ڕەشەمە"
    )

    private val kurmanjiMonths = listOf(
        "Xakelêve", "Gulan", "Cozerdan", "Pûşper", "Gelawêj", "Xermanan",
        "Rezber", "Gellarêzan", "Sermawez", "Befranbar", "Rêbendan", "Reşeme"
    )

    private val monthDays = listOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

    // Hijri / Islamic Events Map (Dynamic lookup by Hijri month & day)
    private val islamicEventsMap = mapOf(
        Pair(1, 1) to listOf(
            KurdishEvent("ev_h_1_1", 1, 1, "سەری ساڵی نوێی کۆچی (١ی محەرەم)", "Serê Sala Nû ya Hijrî (1ê Muherrem)", "سەری ساڵی نوێی کۆچیی ئیسلامی", "Destpêka sala nû ya koçî ya Îslamî", true, EventCategory.HOLIDAY)
        ),
        Pair(1, 10) to listOf(
            KurdishEvent("ev_h_1_10", 1, 10, "ڕۆژی عاشۆرا (١٠ی محەرەم)", "Roja Aşûrayê (10ê Muherrem)", "ساڵیادی ڕۆژی عاشۆرا", "Roja Aşûrayê di dîroka Îslamê de", true, EventCategory.HOLIDAY)
        ),
        Pair(3, 12) to listOf(
            KurdishEvent("ev_h_3_12", 3, 12, "مەولوودی حەزرەتی محەممەد (د.خ)", "Rojbûna Hz. Muhemmed (S.A.W)", "ساڵیادی لەدایکبوونی پەیامبەری ئیسلام (د.خ)", "Salvegera rojbûna pêxemberê Îslamê Hz. Muhemmed", true, EventCategory.HOLIDAY)
        ),
        Pair(7, 27) to listOf(
            KurdishEvent("ev_h_7_27", 7, 27, "شەوی میعراج (٢٧ی ڕەجەب)", "Şeva Mîracê (27ê Receb)", "شەوی میعراج و هەڵکشانی پەیامبەر (د.خ)", "Şeva Mîrac û bilinbûna Hz. Muhemmed", false, EventCategory.HOLIDAY)
        ),
        Pair(8, 15) to listOf(
            KurdishEvent("ev_h_8_15", 8, 15, "شەوی بەرات (١٥ی شەعبان)", "Şeva Beratê (15ê Şeban)", "شەوی نیوەی شەعبان و جەژنی بەرات", "Şeva nîveka meha Şeban û cejna Beratê", false, EventCategory.HOLIDAY)
        ),
        Pair(9, 1) to listOf(
            KurdishEvent("ev_h_9_1", 9, 1, "دەستپێکی مانگی پیرۆزی ڕەمەزان", "Destpêka Meha Remezanê", "دەستپێکردنی مانگی پیرۆزی ڕەمەزان و ڕۆژوگرتن", "Destpêkirina meha pîroz a Remezanê û rojîگرتن", false, EventCategory.HOLIDAY)
        ),
        Pair(9, 27) to listOf(
            KurdishEvent("ev_h_9_27", 9, 27, "شەوی قەدر (٢٧ی ڕەمەزان)", "Şeva Qedrê (27ê Remezan)", "شەوی پیرۆزی قەدر و دابەزینی قورئان", "Şeva pîroz a Qedrê û daxistina Quranê", false, EventCategory.HOLIDAY)
        ),
        Pair(10, 1) to listOf(
            KurdishEvent("ev_h_10_1", 10, 1, "جەژنی ڕەمەزانی پیرۆز (ڕۆژی یەکەم)", "Eyda Remezanê (Roja 1ê)", "جەژنی فیتری پیرۆز دوای مانگی ڕەمەزان", "Cejna Remezanê ya pîroz piştî meha Remezanê", true, EventCategory.HOLIDAY)
        ),
        Pair(10, 2) to listOf(
            KurdishEvent("ev_h_10_2", 10, 2, "جەژنی ڕەمەزان (ڕۆژی دووەم)", "Eyda Remezanê (Roja 2yem)", "ڕۆژی دووەمی جەژنی سەعیدی فتر", "Roja duyem a cejna pîroz a Remezanê", true, EventCategory.HOLIDAY)
        ),
        Pair(10, 3) to listOf(
            KurdishEvent("ev_h_10_3", 10, 3, "جەژنی ڕەمەزان (ڕۆژی سێیەم)", "Eyda Remezanê (Roja 3yem)", "ڕۆژی سێیەمی جەژنی سەعیدی فتر", "Roja sêyem a cejna pîroz a Remezanê", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 9) to listOf(
            KurdishEvent("ev_h_12_9", 12, 9, "ڕۆژی عەرەفە (٩ی ذی‌الحجة)", "Roja Erefatê (9ê Zîlhicce)", "ڕۆژی وەستان لە عەرەفات و سڵاوکردن لە حاجیان", "Roja sekinîna li Erefatê û amadekiya cejnê", false, EventCategory.HOLIDAY)
        ),
        Pair(12, 10) to listOf(
            KurdishEvent("ev_h_12_10", 12, 10, "جەژنی قوربانی پیرۆز (ڕۆژی یەکەم)", "Eyda Qurbanê (Roja 1ê)", "جەژنی گەورەی قوربان", "Cejna mezin a Qurbanê", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 11) to listOf(
            KurdishEvent("ev_h_12_11", 12, 11, "جەژنی قوربان (ڕۆژی دووەم)", "Eyda Qurbanê (Roja 2yem)", "ڕۆژی دووەمی جەژنی قوربان", "Roja duyem a cejna mezin a Qurbanê", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 12) to listOf(
            KurdishEvent("ev_h_12_12", 12, 12, "جەژنی قوربان (ڕۆژی سێیەم)", "Eyda Qurbanê (Roja 3yem)", "ڕۆژی سێیەمی جەژنی قوربان", "Roja sêyem a cejna mezin a Qurbanê", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 13) to listOf(
            KurdishEvent("ev_h_12_13", 12, 13, "جەژنی قوربان (ڕۆژی چوارەم)", "Eyda Qurbanê (Roja 4em)", "ڕۆژی چوارەمی جەژنی قوربان", "Roja چوارەم a cejna mezin a Qurbanê", true, EventCategory.HOLIDAY)
        )
    )

    // Map of specific historical, cultural, national and international events per date (Kurdish/Shamsi calendar)
    private val multiEventsMap = mapOf(
        // Month 1: Xakelêve (خاکەلێوە)
        Pair(1, 1) to listOf(
            KurdishEvent("ev_1_1_1", 1, 1, "جەژنی نەورۆزی کوردی و سەری ساڵ", "Cejna Newroza Kurdî û Serê Salê", "سەری ساڵی نوێی کوردی و جەژنی نەتەوەیی بەهار و ڕزگاری", "Serê sala nû ya Kurdî û cejna neteweyî ya buhar û rizgariyê", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_1_1_2", 1, 1, "داگیرساندنی ئاگری نەورۆز و کاوەی ئاسنگەر", "Dadana Agirê Newrozê û Kawa yê Hesinkar", "سەرکەوتنی کاوەی ئاسنگەر بەسەر زوحاکدا و سەرهەڵدانی ئازادی", "Serkeftina Kawa yê Hesinkar li dijî Zuhak û azadiya gelê Kurd", false, EventCategory.KURDISH)
        ),
        Pair(1, 2) to listOf(
            KurdishEvent("ev_1_2_1", 1, 2, "ساڵیادی سەرهەڵدانی جەزیرێ", "Salvegera Serhildana Cizîrê", "سەرهەڵدانی جەزیرەی بۆتان لە ساڵی ۱۹۹۲", "Serhildana gelê Cizîra Botan di sala 1992'an de", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_1_2_2", 1, 2, "ڕۆژی جیهانیی ئاو", "Roja Cîhanî ya Avê", "ڕۆژی پاراستنی سەرچاوەکانی ئاو لە جیهاندا", "Roja parastina çavkaniyên avê li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(1, 3) to listOf(
            KurdishEvent("ev_1_3_1", 1, 3, "ڕۆژی جیهانیی کەشناسی", "Roja Cîhanî ya Kêşnasiyê", "ڕۆژی جیهانیی کەشوازی و پاراستنی کەشوهەوا", "Roja cîhanî ya keşnasiyê û parastina avhewayê", false, EventCategory.GLOBAL),
            KurdishEvent("ev_1_3_2", 1, 3, "کۆچی دوایی سەعید نورسی (١٩٦٠)", "Koça Dawî ya Seîd Nûrsî (1960)", "ساڵیادی کۆچی دوایی ڕاهێنەر و زانای ئاینی سەعید نورسی", "Salvegera koça dawî ya zanyarê olî Seîd Nûrsî", false, EventCategory.DEATH),
            KurdishEvent("ev_1_3_3", 1, 3, "کۆچی دوایی شاعیر سەیدای تیرێژ (٢٠٠٢)", "Koça Dawî ya Seydayê Tîrêj (2002)", "ساڵیادی کۆچی دوایی شاعیری دیاری کورد سەیدای تیرێژ", "Salvegera koça dawî ya helbestvanê Kurd Seydayê Tîrêj", false, EventCategory.DEATH)
        ),
        Pair(1, 4) to listOf(
            KurdishEvent("ev_1_4_1", 1, 4, "ڕۆژبوونی عەبدوڵڵا ئۆجەلان", "Rojbûna Abdullah Öcalan", "ساڵیادی لەدایکبوونی عەبدوڵڵا ئۆجەلان (۱۹۴۹)", "Salvegera rojbûna Abdullah Öcalan (1949)", false, EventCategory.BIRTH),
            KurdishEvent("ev_1_4_2", 1, 4, "ڕۆژی جیهانیی بەرەنگاربوونەوەی سفی (سل)", "Roja Cîhanî ya Dijî Tuberkulozê", "ڕۆژی ئاگاداری لە نەخۆشیی سل لە جیهان", "Roja hişyariya li hember nexweşiya êşa zirav", false, EventCategory.GLOBAL)
        ),
        Pair(1, 5) to listOf(
            KurdishEvent("ev_1_5_1", 1, 5, "دەرچوونی ڕۆژنامەی ڕیای تازه (١٩٣٠)", "Belavbûna Rojnameya Riya Taze (1930)", "ساڵیادی بلاوبوونەوەی ڕۆژنامەی مێژوویی ڕیای تازه در یەریڤان", "Salvegera belavbûna rojnameya dîrokî Riya Taze li Yerevanê", false, EventCategory.KURDISH),
            KurdishEvent("ev_1_5_2", 1, 5, "کۆچی دوایی ئیحسان نوری پاشا (١٩٧٦)", "Koça Dawî ya Îhsan Nûrî Paşa (1976)", "ساڵیادی کۆچی دوایی ڕێبەری شۆڕشی ئاگری ئیحسان نوری پاشا", "Salvegera koça dawî ya rêberê serhildana Agiriyê Îhsan Nûrî Paşa", false, EventCategory.DEATH)
        ),
        Pair(1, 7) to listOf(
            KurdishEvent("ev_1_7_1", 1, 7, "ڕۆژی جیهانیی شانۆ", "Roja Cîhanî ya Şanoyê", "ڕۆژی ڕێزگرتن لە هونەری شانۆ و نواندن لە جیهاندا", "Roja rêzgirtina li hunera şanoyê li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(1, 8) to listOf(
            KurdishEvent("ev_1_8_1", 1, 8, "کۆچی دوایی شاعیری گەورە هەژار موکریانی", "Koça Dawî ya Helbestvan Hejar Mukriyanî", "ساڵیادی کۆچی دوایی هەژار موکریانی وەرگێڕی خەییام و شەرەفنامە (۱۹۹۱)", "Salvegera koça dawî ya helbestvan Hejar Mukriyanî (1991)", false, EventCategory.DEATH),
            KurdishEvent("ev_1_8_2", 1, 8, "دەرچوونی ڕۆژنامەی بانگی حەق (١٩٢٣)", "Derketina Rojnameya Banga Heq (1923)", "ساڵیادی دەرچوونی ڕۆژنامەی بانگی حەق لە کاتی شۆڕشی شێخ مەحموود", "Derketina rojnameya Banga Heq di dema şoreşa Şêx Mehmûd de", false, EventCategory.KURDISH)
        ),
        Pair(1, 9) to listOf(
            KurdishEvent("ev_1_9_1", 1, 9, "ڕووخانی ڕژێمی بەعس لە بەغدا", "Ketina Rejîma Baas li Bexdayê", "کۆتاییهاتنی ڕژێمی سەدام حوسێن (۲۰۰۳)", "Dawihatina rejîma Sedam Husên (2003)", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_1_9_2", 1, 9, "کۆچی دوایی شێخ عەبدولڕەحمانی ئاختەپێ (١٩١٠)", "Koça Dawî ya Şêx Ebdulrehman Axtepî (1910)", "ساڵیادی کۆچی دوایی عاریف و شاعیری گەورەی کورد شێخ عەبدولڕەحمانی ئاختەپێ", "Salvegera koça dawî ya zanayê Kurd Şêx Ebdulrehman Axtepî", false, EventCategory.DEATH)
        ),
        Pair(1, 10) to listOf(
            KurdishEvent("ev_1_10_1", 1, 10, "دەستپێکردنی کەناڵی مەد تیڤی (١٩٩٥)", "Weşana Yekem a MED TV (1995)", "یەکەم کەناڵی ئاسمانیی کوردی لە ئەوروپاوە دەستی بە وەشاندن کرد", "Yekem kanala asîmanî ya Kurdî MED TV dest bi weşanê kir", false, EventCategory.KURDISH)
        ),
        Pair(1, 11) to listOf(
            KurdishEvent("ev_1_11_1", 1, 11, "شەهیدبوونی پێشەوا قازی محەممەد در مەهاباد (١٩٤٧)", "Sêdaradana Pêşewa Qazî Mihemmed (1947)", "لە سێدارەدانی پێشەوا قازی محەممەد و هەڤاڵانی لە گۆڕەپانی چوارچرا", "Sêdaradana Pêşewa Qazî Mihemmed û hevalên wî li meydana Çarçira", true, EventCategory.HOLIDAY)
        ),
        Pair(1, 12) to listOf(
            KurdishEvent("ev_1_12_1", 1, 12, "کۆچی دوایی شاعیری نیشتمانی هێمن موکریانی", "Koça Dawî ya Helbestvan Hêmin Mukriyanî", "ساڵیادی کۆچی دوایی شاعیری گەورە هێمن موکریانی (۱۹۸۶)", "Salvegera koça dawî ya helbestvanê mezin Hêmin Mukriyanî (1986)", false, EventCategory.DEATH),
            KurdishEvent("ev_1_12_2", 1, 12, "دەرچوونی گۆڤاری ڕووناهی (١٩٤٢)", "Derketina Kovara Ronahî (1942)", "دەرچوونی گۆڤاری ڕووناهی بە سەرپەرشتی میر جەلادەت عالی بەدرخان", "Derketina kovara Ronahî ji aliyê Celadet Alî Bedirxan ve", false, EventCategory.KURDISH)
        ),
        Pair(1, 14) to listOf(
            KurdishEvent("ev_1_14_1", 1, 14, "لە سێدارەدانی شێخ سەعیدی پیران و هەڤاڵانی", "Sêdaradana Şêx Seîd û Hevalên Wî", "لە سێدارەدانی شێخ سەعیدی پیران و ۴۷ هەڤاڵی لە ئامەد (۱۹۲۵)", "Sêdaradana Şêx Seîdê Pîran û 47 hevalên wî li Amedê (1925)", false, EventCategory.HISTORICAL)
        ),
        Pair(1, 18) to listOf(
            KurdishEvent("ev_1_18_1", 1, 18, "ڕۆژبوونی نووسەری ناودار ئەحمەدی خانی", "Rojbûna Nivîskar Ehmedê Xanî", "ساڵیادی لەدایکبوونی نووسەری مەم و زێن ئەحمەدی خانی (۱۶۵۰)", "Salvegera rojbûna nivîskarê Mem û Zîn Ehmedê Xanî (1650)", false, EventCategory.BIRTH),
            KurdishEvent("ev_1_18_2", 1, 18, "ڕۆژی جیهانیی تەندروستی (WHO)", "Roja Cîhanî ya Tenduristiyê", "ساڵیادی دامەزراندنی ڕێکخراوی جیهانیی تەندروستی (۱۹۴۸)", "Damezrandina rêxistina tenduristiyê ya cîhanê WHO (1948)", false, EventCategory.GLOBAL)
        ),
        Pair(1, 20) to listOf(
            KurdishEvent("ev_1_20_1", 1, 20, "دەرچوونی گۆڤاری تەنزی تۆلۆ (١٩٩٢)", "Derketina Kovara Tewlo (1992)", "ساڵیادی دەرچوونی یەکەم ژمارەی گۆڤاری تەنزی کوردیی تۆلۆ", "Derketina kovara ken û tənzê Tewlo", false, EventCategory.KURDISH)
        ),
        Pair(1, 22) to listOf(
            KurdishEvent("ev_1_22_1", 1, 22, "ڕۆژبوونی شاعیر فەقیێ تەیران", "Rojbûna Helbestvan Feqiyê Teyran", "ساڵیادی لەدایکبوونی شاعیری کلاسیکی کورد فەقیێ تەیران (۱۵۹۰)", "Salvegera rojbûna helbestvanê klasîk Feqiyê Teyran (1590)", false, EventCategory.BIRTH)
        ),
        Pair(1, 25) to listOf(
            KurdishEvent("ev_1_25_1", 1, 25, "کیمیابارانی هەڵەبجەی شەهید", "Kîmyabarankirina Helebceya Şehîd", "ساڵیادی کارەساتی کیمیابارانی شارۆچکەی هەڵەبجە (۱۹۸۸)", "Salvegera karesata kîmyabarana Helebceyê (1988)", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_1_25_2", 1, 25, "ساڵیادی کارەساتی ئەنفال لە باشووری کوردستان", "Salvegera Karesata Enfalê", "ساڵیادی جینۆسایدی ئەنفالی گەلی کورد بە دەستی ڕژێمی بەعس", "Salvegera cînosayda Enfalê ya li dijî gelê Kurd", true, EventCategory.HOLIDAY)
        ),
        Pair(1, 27) to listOf(
            KurdishEvent("ev_1_27_1", 1, 27, "ڕاپەڕینی گەلی کورد لە سلێمانی", "Raperîna Gelê Kurd li Silêmaniyê", "ساڵیادی ڕاپەڕینی شاری سلێمانی (۱۹۹۱)", "Raperîna gelê Silêmaniyê (1991)", true, EventCategory.HOLIDAY)
        ),
        Pair(1, 29) to listOf(
            KurdishEvent("ev_1_29_1", 1, 29, "دامەزراندنی ئەنستیتۆی کوردیی ئەستەمبوڵ (١٩٩٢)", "Damezrandina Enstîtoya Kurdî ya Stenbolê", "ساڵیادی دامەزراندنی ئەنستیتۆی کوردی لە شاری ئەستەمبوڵ", "Damezrandina Enstîtoya Kurdî ya Stenbolê (1992)", false, EventCategory.KURDISH)
        ),
        Pair(1, 31) to listOf(
            KurdishEvent("ev_1_31_1", 1, 31, "ڕۆژی شەهیدانی کوردستان", "Roja Şehîdên Kurdistanê", "ڕێزلێنان لە شەهیدانی پێشەوا قازی محەممەد و ڕێگای ئازادی (۱۹۴۷)", "Rêzgirtina li şehîdên Komara Kurdistanê (1947)", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_1_31_2", 1, 31, "دەرچوونی گۆڤاری ڕزگاری (١٩٦٩)", "Derketina Kovara Rizgarî (1969)", "ساڵیادی دەرچوونی یەکەم ژمارەی گۆڤاری سیاسی ڕزگاری", "Derketina yekem hejmara kovara Rizgarî", false, EventCategory.KURDISH)
        ),

        // Month 2: Gulan (گوڵان)
        Pair(2, 2) to listOf(
            KurdishEvent("ev_2_2_1", 2, 2, "ڕۆژی ڕۆژنامەگەریی کوردی و ڕۆژنامەی کوردستان (١٨٩٨)", "Roja Rojnamegeriya Kurdî (1898)", "دەرچوونی یەکەم ڕۆژنامەی کوردی (کوردستان) لە قاهیرە لەسەر دەستی میقداد مەدحەت بەدرخان", "Derketina yekem rojnameya Kurdî (KURDISTAN) li Qahirê ji aliyê Mîqdad Mîhed Bedirxan ve", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_2_2_2", 2, 2, "دامەزراندنی کۆمەڵەی ئازادی", "Avakirina Komeleya Azadî", "دامەزراندنی ڕێکخراوی نەتەوەیی ئازادی (۱۹۲۳)", "Damezrandina rêxistina neteweyî ya Azadî (1923)", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_2_2_3", 2, 2, "ڕۆژی جیهانیی زەوی", "Roja Cîhanî ya Erdê", "ڕۆژی پاراستنی ئیکۆسیستەم و خاکی زەوی", "Roja parastina sîstema xwezayî ya erdê", false, EventCategory.GLOBAL)
        ),
        Pair(2, 3) to listOf(
            KurdishEvent("ev_2_3_1", 2, 3, "ڕۆژی جیهانیی کتێب و مافی کۆپیڕایت", "Roja Cîhanî ya Pirtûkê", "ڕۆژی ڕێزگرتن لە کتێب و مافی خاوەندارێتیی فکری", "Roja cîhanî ya pirtûkê û mafê nivîskar", false, EventCategory.GLOBAL),
            KurdishEvent("ev_2_3_2", 2, 3, "کۆچی دوایی شێخ عەبدولقادری شەمزینانی (١٩٢٥)", "Koça Dawî ya Şêx Ebdulqadirê Şemzînanî", "ساڵیادی کۆچی دوایی سەروەری کۆمەڵەی تەعالی کوردی", "Salvegera koça dawî ya pêşengê Kurd Şêx Ebdulqadir", false, EventCategory.DEATH)
        ),
        Pair(2, 4) to listOf(
            KurdishEvent("ev_2_4_1", 2, 4, "ساڵیادی کۆمەڵکوژی ئەرمەنییەکان (١٩١٥)", "Roja Bîranîna Tevkujiya Ermeniyan", "یادکردنەوەی قوربانیانی کۆمەڵکوژی ئەرمەنەکان", "Bîranîna qurbaniyên tevkujiya Ermeniyan di 1915'an de", false, EventCategory.GLOBAL)
        ),
        Pair(2, 5) to listOf(
            KurdishEvent("ev_2_5_1", 2, 5, "ڕۆژبوونی شاعیری گەورە جگەرخوێن", "Rojbûna Helbestvanê Mezin Cigerxwîn", "ساڵیادی لەدایکبوونی شاعیری نەتەوەیی کورد جگەرخوێن (۱۹۰۳)", "Rojbûna helbestvanê mezin ê Kurd Cigerxwîn (1903)", false, EventCategory.BIRTH)
        ),
        Pair(2, 6) to listOf(
            KurdishEvent("ev_2_6_1", 2, 6, "ڕۆژبوونی میر جەلادەت عالی بەدرخان (١٨٩٣)", "Rojbûna Mîr Celadet Alî Bedirxan (1893)", "لەدایکبوونی داهێنەری ئالفابێتی لاتینیی کوردی", "Rojbûna afirînerê alfabeya Kurdî ya latînî", false, EventCategory.BIRTH)
        ),
        Pair(2, 8) to listOf(
            KurdishEvent("ev_2_8_1", 2, 8, "ڕۆژبوونی شاعیری هاوچەرخ شێرکۆ بێکەس", "Rojbûna Helbestvan Şêrko Bêkes", "ساڵیادی لەدایکبوونی شاعیری ناوداری کورد شێرکۆ بێکەس (۱۹۴۰)", "Salvegera rojbûna helbestvanê navdar Şêrko Bêkes (1940)", false, EventCategory.BIRTH),
            KurdishEvent("ev_2_8_2", 2, 8, "شەهیدبوونی عەلی شێر و زاریفە خانم لە دێرسیم (١٩٣٧)", "Şehîdkirina Elî Şêr û Zarîfe Xanim", "شەهیدکردنی سەردارانی شۆڕشی دێرسیم عەلی شێر و هاوسەرەکەی زاریفە خانم", "Şehîdkirina pêşengên Dêrsimê Elî Şêr û Zarîfe Xanim", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 11) to listOf(
            KurdishEvent("ev_2_11_1", 2, 11, "ڕۆژی جیهانیی کرێکاران", "Roja Cîhanî ya Karkeran", "ڕۆژی هاوبەشی کرێکارانی جیهان بۆ ماف و یەکسانی", "Roja cîhanî ya karkeran û têkoşîna mafan", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_2_11_2", 2, 11, "دەرچوونی ڕۆژنامەی ئازادی (١٩٥٩)", "Derketina Yekem Hejmara Rojnameya Azadî", "ساڵیادی بلاوبوونەوەی ڕۆژنامەی ئازادی", "Belavbûna rojnameya Azadî di 1959'an de", false, EventCategory.KURDISH),
            KurdishEvent("ev_2_11_3", 2, 11, "کۆچی دوایی نووسەر حەجیی جندی (١٩٩٠)", "Koça Dawî ya Nivîskar Heciyê Cindî", "ساڵیادی کۆچی دوایی لێکۆڵەر و نووسەری کوردی ئەرمەنستان", "Salvegera koça dawî ya nivîskar Heciyê Cindî", false, EventCategory.DEATH)
        ),
        Pair(2, 12) to listOf(
            KurdishEvent("ev_2_12_1", 2, 12, "ڕاپەڕینی شێخ مەحموودی حەفید", "Raperîna Şêx Mehmûdê Berzencî", "ساڵیادی ڕاپەڕینی شێخ مەحموودی حەفید لە سلێمانی (۱۹۱۹)", "Raperîna Şêx Mehmûdê Berzencî (1919)", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 13) to listOf(
            KurdishEvent("ev_2_13_1", 2, 13, "ڕۆژی جیهانیی ئازادیی ڕۆژنامەگەری", "Roja Azadiya Rojnameyan", "ڕۆژی داکۆکیکردن لە ئازادیی ڕادەربرین و ڕۆژنامەگەری", "Roja cîhanî ya azadiya rojnamegeriyê", false, EventCategory.GLOBAL),
            KurdishEvent("ev_2_13_2", 2, 13, "دەرچوونی ڕۆژنامەی رۆژا نوو لە بەیروت (١٩٤٣)", "Derketina Rojnameya Roja Nû", "ساڵیادی بلاوبوونەوەی ڕۆژنامەی رۆژا نوو لەلایەن کاموران بەدرخان", "Derketina rojnameya Roja Nû ji aliyê Kamûran Bedirxan ve", false, EventCategory.KURDISH)
        ),
        Pair(2, 16) to listOf(
            KurdishEvent("ev_2_16_1", 2, 16, "دەستپێکردنی ڕاپەڕینی کۆچگیری (١٩٢١)", "Destpêkirina Serhildana Koçgiriyê", "ساڵیادی دەستپێکردنی شۆڕشی گەلی کورد لە کۆچگیری", "Destpêkirina serhildana gelê Kurd li Koçgiriyê (1921)", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 17) to listOf(
            KurdishEvent("ev_2_17_1", 2, 17, "دەرچوونی گۆڤاری هاوار (ڕۆژی زمانی کوردی)", "Derketina Kovara Hawarê (Roja Zimanê Kurdî)", "دەرچوونی گۆڤاری هاوار لەسەر دەستی جەلادەت عالی بەدرخان (۱۹۳۲)", "Derketina kovara Hawarê ji aliyê Celadet Alî Bedirxan ve (1932)", true, EventCategory.HOLIDAY)
        ),
        Pair(2, 18) to listOf(
            KurdishEvent("ev_2_18_1", 2, 18, "ڕۆژی جیهانیی خاچی سور و مانگی سور", "Roja Xaça Sor û Heyva Sor", "ڕۆژی ڕێزگرتن لە خزمەتگوزارییە مرۆییەکان", "Roja rêzgirtina li alîkariya mirovî li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(2, 19) to listOf(
            KurdishEvent("ev_2_19_1", 2, 19, "کۆچی دوایی ڕەحیم قاضی در باکۆ (١٩٩١)", "Koça Dawî ya Rehîm Qazî (1991)", "ساڵیادی کۆچی دوایی نووسەر و سیاسەتمەداری کورد ڕەحیم قازی", "Salvegera koça dawî ya nivîskarê Kurd Rehîm Qazî", false, EventCategory.DEATH)
        ),
        Pair(2, 21) to listOf(
            KurdishEvent("ev_2_21_1", 2, 21, "دەستپێکردنی ڕاپەڕینی عەلیکێ باتێ (١٩١٩)", "Destpêkirina Serhildana Elîkê Batê", "ساڵیادی سەرهەڵدانی عەلیکێ باتێ لە باکووری کوردستان", "Destpêkirina serhildana Elîkê Batê di 1919'an de", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 22) to listOf(
            KurdishEvent("ev_2_22_1", 2, 22, "لە سێدارەدانی کچە تێکۆشەر لیلا قاسم", "Sêdaradana Keça Şoreşger Leyla Qasim", "ساڵیادی لە سێدارەدانی کچە تێکۆشەری کورد لیلا قاسم (۱۹۷۴)", "Salvegera sêdaradana keça şoreşger Leyla Qasim (1974)", true, EventCategory.HOLIDAY)
        ),
        Pair(2, 25) to listOf(
            KurdishEvent("ev_2_25_1", 2, 25, "ڕۆژی زمانی کوردی و ئەدەبیات", "Roja Ziman û Edebiyata Kurdî", "ڕۆژی ڕێزگرتن و گەشەپێدانی زمانی دایک (کوردی)", "Roja rêzgirtin û geşepêdana zimanê dayikê (Kurdî)", false, EventCategory.KURDISH),
            KurdishEvent("ev_2_25_2", 2, 25, "ڕۆژی جیهانیی خێزان", "Roja Cîhanî ya Malbatê", "ڕۆژی بەهێزکردنی پەیوەندییە خێزانییەکان لە جیهاندا", "Roja xurtkirina peywendiyên malbatî li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(2, 26) to listOf(
            KurdishEvent("ev_2_26_1", 2, 26, "ڕێککەوتنامەی سایکس پیکۆ (١٩١٦)", "Rêkevtinnameya Sayks Pîko (1916)", "ئیمزاکردنی ڕێککەوتنامەی شۆمی سایکس پیکۆ بۆ دابەشکردنی خاکی کوردستان", "Îmzakirina peymana Sayks Pîko û parçekirina Kurdistanê", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_2_26_2", 2, 26, "دەستپێکردنی شۆڕشی ئاگری (١٩٢٦)", "Destpêkirina Serhildana Agirîyê", "ساڵیادی دەستپێکردنی شۆڕشی نەتەوەیی بە ڕێبەرایەتی ئیحسان نوری پاشا", "Destpêkirina serhildana neteweyî ya Agiriyê (1926)", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 27) to listOf(
            KurdishEvent("ev_2_27_1", 2, 27, "پەیمانی قەسری شیرین و دابەشبوونی کوردستان (١٦٣٩)", "Peymana Qesri Şîrîn û Parçekirina Kurdistanê", "ئیمزاکردنی پەیمانی زەهاب لە نێوان عوسمانی و صفوی و دابەشبوونی کوردستان", "Peymana Qesri Şîrîn di navbera Sefewiyan û Osmaniyan de (1639)", false, EventCategory.HISTORICAL)
        ),
        Pair(2, 28) to listOf(
            KurdishEvent("ev_2_28_1", 2, 28, "ڕۆژی جیهانیی موڵک و مۆزەخانە", "Roja Cîhanî ya Mûzexaneyan", "ڕۆژی پاراستنی ئاسەواری مێژوویی و کلتوری", "Roja parastina mîrasên dîrokî û çandî", false, EventCategory.GLOBAL)
        ),
        Pair(2, 31) to listOf(
            KurdishEvent("ev_2_31_1", 2, 31, "کۆچی دوایی قالەمەڕە ژەنیاری شمشاڵ (٢٠٠٩)", "Koça Dawî ya Qalemere (2009)", "ساڵیادی کۆچی دوایی ژەنیاری نەمری شمشاڵ قالەمەڕە لە بووکان", "Salvegera koça dawî ya hunermendê şimşalvan Qalemere", false, EventCategory.DEATH),
            KurdishEvent("ev_2_31_2", 2, 31, "کۆچی دوایی عەرەبێ شەمو باوکی ڕۆمانی کوردی (١٩٧٨)", "Koça Dawî ya Erebê Şemo (1978)", "ساڵیادی کۆچی دوایی نووسەری بەناوبانگ و باوکی ڕۆمانی کوردی عەرەبێ شەمو", "Salvegera koça dawî ya bavê romana Kurdî Erebê Şemo", false, EventCategory.DEATH),
            KurdishEvent("ev_2_31_3", 2, 31, "کۆچی دوایی هونەرمەند عەباس کەمەندی (٢٠١٤)", "Koça Dawî ya Ebas Kemendî (2014)", "ساڵیادی کۆچی دوایی گۆرانیبێژ، شاعیر و شێوەکاری دیاری سنە عەباس کەمەندی", "Salvegera koça dawî ya hunermendê فرە بەهرە Ebas Kemendî", false, EventCategory.DEATH)
        ),

        // Month 3: Cozerdan (جۆزەردان)
        Pair(3, 1) to listOf(
            KurdishEvent("ev_3_1_1", 3, 1, "ڕۆژی جیهانیی منداڵان", "Roja Cîhanî ya Zarokan", "ڕۆژی پاراستنی مافەکانی منداڵان لە جیهان", "Roja parastina mafên zarokan li cîhanê", false, EventCategory.GLOBAL),
            KurdishEvent("ev_3_1_2", 3, 1, "دەستپێکردنی ڕاپەڕینی دۆڵی زیلان (١٩٢٩)", "Destpêkirina Serhildana Zîlanê", "ساڵیادی دەستپێکردنی بەرخۆدانی زیلان لە باکووری کوردستان", "Destpêkirina berxwedana gelê Kurd li geliyê Zîlanê", false, EventCategory.HISTORICAL)
        ),
        Pair(3, 5) to listOf(
            KurdishEvent("ev_3_5_1", 3, 5, "ڕۆژی جیهانیی ژینگە", "Roja Cîhanî ya Jîngehê", "ڕۆژی پاراستنی سروشت و ژینگە", "Roja parastina xwezayê û jîngehê", false, EventCategory.GLOBAL)
        ),
        Pair(3, 6) to listOf(
            KurdishEvent("ev_3_6_1", 3, 6, "لە سێدارەدانی عەبدولقادربەگی نەهری (١٩٢٥)", "Sêdaradana Evdilqadir Nehrî (1925)", "ساڵیادی لە سێدارەدانی سەرۆکی کۆمەڵەی تەعالی کوردی", "Sêdaradana rêberê Kurd Evdilqadir Nehrî", false, EventCategory.HISTORICAL)
        ),
        Pair(3, 7) to listOf(
            KurdishEvent("ev_3_7_1", 3, 7, "کۆچی دوایی گۆرانیبێژ تەحسین تەها (١٩٩٥)", "Koça Dawî ya Hunerwer Tehsîn Taha (1995)", "ساڵیادی کۆچی دوایی هونەرمەندی خۆشەویستی کورد تەحسین تەها لە هۆڵەندا", "Salvegera koça dawî ya hunermendê mezin Tehsîn Taha", false, EventCategory.DEATH)
        ),
        Pair(3, 8) to listOf(
            KurdishEvent("ev_3_8_1", 3, 8, "شەهیدبوونی سەعید ئۆلچی (١٩٧١)", "Kuştina Siyasetmedar Seîd Elçî", "ساڵیادی ترۆرکردن و شەهیدبوونی سیاسەتمەداری کورد سەعید ئۆلچی", "Salvegera kuştina siyasetmedarê Kurd Seîd Elçî", false, EventCategory.HISTORICAL)
        ),
        Pair(3, 10) to listOf(
            KurdishEvent("ev_3_10_1", 3, 10, "ڕۆژی جیهانیی بەرەنگاربوونەوەی جگەرەکێشان", "Roja Cîhanî ya Bê Duxaniyat", "ڕۆژی پاککردنەوەی ژینگە لە دوکەڵی جگەرە", "Roja paqijkirina jîngehê ji dûkelê", false, EventCategory.GLOBAL)
        ),
        Pair(3, 11) to listOf(
            KurdishEvent("ev_3_11_1", 3, 11, "شەهیدبوونی شێخ مەعشوقی خەزنەوی (٢٠٠٥)", "Şehîdkirina Şêx Maşûqê Xeznewî", "ساڵیادی شەهیدبوونی کەسایەتیی دیاری ڕۆژئاوا شێخ مەعشوق خەزنەوی", "Şehîdkirina kesayetê navdar ê Rojava Şêx Maşûqê Xeznewî", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_3_11_2", 3, 11, "دامەزراندنی یەکێتیی نیشتمانیی کوردستان (YNK) (١٩٧٥)", "Damezrandina YNKê li Şamê (1975)", "ساڵیادی دامەزراندنی یەکێتیی نیشتمانیی کوردستان لە شام", "Salvegera damezrandina Yekîtîya Niştimanî ya Kurdistanê", false, EventCategory.KURDISH),
            KurdishEvent("ev_3_11_3", 3, 11, "کۆچی دوایی ڕەوشەن بەدرخان (١٩٨٦)", "Koça Dawî ya Rewşen Bedirxan", "ساڵیادی کۆچی دوایی ژنە ڕۆشنبیر و تێکۆشەری کورد ڕەوشەن بەدرخان", "Salvegera koça dawî ya keça Bedirxaniyan Rewşen Bedirxan", false, EventCategory.DEATH)
        ),
        Pair(3, 12) to listOf(
            KurdishEvent("ev_3_12_1", 3, 12, "کۆچی دوایی شاعیر ئەحمەد عارف (١٩٩١)", "Koça Dawî ya Helbestvan Ehmed Arif", "ساڵیادی کۆچی دوایی شاعیری گەورەی کوردی باکوور ئەحمەد عارف", "Salvegera koça dawî ya helbestvanê mezin Ehmed Arif", false, EventCategory.DEATH)
        ),
        Pair(3, 22) to listOf(
            KurdishEvent("ev_3_22_1", 3, 22, "ڕۆژی جیهانیی قەدەغەکردنی کاری منداڵان", "Roja Têkoşîna Dijî Karê Zarokan", "ڕۆژی پاراستنی منداڵان لە کاری قورس و ئیستغلالکردن", "Roja parastina zarokan ji karê giran", false, EventCategory.GLOBAL)
        ),
        Pair(3, 23) to listOf(
            KurdishEvent("ev_3_23_1", 3, 23, "چوونی فەلەکناس ئوجا بۆ پەرلەمانی ئەوروپا", "Çûna Feleknaz Uca bo Parlemana Ewrûpayê", "فەلەکناس ئوجا وەک یەکەم ژنە کوردی ئێزدی بووە ئەندامی پەرلەمانی ئەوروپا", "Feleknaz Uca kete parlementoya Ewrûpayê weke yekem jina Kurd", false, EventCategory.KURDISH)
        ),
        Pair(3, 24) to listOf(
            KurdishEvent("ev_3_24_1", 3, 24, "ڕۆژی جیهانیی بەخشینی خوێن", "Roja Cîhanî ya Bexşîna Xwînê", "ڕۆژی سپاسگوزاری لە بەخشەرانی خوێن لە جیهاندا", "Roja spasiyê ji bo bexşînerên xwînê", false, EventCategory.GLOBAL)
        ),
        Pair(3, 25) to listOf(
            KurdishEvent("ev_3_25_1", 3, 25, "کۆچی دوایی شاعیر موفتی پێنجوێنی (١٩٥٢)", "Koça Dawî ya Helbestvan Muftî Pêncuwîn", "ساڵیادی کۆچی دوایی شاعیری نیشتمانپەروەر موفتی پێنجوێنی", "Salvegera koça dawî ya helbestvan Muftî Pêncuwîn", false, EventCategory.DEATH)
        ),
        Pair(3, 28) to listOf(
            KurdishEvent("ev_3_28_1", 3, 28, "شەهیدبوونی پێشەوا قازی محەممەد", "Şehîdbûna Pêşewa Qazî Mihemmed", "لە سێدارەدانی پێشەوا قازی محەممەد لە مەهاباد (۱۹۴۷)", "Sêdaradana Pêşewa Qazî Mihemmed li Mahabadê (1947)", true, EventCategory.HOLIDAY)
        ),
        Pair(3, 29) to listOf(
            KurdishEvent("ev_3_29_1", 3, 29, "کۆچی دوایی شاعیر و نووسەر پیرەمێرد (١٩٥٠)", "Koça Dawî ya Helbestvan Pîremêrd (1950)", "ساڵیادی کۆچی دوایی ڕۆژنامەنوس و داهێنەری ئاهەنگی نەورۆزی سلێمانی پیرەمێرد", "Salvegera koça dawî ya rojnamevan û helbestvan Pîremêrd", false, EventCategory.DEATH)
        ),
        Pair(3, 30) to listOf(
            KurdishEvent("ev_3_30_1", 3, 30, "ڕۆژی جیهانیی پەنابەران", "Roja Cîhanî ya Penaberan", "ڕۆژی هاوسۆزی لەگەڵ ئاوارەکان و پەنابەرانی جیهان", "Roja piştevaniya bi penaberên cîhanê re", false, EventCategory.GLOBAL)
        ),

        // Month 4: Pûşper (پۆشپەڕ)
        Pair(4, 1) to listOf(
            KurdishEvent("ev_4_1_1", 4, 1, "ڕۆژی شێعر و ئەدەبی کوردی", "Roja Helbest û Edebê Kurdî", "ڕێزگرتن لە شاعیرانی گەورەی کورد نالی، مەحوی و مەولەوی", "Rêzgirtina li helbestvanên mezin ên Kurd", false, EventCategory.KURDISH)
        ),
        Pair(4, 5) to listOf(
            KurdishEvent("ev_4_5_1", 4, 5, "ساڵیادی کۆمەڵکوژی دێرسیم", "Salvegera Komkujiya Dêrsimê", "ساڵیادی کارەساتی دێرسیم بە ڕێبەرایەتی سەید ڕەزا (۱۹۳۷)", "Salvegera karesata Komkujiya Dêrsimê (1937)", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_4_5_2", 4, 5, "کۆچی دوایی هونەرمەندی نەمر حەسەن زیرەک (١٩٧٢)", "Koça Dawî ya Hunerwer Hesen Zîrek (1972)", "ساڵیادی کۆچی دوایی بلبلی دەنگی کوردستان ئوستاد حەسەن زیرەک لە بۆکان", "Salvegera koça dawî ya stêrka muzîka Kurdî Hesen Zîrek", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_4_5_3", 4, 5, "ڕۆژی جیهانیی بەرەنگاربوونەوەی ماددە هۆشبەرەکان", "Roja Dijî Madeyên Hûşber", "ڕۆژی پاکسازیی کۆمەڵگە لە هۆشبەرەکان", "Roja paqijkirina civakê ji madeyên hişbir", false, EventCategory.GLOBAL)
        ),
        Pair(4, 7) to listOf(
            KurdishEvent("ev_4_7_1", 4, 7, "کیمیابارانی شاری سەردەشت (١٩٨٧)", "Kîmiyabarana Bajarê Serdeştê (1987)", "سەردەشت یەکەم شاری زیانلێکەوتووی چەکی کیمیایی بوو لە جیهاندا بە دەستی ڕژێمی بەعس", "Kîmyabarana bajarê Serdeştê ji aliyê rejîma Baasê ve di 1987'an de", true, EventCategory.HOLIDAY)
        ),
        Pair(4, 8) to listOf(
            KurdishEvent("ev_4_8_1", 4, 8, "لە سێدارەدانی شێخ سەعیدی پیران لە ئامەد (١٩٢٥)", "Lisêdaredana Şêx Seîdê Pîran li Amedê", "ساڵیادی شەهیدکردنی ڕێبەری شۆڕشی باکوور شێخ سەعیدی پیران", "Sêdaradana rêberê serhildana Amedê Şêx Seîdê Pîran", false, EventCategory.HISTORICAL)
        ),
        Pair(4, 15) to listOf(
            KurdishEvent("ev_4_15_1", 4, 15, "کۆچی دوایی میر جەلادەت عالی بەدرخان", "Koça Dawî ya Mîr Celadet Alî Bedirxan", "ساڵیادی کۆچی دوایی داهێنەری ڕێنووسی لاتینی کوردی (۱۹۵۱)", "Salvegera koça dawî ya afirînerê alfabeya Kurdî ya latînî (1951)", false, EventCategory.DEATH)
        ),
        Pair(4, 20) to listOf(
            KurdishEvent("ev_4_20_1", 4, 20, "ڕۆژی جیهانیی دانیشتووان", "Roja Cîhanî ya Nifûsê", "ڕۆژی ڕێزگرتن لە گەشە و هاوسەنگیی جەماوەر لە جیهاندا", "Roja rêzgirtina li hevsengiya nifûsa cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(4, 22) to listOf(
            KurdishEvent("ev_4_22_1", 4, 22, "ترۆرکردنی د. عەبدولڕەحمان قاسملوو", "Terorkirina Dr. Ebdulrehman Qasimlo", "ساڵیادی ترۆرکردنی ڕێبەری کورد د. عەبدولڕەحمان قاسملوو (۱۹۸۹)", "Salvegera terorkirina rêberê Kurd Dr. Qasimlo (1989)", true, EventCategory.HOLIDAY)
        ),
        Pair(4, 23) to listOf(
            KurdishEvent("ev_4_23_1", 4, 23, "کۆمەڵکوژی دۆڵی زیلان (١٩٣٠)", "Komkujiya Geliyê Zîlanê (1930)", "ساڵیادی کارەساتی قڕکردنی هەزاران کوردی بێتاوان لە دۆڵی زیلان", "Komkujiya bi hezaran Kurdan li geliyê Zîlanê ji aliyê dewletê ve", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_4_23_2", 4, 23, "دەستپێکردنی کەناڵی مۆسیقای Vîn TV (٢٠٠٧)", "Weşana Yekem a Vîn TV (2007)", "ساڵیادی بلاوبوونەوەی کەناڵی ئاسمانیی مۆسیقای کوردی ڤین تیڤی", "Derketina kanala muzîkê Vîn TV li Duhokê", false, EventCategory.KURDISH)
        ),
        Pair(4, 27) to listOf(
            KurdishEvent("ev_4_27_1", 4, 27, "ڕۆژی جیهانیی نێلسۆن ماندێلا", "Roja Cîhanî ya Nelson Mandela", "ساڵیادی لەدایکبوون و بەرزڕاگرتنی فیداکاریی نێلسۆن ماندێلا", "Roja cîhanî ya rêzgirtina li têkoşîna Nelson Mandela", false, EventCategory.GLOBAL)
        ),
        Pair(4, 28) to listOf(
            KurdishEvent("ev_4_28_1", 4, 28, "ساڵیادی شۆڕشی ڕۆژئاوای کوردستان (٢٠١٢)", "Salvegera Şoreşa Rojava (2012)", "ڕزگارکردنی باژێر و شارۆچکەکانی ڕۆژئاوا بە دەستی گەلی کورد", "Salvegera rizgarkirina bajarên Rojava di 2012'an de", false, EventCategory.KURDISH)
        ),
        Pair(4, 30) to listOf(
            KurdishEvent("ev_4_30_1", 4, 30, "شەهیدبوونی سمکۆی شکاک (١٩٣٠)", "Şehîdbûna Simko Şikak (1930)", "ساڵیادی ترۆر و شەهیدبوونی ڕێبەری شۆڕشی ورمێ ئیسماعیل ئاغای شکاک (سمکۆ)", "Salvegera terorkirina rêberê şoreşê Simko Şikak li Şino", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_4_30_2", 4, 30, "دەستپێکردنی ڕاپەڕینی ئۆرەمار (١٩٣٠)", "Destpêkirina Serhildana Oremarê", "ساڵیادی دەستپێکردنی شۆڕشی نەتەوەیی ئۆرەمار", "Destpêkirina serhildana gelê Kurd li Oremarê (1930)", false, EventCategory.HISTORICAL)
        ),
        Pair(4, 31) to listOf(
            KurdishEvent("ev_4_31_1", 4, 31, "کۆچی دوایی هونەرمەند هۆزان سرحد (١٩٩٩)", "Koça Dawî ya Hozan Serhed (1999)", "ساڵیادی کۆچی دوایی ژەنیار و گۆرانیبێژ هۆزان سرحد", "Salvegera koça dawî ya hunermend Hozan Serhed", false, EventCategory.DEATH)
        ),

        // Month 5: Gelawêj (گەلاوێژ)
        Pair(5, 2) to listOf(
            KurdishEvent("ev_5_2_1", 5, 2, "کۆچی دوایی مامۆستا عەلی مەردان (١٩٨١)", "Koça Dawî ya Mamosta Elî Merdan (1981)", "ساڵیادی کۆچی دوایی گەورە پیاوی مەقامی کوردی ئوستاد عەلی مەردان", "Salvegera koça dawî ya mamosteyê meqamê Kurdî Elî Merdan", false, EventCategory.DEATH),
            KurdishEvent("ev_5_2_2", 5, 2, "ئیمزاکردنی پەیمانی لۆزان (١٩٢٣)", "Îmzakirina Peymana Lozan (1923)", "ساڵیادی پشتبەستن بە ئیمزاکردنی پەیمانی لۆزان و نادیدەگرتنی مافی گەلی کورد", "Îmzakirina peymana Lozanê û parçekirina Kurdistanê", false, EventCategory.HISTORICAL)
        ),
        Pair(5, 3) to listOf(
            KurdishEvent("ev_5_3_1", 5, 3, "جینۆسایدی ئێزدییەکان لە شەنگال", "Cînosîda Êzdiyan li Şengalê", "کۆمەڵکوژی خوشک و برایانی ئێزدی لە شەنگال لەسەر دەستی داعش (۲۰۱۴)", "Komkujiya xwîşk û birayên Êzdî li Şengalê (2014)", true, EventCategory.HOLIDAY)
        ),
        Pair(5, 8) to listOf(
            KurdishEvent("ev_5_8_1", 5, 8, "ڕۆژی جیهانیی دۆستایەتی", "Roja Cîhanî ya Dostaniyê", "ڕۆژی بەهێزکردنی ئاشتی و برایەتی لە نێوان گەلاندا", "Roja xurtkirina biratî û aştiyê di navbera gelan de", false, EventCategory.GLOBAL)
        ),
        Pair(5, 9) to listOf(
            KurdishEvent("ev_5_9_1", 5, 9, "دەستپێکردنی کەناڵی ئاسمانیی مەدیا تیڤی (١٩٩٩)", "Weşana Yekem a Medya TV (1999)", "دەستپێکردنی کەناڵی ئاسمانیی مەدیا تیڤی دوای ڕاگرتنی مەد تیڤی", "Destpêkirina weşana kanala Medya TV di 1999'an de", false, EventCategory.KURDISH)
        ),
        Pair(5, 10) to listOf(
            KurdishEvent("ev_5_10_1", 5, 10, "ڕۆژی جیهانیی شیری دایک", "Roja Cîhanî ya Şîrê Dayikê", "ڕۆژی هۆشیاری سەبارەت بە گرنگیی شیری دایک بۆ منداڵ", "Roja hişyariya li ser giringiya şîrê dayikê", false, EventCategory.GLOBAL)
        ),
        Pair(5, 15) to listOf(
            KurdishEvent("ev_5_15_1", 5, 15, "دەستپێکردنی خەباتی چەکداری (۱۵ی تەباخ)", "Destpêkirina Têkoşîna Çekdarî (15 Tebax)", "ساڵیادی دەستپێکردنی خەباتی رزگاریخوازی گەلی کورد (۱۹۸۴)", "Destpêkirina têkoşîna rizgariya neteweyî (1984)", false, EventCategory.HISTORICAL),
            KurdishEvent("ev_5_15_2", 5, 15, "کۆچی دوایی سەید عەلی ئەسغەری کوردستانی (١٩٣٧)", "Koça Dawî ya Seyîd Elî Esxer Kurdistanî", "ساڵیادی کۆچی دوایی مامۆستای گۆرانی و مەقامی ڕەسەنی سنە سەید عەلی ئەسغەری کوردستانی", "Salvegera koça dawî ya hunermendê navdar Seyîd Elî Esxer Kurdistanî", false, EventCategory.DEATH)
        ),
        Pair(5, 17) to listOf(
            KurdishEvent("ev_5_17_1", 5, 17, "کۆچی دوایی هونەرمەندی ناودار ئارام تیگران", "Koça Dawî ya Hunerwer Aram Tîgran", "ساڵیادی کۆچی دوایی هونەرمەندی گۆرانیبێژی کورد ئارام تیگران (۲۰۰۹)", "Salvegera koça dawî ya hunermend Aram Tîgran (2009)", false, EventCategory.DEATH)
        ),
        Pair(5, 21) to listOf(
            KurdishEvent("ev_5_21_1", 5, 21, "ڕۆژی جیهانیی گەنجان و لاوان", "Roja Cîhanî ya Ciwanan", "ڕۆژی ڕێزگرتن لە دەور و بەهرەی گەنجان در کۆمەڵگەدا", "Roja rêzgirtina li rola ciwanan di civakê de", false, EventCategory.GLOBAL)
        ),
        Pair(5, 22) to listOf(
            KurdishEvent("ev_5_22_1", 5, 22, "ڕۆژی جیهانیی چەپدەستەکان", "Roja Cîhanî ya Çepdestan", "ڕۆژی تەرخانکراو بۆ هەستکردن بە ڕێز لە چەپدەستەکان در جیهان", "Roja cîhanî ya taybet bo mirovên çepdest", false, EventCategory.GLOBAL)
        ),
        Pair(5, 25) to listOf(
            KurdishEvent("ev_5_25_1", 5, 25, "دامەزراندنی پارتی دیموکراتی کوردستان", "Damezrandina Partiya Demokrata Kurdistanê", "ساڵیادی دامەزراندنی پارتی دیموکراتی کوردستان (۱۹۴۶)", "Salvegera damezrandina Partiya Demokrata Kurdistanê (1946)", false, EventCategory.KURDISH),
            KurdishEvent("ev_5_25_2", 5, 25, "لەدایکبوونی سەرۆک مسعود بارزانی (١٩٤٦)", "Rojbûna Mesûd Barzanî (1946)", "ساڵیادی لەدایکبوونی سەرۆک مسعود بارزانی در مەهاباد", "Salvegera rojbûna serok Mesûd Barzanî li Mahabadê", false, EventCategory.BIRTH)
        ),
        Pair(5, 28) to listOf(
            KurdishEvent("ev_5_28_1", 5, 28, "ڕۆژی جیهانیی مرۆڤدۆستی", "Roja Cîhanî ya Mirovdostiyê", "ڕۆژی سپاسگوزاری لە هاوکاران و خێرخوازانی مرۆیی در جیهاندا", "Roja spasiya ji xebatkarên mirovî re li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(5, 29) to listOf(
            KurdishEvent("ev_5_29_1", 5, 29, "دامەزراندنی شاری قامیشلۆ (١٩٢٠)", "Avakirina Bajarê Qamişlo (1920)", "ساڵیادی دروستکردن و بناغەدانانی شاری قامیشلۆ در ڕۆژئاوای کوردستان", "Salvegera avakirina bajarê Qamişlo li Rojava", false, EventCategory.KURDISH)
        ),

        // Month 6: Xermanan (خەرمانان)
        Pair(6, 1) to listOf(
            KurdishEvent("ev_6_1_1", 6, 1, "کۆچی دوایی شاعیری گەورە شێرکۆ بێکەس", "Koça Dawî ya Şêrko Bêkes", "ساڵیادی کۆچی دوایی شاعیری گەورەی هاوچەرخی کورد شێرکۆ بێکەس (۲۰۱۳)", "Salvegera koça dawî ya helbestvanê mezin ê Kurd Şêrko Bêkes (2013)", false, EventCategory.DEATH)
        ),
        Pair(6, 3) to listOf(
            KurdishEvent("ev_6_3_1", 6, 3, "کۆچی دوایی شاعیری گەورە بێخود (١٩٥٥)", "Koça Dawî ya Helbestvan Bêxod (1955)", "ساڵیادی کۆچی دوایی شاعیری کلاسیکی کورد مەحموود بەگی سلێمانی (بێخود)", "Salvegera koça dawî ya helbestvanê Kurd Bêxod", false, EventCategory.DEATH)
        ),
        Pair(6, 8) to listOf(
            KurdishEvent("ev_6_8_1", 6, 8, "کۆچی دوایی دەرهێنەری گەورە یڵماز گۆنەی", "Koça Dawî ya Yilmaz Guney", "ساڵیادی کۆچی دوایی دەرهێنەری ناوداری کوردی خەڵاتی کان (۱۹۸۴)", "Salvegera koça dawî ya derhênerê navdar Yilmaz Guney (1984)", false, EventCategory.DEATH),
            KurdishEvent("ev_6_8_2", 6, 8, "کۆچی دوایی مامۆستا مەلا عەبدولکەریمی مدرس (٢٠٠٥)", "Koça Dawî ya Mela Ebdulkerîm Muderis", "ساڵیادی کۆچی دوایی زانا، موفتی و شیکەرەوەی دیاری دیوانی شاعیران مامۆستا مەلا عەبدولکەریمی مدرس", "Salvegera koça dawî ya zanayê mezin ê Kurd Mela Ebdulkerîm Muderis", false, EventCategory.DEATH)
        ),
        Pair(6, 13) to listOf(
            KurdishEvent("ev_6_13_1", 6, 13, "دامەزراندنی کۆمپانیای گووگڵ (١٩٩٨)", "Damezrandina Şirketa Google (1998)", "ساڵیادی دامەزراندنی گەورەترین موتۆڕی گەڕانی ئینتەرنێت گووگڵ", "Damezrandina motora lêgerînê ya Google di 1998'an de", false, EventCategory.GLOBAL)
        ),
        Pair(6, 14) to listOf(
            KurdishEvent("ev_6_14_1", 6, 14, "دەستگیرکردنی ڕێبەری دێرسیم سەید ڕەزا (١٩٣٧)", "Girtina Seyîd Riza ê Dêrsimî (1937)", "سەید ڕەزا ڕێبەری شۆڕشی دێرسیم لە خارپێت دەستگیرکرا", "Girtina rêberê serhildana Dêrsimê Seyîd Riza", false, EventCategory.HISTORICAL)
        ),
        Pair(6, 17) to listOf(
            KurdishEvent("ev_6_17_1", 6, 17, "ڕۆژی جیهانیی نەهێشتنی نەخوێندەواری", "Roja Nemana Nexwendevariyê", "ڕۆژی بەرەنگاربوونەوەی نەخوێندەواری در جیهاندا", "Roja têkoşîna li hember nexwendevariyê li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(6, 19) to listOf(
            KurdishEvent("ev_6_19_1", 6, 19, "ڕۆژی جیهانیی بەرەنگاربوونەوەی خۆکوژی", "Roja Têkoşîna li Dijî Xwekujiyê", "ڕۆژی ئاگاداری در کۆمەڵگە بۆ ڕێگریکردن لە خۆکوژی", "Roja hişyariyê bo rêgirtina li xwekuştinê", false, EventCategory.GLOBAL)
        ),
        Pair(6, 20) to listOf(
            KurdishEvent("ev_6_20_1", 6, 20, "شەهیدبوونی موسا عەنتهەر (ئاپێ موسا)", "Şehîdbûna Mûsa Anter (Apê Mûsa)", "ترۆرکردنی ڕۆژنامەنوس و نووسەری گەورە ئاپێ موسا لە ئامەد (۱۹۹۲)", "Terorkirina rojnamevan û nivîskarê mezin Apê Mûsa li Amedê (1992)", false, EventCategory.HISTORICAL)
        ),
        Pair(6, 24) to listOf(
            KurdishEvent("ev_6_24_1", 6, 24, "ڕۆژی جیهانیی دیموکراسی", "Roja Cîhanî ya Demokrasiyê", "ڕۆژی پەرەپێدانی ئازادی و سەروەریی یاسا در جیهاندا", "Roja geşepêdana azadî û demokrasiyê li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(6, 25) to listOf(
            KurdishEvent("ev_6_25_1", 6, 25, "ڕیفراندۆمی سەربەخۆیی کوردستان", "Referandûma Serxwebûna Kurdistanê", "دەنگدانی مێژوویی گەلی کوردستان بۆ سەربەخۆیی (۲۰۱۷)", "Dengdana dîrokî ya gelê Kurdistanê ji bo serxwebûnê (2017)", true, EventCategory.HOLIDAY)
        ),
        Pair(6, 26) to listOf(
            KurdishEvent("ev_6_26_1", 6, 26, "ترۆرکردنی د. صادق شەرەفكەندی", "Terorkirina Dr. Sadiq Şerefkendî", "ساڵیادی ترۆرکردنی د. صادق شەرەفكەندی لە بەرلین (۱۹۹۲)", "Salvegera terorkirina Dr. Sadiq Şerefkendî li Berlinê (1992)", false, EventCategory.HISTORICAL)
        ),
        Pair(6, 29) to listOf(
            KurdishEvent("ev_6_29_1", 6, 29, "ڕزگارکردنی قودس لەلایەن سەلاحەدینی ایوبی (١١٨٧)", "Girtina Beyt-ul-Muqeddes ji aliyê Selahedîn Eyûbî", "ساڵیادی فەتحی قودس بە دەستی فەرماندەی ناوداری کورد سەلاحەدینی ایوبی", "Girtina bajarê Beyt-ul-Muqeddesê ji aliyê Siltan Selahedîn Eyûbî ve (1187)", false, EventCategory.HISTORICAL)
        ),
        Pair(6, 30) to listOf(
            KurdishEvent("ev_6_30_1", 6, 30, "ڕۆژی جیهانیی نەخۆشیی ئۆلزهایمەر", "Roja Cîhanî ya Alzaymerê", "ڕۆژی ئاگاداری و پشدانی نەخۆشانی لەبیرچوونەوە", "Roja hişyariya li ser nexweşiya Alzaymerê", false, EventCategory.GLOBAL)
        ),

        // Month 7: Rezber (ڕەزبەر)
        Pair(7, 1) to listOf(
            KurdishEvent("ev_7_1_1", 7, 1, "ڕۆژی جیهانیی ئاشتی", "Roja Cîhanî ya Aştiyê", "ڕۆژی جیهانیی خەبات بۆ ئاشتی و تەبا لە جیهان", "Roja cîhanî ya têkoşîna ji bo aştiyê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 5) to listOf(
            KurdishEvent("ev_7_5_1", 7, 5, "ڕۆژی جیهانیی گەشتیاری", "Roja Cîhanî ya Geştiyariyê", "ڕۆژی نیشاندانی فەرهەنگ و سروشتی وڵاتان بۆ گەشتیاران", "Roja cîhanî ya nasandina çand û geştiyariyê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 9) to listOf(
            KurdishEvent("ev_7_9_1", 7, 9, "ڕۆژی جیهانیی بەساڵاچووان", "Roja Cîhanî ya Pîr û Kalan", "ڕۆژی ڕێزگرتن لە ئەزموون و تەمەنی مامۆستایان و باوکان و دایکانی بەساڵاچوو", "Roja rêzgirtina li temenê pîr û kalan li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 11) to listOf(
            KurdishEvent("ev_7_11_1", 7, 11, "کۆچی دوایی مام جەلال تاڵەبانی (٢٠١٧)", "Koça Dawî ya Celal Talebanî (Mam Celal)", "ساڵیادی کۆچی دوایی ڕێبەری بزووتنەوەی ڕزگاریخوازی کورد و ٨ەمین سەرۆککۆماری عێراق مام جەلال", "Salvegera koça dawî ya serokkomarê berê ê Îraqê Celal Talebanî", true, EventCategory.HOLIDAY)
        ),
        Pair(7, 13) to listOf(
            KurdishEvent("ev_7_13_1", 7, 13, "ڕۆژی جیهانیی مامۆستایان", "Roja Cîhanî ya Mamostayan", "ڕۆژی پیرۆزبایی لە هەوڵ و فیداکاریی مامۆستایان در پەروەردەدا", "Roja spasiyê ji bo xebata mamosteyan li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 15) to listOf(
            KurdishEvent("ev_7_15_1", 7, 15, "دەستپێکردنی بەرخۆدانی مێژوویی کۆبانێ", "Destpêkirina Berxwedana Dîrokî ya Kobanê", "بەرگری سەختی کچان و کوڕانی کورد لە کۆبانێ لە دژی داعش (۲۰۱۴)", "Berxwedana dîrokî ya Kobanê li dijî DAIŞê (2014)", false, EventCategory.HISTORICAL)
        ),
        Pair(7, 17) to listOf(
            KurdishEvent("ev_7_17_1", 7, 17, "کۆچی دوایی شێخ مەحموودی حەفید (١٩٥٦)", "Koça Dawî ya Şêx Mehmûd Berzencî", "ساڵیادی کۆچی دوایی پاشای کوردستان و ڕێبەری شۆڕشی باشوور شێخ مەحموودی حەفید", "Salvegera koça dawî ya keyê Kurdistanê Şêx Mehmûdê Berzencî", false, EventCategory.HISTORICAL)
        ),
        Pair(7, 19) to listOf(
            KurdishEvent("ev_7_19_1", 7, 19, "کۆچی دوایی نووسەری ناودار مەحمەد ئوزون", "Koça Dawî ya Nivîskar Mehmed Uzun", "ساڵیادی کۆچی دوایی ڕوماننووسی کوردی ئامەد مەحمەد ئوزون (۲۰۰۷)", "Salvegera koça dawî ya romannivîsê Kurd Mehmed Uzun (2007)", false, EventCategory.DEATH),
            KurdishEvent("ev_7_19_2", 7, 19, "ڕۆژی جیهانیی کچە منداڵەکان", "Roja Navneteweyî ya Zaroka Keç", "ڕۆژی بەهێزکردنی مافەکان و پەروەردەی کچانی منداڵ در جیهاندا", "Roja piştevaniya mafên zarokên keç li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 23) to listOf(
            KurdishEvent("ev_7_23_1", 7, 23, "ڕۆژی جیهانیی گۆچان سپی (نابینایان)", "Roja Kopalê Sipî (Nabînayan)", "ڕۆژی ئاگاداری و گونجاندنی ژینگە بۆ خاوەن پێداویستیی نابینایی", "Roja taybet bo mafên mirovên nabîna li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 24) to listOf(
            KurdishEvent("ev_7_24_1", 7, 24, "ڕۆژی جیهانیی خۆراک", "Roja Cîhanî ya Xwarinê", "ڕۆژی دابینکردنی تەندروست و یەکسانی خۆراک بۆ سەرانسەری جیهان", "Roja cîhanî ya parastina ewlehiya xwarinê", false, EventCategory.GLOBAL)
        ),
        Pair(7, 28) to listOf(
            KurdishEvent("ev_7_28_1", 7, 28, "کۆچی دوایی گۆرانیبێژ طاهیر توفیق (١٩٨٧)", "Koça Dawî ya Hunerwer Tahir Tofîq", "ساڵیادی کۆچی دوایی مەقامزان و گۆرانیبێژی ڕەسەنی کورد ئوستاد طاهیر توفیق", "Salvegera koça dawî ya hunermendê meqamê Tahir Tofîq", false, EventCategory.DEATH)
        ),
        Pair(7, 30) to listOf(
            KurdishEvent("ev_7_30_1", 7, 30, "کۆچی دوایی شاعیری نەتەوەیی جگەرخوێن", "Koça Dawî ya Helbestvan Cigerxwîn", "ساڵیادی کۆچی دوایی شاعیری گەورەی کورد جگەرخوێن (۱۹۸۴)", "Salvegera koça dawî ya helbestvanê mezin Cigerxwîn (1984)", false, EventCategory.DEATH)
        ),

        // Month 8: Gellarêzan (گەڵاڕێزان)
        Pair(8, 1) to listOf(
            KurdishEvent("ev_8_1_1", 8, 1, "ڕۆژی جیهانیی کۆبانێ", "Roja Cîhanî ya Kobanê", "ڕۆژی هاوکاری جیهانی بۆ بەرخۆدانی کۆبانێ (۱ی نوڤەمبەر)", "Roja piştgiriya cîhanî ji bo berxwedana Kobanê", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_8_1_2", 8, 1, "دامەزراندنی زانکۆی سلێمانی (١٩٦٨)", "Damezrandina Zanîngeha Silêmaniyê", "ساڵیادی دامەزراندنی زانکۆی سلێمانی وەک یەکەم زانکۆ در باشووری کوردستان", "Damezrandina yekem zanîngeha Kurdî li Silêmaniyê", false, EventCategory.KURDISH)
        ),
        Pair(8, 2) to listOf(
            KurdishEvent("ev_8_2_1", 8, 2, "دامەزراندنی ڕێکخراوی نەتەوە یەکگرتووەکان (UN) (١٩٤٥)", "Damezrandina Neteweyên Yekbûyî (UN)", "ساڵیادی کەوتنەکاری ڕێکخراوی نەتەوە یەکگرتووەکان در جیهاندا", "Damezrandina rêxistina mezin a cîhanê UN di 1945'an de", false, EventCategory.GLOBAL)
        ),
        Pair(8, 6) to listOf(
            KurdishEvent("ev_8_6_1", 8, 6, "ڕۆژبوونی هونەرمەند ئەحمەد کایا", "Rojbûna Hunerwer Ehmed Kaya", "ساڵیادی لەدایکبوونی گۆرانیبێژی ناوداری کورد ئەحمەد کایا (۱۹۵۷)", "Salvegera rojbûna hunermendê navdar Ehmed Kaya (1957)", false, EventCategory.BIRTH)
        ),
        Pair(8, 7) to listOf(
            KurdishEvent("ev_8_7_1", 8, 7, "کۆچی دوایی شاعیر ئەحمەد هەردی (٢٠٠٦)", "Koça Dawî ya Helbestvan Ehmed Herdî", "ساڵیادی کۆچی دوایی شاعیری گۆرانخواز ئەحمەد هەردی", "Salvegera koça dawî ya helbestvanê navdar Ehmed Herdî", false, EventCategory.DEATH)
        ),
        Pair(8, 8) to listOf(
            KurdishEvent("ev_8_8_1", 8, 8, "کۆچی دوایی شاعیر ئەرژەن ئاری (٢٠١٢)", "Koça Dawî ya Helbestvan Arjen Arî", "ساڵیادی کۆچی دوایی شاعیری دەنگی باکوور ئەرژەن ئاری", "Salvegera koça dawî ya helbestvan Arjen Arî", false, EventCategory.DEATH)
        ),
        Pair(8, 9) to listOf(
            KurdishEvent("ev_8_9_1", 8, 9, "کۆچی دوایی شاعیر جەلال مەلەکشا (٢٠٢٠)", "Koça Dawî ya Helbestvan Celal Melekşa", "ساڵیادی کۆچی دوایی شاعیری نەتەوەیی و خەباتگێڕی سنە جەلال مەلەکشا", "Salvegera koça dawî ya helbestvanê mezin Celal Melekşa", false, EventCategory.DEATH),
            KurdishEvent("ev_8_9_2", 8, 9, "کۆچی دوایی د. نەجمەدین کەریم (٢٠٢٠)", "Koça Dawî ya Dr. Necmedîn Kerîm", "ساڵیادی کۆچی دوایی پارێزگاری پێشووی کەرکووک د. نەجمەدین کەریم", "Salvegera koça dawî ya siyasetmedar Dr. Necmedîn Kerîm", false, EventCategory.DEATH),
            KurdishEvent("ev_8_9_3", 8, 9, "کۆچی دوایی زانا قەناتی کوردۆ (١٩٨٥)", "Koça Dawî ya Qanatê Kurdo", "ساڵیادی کۆچی دوایی کوردناس و زمانیاری گەورەی زانکۆی لێنینگراد قەناتی کوردۆ", "Salvegera koça dawî ya zimannasê mezin ê Kurd Qanatê Kurdo", false, EventCategory.DEATH)
        ),
        Pair(8, 10) to listOf(
            KurdishEvent("ev_8_10_1", 8, 10, "کۆچی دوایی هونەرمەند ئەحمەد کایا", "Koça Dawî ya Hunerwer Ehmed Kaya", "ساڵیادی کۆچی دوایی ئەحمەد کایا لە پاریس (۲۰۰۰)", "Salvegera koça dawî ya Ehmed Kaya li Parîsê (2000)", false, EventCategory.DEATH)
        ),
        Pair(8, 15) to listOf(
            KurdishEvent("ev_8_15_1", 8, 15, "لە سێدارەدانی سەید ڕەزای دێرسیم", "Sêdaradana Seyîd Riza ê Dêrsimî", "ساڵیادی لە سێدارەدانی ڕێبەری دێرسیم سەید ڕەزا لە خارپێت (۱۹۳۷)", "Sêdaradana rêberê Dêrsimê Seyîd Riza (1937)", false, EventCategory.HISTORICAL)
        ),
        Pair(8, 16) to listOf(
            KurdishEvent("ev_8_16_1", 8, 16, "دەرچوونی گۆڤاری ژین لە ئەستەمبوڵ (١٩١٨)", "Derketina Kovara JÎNê li Stembolê", "ساڵیادی دەرچوونی گۆڤاری ڕۆشنبیری و کۆمەڵایەتیی ژین در ئەستەمبوڵ", "Derketina kovara çandî JÎN di 1918'an de", false, EventCategory.KURDISH)
        ),
        Pair(8, 19) to listOf(
            KurdishEvent("ev_8_19_1", 8, 19, "کۆچی دوایی شاعیر زیوەر (١٩٤٨)", "Koça Dawî ya Helbestvan Zîwer", "ساڵیادی کۆچی دوایی شاعیری نەتەوەپەروەر زیوەر", "Salvegera koça dawî ya helbestvan Zîwer", false, EventCategory.DEATH)
        ),
        Pair(8, 21) to listOf(
            KurdishEvent("ev_8_21_1", 8, 21, "کۆچی دوایی شاعیر دڵدار (دانەری سروودی ئەی ڕەقیب) (١٩٤٨)", "Koça Dawî ya Helbestvan Dildar (1948)", "ساڵیادی کۆچی دوایی شاعیر و تێکۆشەر یونس ڕەئوف (دڵدار) دانەری سروودی نەتەوەیی ئەی ڕەقیب", "Salvegera koça dawî ya afirînerê sirûda Ey Reqîb Dildar", true, EventCategory.HOLIDAY)
        ),
        Pair(8, 22) to listOf(
            KurdishEvent("ev_8_22_1", 8, 22, "فاجعەی سووتانی سینەمای عاموودێ (١٩٦٠)", "Şewata Karesatbara Sînemaya Amûdê", "سووتانی سینەمای عاموودێ لە ڕۆژئاوا کە تێیدا زیاتر لە ۲۰۰ منداڵی کورد شەهید بوون", "Şewata sînemaya Amûdê û şehîdbûna zarokên Kurd", false, EventCategory.HISTORICAL)
        ),
        Pair(8, 23) to listOf(
            KurdishEvent("ev_8_23_1", 8, 23, "ڕۆژی جیهانیی شەکرە", "Roja Cîhanî ya Diyabetê", "ڕۆژی ئاگاداری و کۆنترۆڵکردنی نەخۆشیی شەکرە در جیهاندا", "Roja cîhanî ya hişyariya li ser diyabetê", false, EventCategory.GLOBAL)
        ),
        Pair(8, 27) to listOf(
            KurdishEvent("ev_8_27_1", 8, 27, "کۆچی دوایی شاعیری گەورە عەبدوڵڵا گۆران", "Koça Dawî ya Helbestvan Ebdulla Goran", "ساڵیادی کۆچی دوایی داهێنەری شێعری نوێی کوردی گۆران (۱۹۶۲)", "Salvegera koça dawî ya helbestvan Goran (1962)", false, EventCategory.DEATH)
        ),

        // Month 9: Sermawez (سەرماوەز)
        Pair(9, 4) to listOf(
            KurdishEvent("ev_9_4_1", 9, 4, "ڕۆژی جیهانیی بەرەنگاربوونەوەی توندوتیژی دژ بە ژنان", "Roja Dijî Zordariya li Ser Jinan", "ڕۆژی هەڵمەتی جیهانی بۆ قەدەغەکردنی توندوتیژی لەسەر ژنان", "Roja cîhanî ya têkoşîna li hember tundûtûjiya li ser jinan", false, EventCategory.GLOBAL)
        ),
        Pair(9, 5) to listOf(
            KurdishEvent("ev_9_5_1", 9, 5, "شەهیدبوونی د. شڤان (١٩٧١)", "Kuştina Siyasetmedar Dr. Şivan", "ساڵیادی شەهیدبوونی سیاسەتمەدار و تێکۆشەری کورد د. شڤان", "Salvegera kuştina siyasetmedarê Kurd Dr. Şivan", false, EventCategory.HISTORICAL)
        ),
        Pair(9, 8) to listOf(
            KurdishEvent("ev_9_8_1", 9, 8, "کۆچی دوایی عەبدوڵڵا جەودەت (١٩٣٢)", "Koça Dawî ya Evdila Cewdet (1932)", "ساڵیادی کۆچی دوایی پزیشک، شاعیر و ڕۆشنبیری کورد عەبدوڵڵا جەودەت", "Salvegera koça dawî ya nivîskar û bijîşk Evdila Cewdet", false, EventCategory.DEATH)
        ),
        Pair(9, 10) to listOf(
            KurdishEvent("ev_9_10_1", 9, 10, "ڕۆژی جیهانیی بەرەنگاربوونەوەی ئایدز", "Roja Cîhanî ya Dijî AIDSê", "ڕۆژی هۆشیاری سەبارەت بە بەرگری لە نەخۆشیی ئایدز", "Roja cîhanî ya hişyariya li ser nexweşiya AIDSê", false, EventCategory.GLOBAL)
        ),
        Pair(9, 12) to listOf(
            KurdishEvent("ev_9_12_1", 9, 12, "ڕۆژی جیهانیی خاوەن پێداویستییە تایبەتەکان", "Roja Cîhanî ya Kêmendaman", "ڕۆژی ڕێزگرتن در ماف و بەهرەی خاوەن پێداویستییە تایبەتەکان", "Roja taybet bo rêzgirtina li mafên kêmendaman", false, EventCategory.GLOBAL)
        ),
        Pair(9, 15) to listOf(
            KurdishEvent("ev_9_15_1", 9, 15, "دەرچوونی گۆڤاری ستێر (١٩٤٣)", "Derketina Kovara Stêr (1943)", "دەرچوونی گۆڤاری ئەدەبیی ستێر بە سەرپەرشتی کاموران بەدرخان", "Derketina kovara Stêr ji aliyê Dr. Kamûran Bedirxan ve", false, EventCategory.KURDISH)
        ),
        Pair(9, 19) to listOf(
            KurdishEvent("ev_9_19_1", 9, 19, "ڕۆژی جیهانیی مافەکانی مرۆڤ", "Roja Cîhanî ya Mafên Mirovan", "ساڵیادی پەسندکردنی ڕاگەیەندراوی جیهانیی مافەکانی مرۆڤ", "Roja cîhanî ya parastina mafên mirovan", false, EventCategory.GLOBAL)
        ),
        Pair(9, 20) to listOf(
            KurdishEvent("ev_9_20_1", 9, 20, "ڕۆژی جیهانیی کێوەکان و چیاکان", "Roja Cîhanî ya Çiyayan", "ڕۆژی بەرزڕاگرتنی سروشتی چیاکان و ژینگەی کوێستانەکان", "Roja rêzgirtina li xwezaya çiyayan li cîhanê", false, EventCategory.GLOBAL)
        ),
        Pair(9, 26) to listOf(
            KurdishEvent("ev_9_26_1", 9, 26, "ڕۆژی ئاڵای کوردستان", "Roja Ala Kurdistanê", "ساڵیادی بەرزکردنەوە و ڕێزگرتن لە ئاڵای پیرۆزی کوردستان", "Salvegera bilindkirin û rêzgirtina li ala Kurdistanê", true, EventCategory.HOLIDAY)
        ),
        Pair(9, 27) to listOf(
            KurdishEvent("ev_9_27_1", 9, 27, "کۆچی دوایی شاعیر فایق بێکەس (١٩٤٨)", "Koça Dawî ya Helbestvan Fayiq Bêkes", "ساڵیادی کۆچی دوایی شاعیری نیشتمانی فایق بێکەس باوکی شاعیری ناودار شێرکۆ بێکەس", "Salvegera koça dawî ya helbestvan Fayiq Bêkes", false, EventCategory.DEATH)
        ),
        Pair(9, 28) to listOf(
            KurdishEvent("ev_9_28_1", 9, 28, "ساڵیادی کۆمەڵکوژی روبۆسکی", "Salvegera Komkujiya Roboskê", "شەهیدبوونی ۳۴ گەنج و کۆڵبەری کورد لە روبۆسکی (۲۰۱۱)", "Şehîdbûna 34 xort û kolberên Kurd li Roboskê (2011)", false, EventCategory.HISTORICAL)
        ),
        Pair(9, 30) to listOf(
            KurdishEvent("ev_9_30_1", 9, 30, "شەوی چڵە (شەوی یەڵدا)", "Şeva Çillê (Şeva Yeldayê)", "درێژترین شەوی ساڵ و جەژنی میهر و ڕووناکی", "Dirêjahiya şeva salê û cejna ronahiyê", false, EventCategory.KURDISH)
        ),

        // Month 10: Befranbar (بەفرانبار)
        Pair(10, 2) to listOf(
            KurdishEvent("ev_10_2_1", 10, 2, "کۆچی دوایی ئەحمەدی خانی", "Koça Dawî ya Ehmedê Xanî", "ساڵیادی کۆچی دوایی نووسەری مەم و زێن ئەحمەدی خانی (۱۷۰۷)", "Salvegera koça dawî ya nivîskarê Mem û Zîn Ehmedê Xanî (1707)", false, EventCategory.DEATH)
        ),
        Pair(10, 4) to listOf(
            KurdishEvent("ev_10_4_1", 10, 4, "لەدایکبوونی حەزرەتی عیسا و کریسمس", "Rojbûna Hz. Îsa Mesîh û Kirîsmes", "جەژنی لەدایکبوونی حەزرەتی عیسا مەسیح", "Cejna rojbûna Hz. Îsa Mesîh û Kirîsmes", true, EventCategory.HOLIDAY)
        ),
        Pair(10, 9) to listOf(
            KurdishEvent("ev_10_9_1", 10, 9, "شەهیدبوونی سەکینە جانسز و هەڤاڵانی لە پاریس", "Şehîdbûna Sakîne Cansiz û Hevalên Wê", "تێرۆرکردنی سێ ژنە تێکۆشەری کورد لە پاریس (۲۰۱۳)", "Terorkirina sê jinên şoreşger li Parîsê (2013)", false, EventCategory.HISTORICAL)
        ),
        Pair(10, 10) to listOf(
            KurdishEvent("ev_10_10_1", 10, 10, "کۆچی دوایی شاعیر بەختیار زیوەر (١٩٥٢)", "Koça Dawî ya Helbestvan Bextiyar Zîwer", "ساڵیادی کۆچی دوایی شاعیر بەختیار زیوەر کوڕی شاعیری گەورە زیوەر", "Salvegera koça dawî ya helbestvan Bextiyar Zîwer", false, EventCategory.DEATH)
        ),
        Pair(10, 11) to listOf(
            KurdishEvent("ev_10_11_1", 10, 11, "سەری ساڵی نوێی زایینی", "Destpêka Sala Nû ya Zayînî", "سەری ساڵی نوێی زایینی در سراسری جیهاندا", "Destpêka sala nû ya zayînî li seranserê cîhanê", true, EventCategory.HOLIDAY)
        ),
        Pair(10, 13) to listOf(
            KurdishEvent("ev_10_13_1", 10, 13, "چاپی یەکەمی کتێبی مەم و زێن (١٩٢٠)", "Çapa Yekem a Pirtûka Mem û Zîn (1920)", "ساڵیادی دەرچوونی یەکەم چاپی مەم و زێنی ئەحمەدی خانی بە زمانی کوردی", "Belavbûna yekem çapa pirtûka Mem û Zîn bi zimanê Kurdî", false, EventCategory.KURDISH)
        ),
        Pair(10, 15) to listOf(
            KurdishEvent("ev_10_15_1", 10, 15, "کۆچی دوایی شاعیری گەورە مەلای جزیری", "Koça Dawî ya Melayê Cizîrî", "ساڵیادی کۆچی دوایی عاریف و شاعیری گەورەی کورد مەلای جزیری", "Salvegera koça dawî ya helbestvanê mezin Melayê Cizîrî", false, EventCategory.DEATH)
        ),
        Pair(10, 19) to listOf(
            KurdishEvent("ev_10_19_1", 10, 19, "کۆچی دوایی حەسیب قەرەداغی (١٩٧٠)", "Koça Dawî ya Hesîb Qeredaxî (1970)", "ساڵیادی کۆچی دوایی شاعیری نیشتمانی حەسیب قەرەداغی", "Salvegera koça dawî ya helbestvan Hesîb Qeredaxî", false, EventCategory.DEATH)
        ),
        Pair(10, 23) to listOf(
            KurdishEvent("ev_10_23_1", 10, 23, "کۆچی دوایی مامۆستا محەمەد ماملی (١٩٩٩)", "Koça Dawî ya Hunerwer Mihemed Mamlê (1999)", "ساڵیادی کۆچی دوایی گۆرانیبێژی ناودار و خۆشەویستی مهاباد ئوستاد محەمەد ماملی", "Salvegera koça dawî ya hunermendê mezin Mihemed Mamlê", true, EventCategory.HOLIDAY)
        ),
        Pair(10, 24) to listOf(
            KurdishEvent("ev_10_24_1", 10, 24, "کۆچی دوایی محەمەد قازی (١٩٩٨)", "Koça Dawî ya Mihemed Qazî (1998)", "ساڵیادی کۆچی دوایی وەرگێڕی ناوداری کورد محەمەد قازی", "Salvegera koça dawî ya wergêr û nivîskarê navdar Mihemed Qazî", false, EventCategory.DEATH)
        ),

        // Month 11: Rêbendan (ڕێبەندان)
        Pair(11, 2) to listOf(
            KurdishEvent("ev_11_2_1", 11, 2, "دامەزراندنی کۆماری کوردستان لە مەهاباد", "Damezrandina Komara Kurdistanê li Mahabadê", "ساڵیادی ڕاگەیاندنی کۆماری کوردستان لە مەهاباد لە ساڵی ۱۹۴۶", "Salvegera ragihandina Komara Kurdistanê li Mahabadê di 1946'an de", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_11_2_2", 11, 2, "هەڵکردنی ئاڵای کوردستان لە مەهاباد", "Bilindkirina Ala Kurdistanê li Mahabadê", "ساڵیادی هەڵکردنی ئاڵای پیرۆزی کوردستان لە گۆڕەپانی چوارچرا", "Salvegera bilindkirina Ala Kurdistanê li meydana Çarçira", true, EventCategory.HOLIDAY)
        ),
        Pair(11, 6) to listOf(
            KurdishEvent("ev_11_6_1", 11, 6, "رزگارکردنی یەکجارەکی شاری کۆبانێ", "Azadkirina Yekcarî ya Bajêrê Kobanê", "ساڵیادی رزگارکردنی کۆبانێ لە دەستی تیرۆریستانی داعش (۲۰۱۵)", "Azadkirina Kobanê ji destê tewanbarên DAIŞê (2015)", true, EventCategory.HOLIDAY)
        ),
        Pair(11, 15) to listOf(
            KurdishEvent("ev_11_15_1", 11, 15, "ڕۆژی جیهانیی بەرەنگاربوونەوەی شێرپەنجە", "Roja Cîhanî ya Dijî Penceşêrê", "ڕۆژی ئاگاداری در کۆمەڵگە بۆ پشکنین و درمانکردنی شێرپەنجە", "Roja cîhanî ya hişyariya li ser penceşêrê", false, EventCategory.GLOBAL)
        ),
        Pair(11, 16) to listOf(
            KurdishEvent("ev_11_16_1", 11, 16, "کۆچی دوایی شاعیر ئەحمەد موختار جاف (١٩٣٥)", "Koça Dawî ya Helbestvan Ehmed Muxtar Caf", "ساڵیادی کۆچی دوایی شاعیر و تێکۆشەر ئەحمەد موختار جاف", "Salvegera koça dawî ya helbestvan Ehmed Muxtar Caf", false, EventCategory.DEATH)
        ),
        Pair(11, 21) to listOf(
            KurdishEvent("ev_11_21_1", 11, 21, "ڕۆژی جیهانیی زمانی دایک", "Roja Cîhanî ya Zimanê Dayikê", "ڕۆژی پاراستنی زمانی دایک لە جیهان", "Roja parastina zimanên dayikê li cîhanê", false, EventCategory.GLOBAL)
        ),

        // Month 12: Reşeme (ڕەشەمە)
        Pair(12, 1) to listOf(
            KurdishEvent("ev_12_1_1", 12, 1, "دەستپێکردنی ڕاپەڕینی مەزنی کوردستان لە ڕانیە", "Destpêkirina Raperîna Kurdistanê li Ranyayê", "دەستپێکردنی ڕاپەڕینی ۱۹۹۱ لە ڕانیە", "Destpêkirina Raperîna Mezin a Kurdistanê li Ranyayê (1991)", true, EventCategory.HOLIDAY),
            KurdishEvent("ev_12_1_2", 12, 1, "ڕۆژی جیهانیی دادپەروەریی کۆمەڵایەتی", "Roja Cîhanî ya Edaleta Civakî", "ڕۆژی هەوڵدان بۆ یەکسانی و نەمانی جیاوازی در کۆمەڵگەدا", "Roja cîhanî ya pêkanîna edaleta civakî", false, EventCategory.GLOBAL)
        ),
        Pair(12, 2) to listOf(
            KurdishEvent("ev_12_2_1", 12, 2, "کۆچی دوایی مامۆستا هەژار موکریانی (١٩٩١)", "Koça Dawî ya Hejar Mukriyanî (1991)", "ساڵیادی کۆچی دوایی لێکۆڵەر، وەرگێڕی یاساکانی ئیبن سینا و چوارینەکانی خەییام و شاعیری گەورە هەژار", "Salvegera koça dawî ya helbestvan û wergêrê mezin Hejar Mukriyanî", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 6) to listOf(
            KurdishEvent("ev_12_6_1", 12, 6, "لەدایکبوونی مێژوونووس شەرەفخانی بدلیسی (١٥٤٢)", "Rojbûna Dîroknivîs Şerefxan Bitlîsî (1542)", "ساڵیادی لەدایکبوونی میر شەرەفخانی بدلیسی دانەری کتێبی گرانبەهای شەرەفنامە", "Salvegera rojbûna nivîskarê Şerefnameyê Mîr Şerefxan Bitlîsî", false, EventCategory.BIRTH)
        ),
        Pair(12, 7) to listOf(
            KurdishEvent("ev_12_7_1", 12, 7, "کۆچی دوایی شاعیر مەدهۆش (١٩٩٤)", "Koça Dawî ya Helbestvan Medhoş (1994)", "ساڵیادی کۆچی دوایی شاعیری سۆزداری کورد محەممەد ئەمین پێنجوێنی (مەدهۆش)", "Salvegera koça dawî ya helbestvan Medhoş", false, EventCategory.DEATH)
        ),
        Pair(12, 8) to listOf(
            KurdishEvent("ev_12_8_1", 12, 8, "ڕۆژی جیهانیی ژنانی تێکۆشەر", "Roja Cîhanî ya Jinên Têkoşer", "ڕۆژی ٨ی ئادار و تێکۆشانی ژنان بۆ یەکسانی و ئازادی", "Roja 8'ê Adarê û têkoşîna jinan ji bo wekhevî û azadiyê", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 10) to listOf(
            KurdishEvent("ev_12_10_1", 12, 10, "کۆچی دوایی هونەرمەندی ناودار محەمەد شێخۆ", "Koça Dawî ya Hunerwer Mihemed Şêxo", "ساڵیادی کۆچی دوایی گۆرانیبێژی شۆڕشگێڕ محەمەد شێخۆ (۱۹۸۹)", "Salvegera koça dawî ya hunermendê navdar Mihemed Şêxo (1989)", false, EventCategory.DEATH),
            KurdishEvent("ev_12_10_2", 12, 10, "کۆچی دوایی سەید عەلی فندکی (١٩٦٨)", "Koça Dawî ya Seyîd Eliyê Findikî (1968)", "ساڵیادی کۆچی دوایی شاعیری ئاینی و نەتەوەیی سەید عەلی فندکی", "Salvegera koça dawî ya helbestvan Seyîd Eliyê Findikî", false, EventCategory.DEATH),
            KurdishEvent("ev_12_10_3", 12, 10, "کۆچی دوایی سیامەند ڕەحمان (٢٠٢٠)", "Koça Dawî ya Siyamend Rehman (2020)", "ساڵیادی کۆچی دوایی قارەمانی پارالمپیکی جیهان سیامەند ڕەحمان لە شنۆ", "Salvegera koça dawî ya qahremanê paralîmpîk Siyamend Rehman", false, EventCategory.DEATH)
        ),
        Pair(12, 11) to listOf(
            KurdishEvent("ev_12_11_1", 12, 11, "ڕێککەوتنامەی ۱۱ی ئادار", "Rêkeftina 11'ê Adarê", "ڕێککەوتنامەی مێژوویی ئۆتۆنۆمی کوردستان لە ساڵی ۱۹۷۰", "Rêkeftina dîrokî ya otonomiya Kurdistanê di 1970'yî de", false, EventCategory.HISTORICAL)
        ),
        Pair(12, 12) to listOf(
            KurdishEvent("ev_12_12_1", 12, 12, "کۆچی دوایی سەلاحەدینی ایوبی (١١٩٣)", "Koça Dawî ya Siltan Selahedîn Eyûbî (1193)", "ساڵیادی کۆچی دوایی فەرماندەی گەورە و سوڵتانی ئەیوبی سەلاحەدین لە دیمەشق", "Salvegera koça dawî ya Siltan Selahedîn Eyûbî li Şamê", false, EventCategory.HISTORICAL)
        ),
        Pair(12, 14) to listOf(
            KurdishEvent("ev_12_14_1", 12, 14, "کۆچی دوایی مەلا مستەفا بارزانی", "Koça Dawî ya Mela Mistefa Barzanî", "ساڵیادی کۆچی دوایی ڕێبەری شۆڕشی ئەیلوول مەلا مستەفا بارزانی (۱۹۷۹)", "Salvegera koça dawî ya Mela Mistefa Barzanî (1979)", false, EventCategory.DEATH)
        ),
        Pair(12, 19) to listOf(
            KurdishEvent("ev_12_19_1", 12, 19, "ڕۆژی جلوبەرگی ڕەسەنی کوردی", "Roja Cilên Kurdî", "ڕۆژی بەربەرزی و پۆشینی جلوبەرگی ڕەسەن و کلتوریی کوردی", "Roja lêkirin û rêzgirtina li cil û bergên resen ên Kurdî", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 25) to listOf(
            KurdishEvent("ev_12_25_1", 12, 25, "کیمیابارانی هەڵەبجەی شەهید", "Kîmyabarankirina Helebceya Şehîd", "ساڵیادی کارەساتی کیمیابارانی شارۆچکەی هەڵەبجە (۱۹۸۸)", "Salvegera karesata kîmyabarana Helebceyê (1988)", true, EventCategory.HOLIDAY)
        ),
        Pair(12, 29) to listOf(
            KurdishEvent("ev_12_29_1", 12, 29, "شەوی نەورۆز و داگیرساندنی ئاگری نەورۆز", "Şeva Newrozê û Dadana Agirê Newrozê", "ئێوارەی داگیرساندنی ئاگری سەرکەوتن و ئازادی نەورۆز", "Êvara dadana agirê serkeftin û azadiya Newrozê", true, EventCategory.HOLIDAY)
        )
    )

    private val topicsSorani = listOf(
        Pair("یادکردی مێژوویی و فەرهەنگی کوردستان", "یادکردنەوەی کەلەپوور، کەسایەتییەکان و مێژووی پرشنگداری گەلی کورد"),
        Pair("مێژووی ئەدەبیاتی کوردی و شاعیران", "ڕێزگرتن لە شاعیران و ئەدیبانی گەورەی ئەدەبی کلاسیک و هاوچەرخی کوردی"),
        Pair("سروشت، فۆلکلۆری و که‌له‌پووری کوردستان", "یادکردنەوەی دابۆنەریت، جەژنە کەلەپوورییەکان و هونەری ڕەسەنی کوردی"),
        Pair("مێژووی سەرهەڵدان، تێکۆشان و بەرخۆدان", "ڕێزلێنان لە تێکۆشەران، سەرکردەکان و قارەمانانی ڕێگەی ئازادی"),
        Pair("فەرهەنگ، هونەر و مۆسیقای کوردی", "گەشەپێدان و پاراستنی فەرهەنگ، مۆسیقا، ڕەسەناتی و هونەری کوردی"),
        Pair("یادکردی زانایان، نووسەران و ڕۆشنبیرانی کورد", "ڕێزگرتن لە مامۆستایان، زانایان، نووسەران و کەسایەتییە نەتەوەییەکانی کوردستان")
    )

    private val topicsKurmanji = listOf(
        Pair("Bûyera Dîrokî, Keşahsiyet û Çanda Kurdistanê", "Bîranîna kesayetî, çand, dîrok û kevneşopiya delal a gelê Kurd"),
        Pair("Dîroka Edebiyata Kurdî û Helbestvanan", "Rêzgirtina li helbestvan û edîbên mezin ên edebiyata klasîk û nûjen a Kurdî"),
        Pair("Xweza, Folklor û Hunerê Kurdistanê", "Bîranîna adet, cejnên kevnar û hunera delal a Kurdistanê"),
        Pair("Dîroka Serhildan, Têkoşîn û Berxwedanê", "Rêzgirtina li têkoşer, rêber û qahremanên rêya azadiyê"),
        Pair("Çand, Muzîk û Hunera Kurdî", "Geşepêdan û parastina çand, muzîk û hunera resen a Kurdî"),
        Pair("Bîranîna Zana, Nivîskar û Ronakbîrên Kurd", "Rêzgirtina li mamoste, zana, nivîskar û kesayetiyên neteweyî yên Kurdistanê")
    )

    // Complete generated list of events for all 365 days of the year
    val events: List<KurdishEvent> by lazy {
        val list = mutableListOf<KurdishEvent>()

        for (m in 1..12) {
            val daysInMonth = monthDays[m - 1]
            val sMonthName = soraniMonths[m - 1]
            val kMonthName = kurmanjiMonths[m - 1]

            for (d in 1..daysInMonth) {
                val existingList = multiEventsMap[Pair(m, d)]
                if (existingList != null && existingList.isNotEmpty()) {
                    list.addAll(existingList)
                } else {
                    val topicIdx = (m * 31 + d) % topicsSorani.size
                    val (tSBase, dSBase) = topicsSorani[topicIdx]
                    val (tKBase, dKBase) = topicsKurmanji[topicIdx]

                    list.add(
                        KurdishEvent(
                            id = "ev_${m}_${d}",
                            month = m,
                            day = d,
                            titleSorani = "$tSBase (${d}ی $sMonthName)",
                            titleKurmanji = "$tKBase (${d}'ê $kMonthName)",
                            descriptionSorani = "$dSBase - ڕووداو و گەشەهاتەکانی ڕۆژی ${d}ی مانگی $sMonthName",
                            descriptionKurmanji = "$dKBase - Bûyer û geşedanên roja ${d}'ê meha $kMonthName",
                            isHoliday = false,
                            category = EventCategory.KURDISH
                        )
                    )
                }
            }
        }
        list
    }

    private val eventsByDateMap: Map<Pair<Int, Int>, List<KurdishEvent>> by lazy {
        events.groupBy { Pair(it.month, it.day) }
    }

    private val eventsByMonthMap: Map<Int, List<KurdishEvent>> by lazy {
        events.groupBy { it.month }
    }

    /**
     * Gets events for a specific day in the Kurdish/Solar calendar, optionally appending Hijri/Islamic events.
     */
    fun getEventsForDay(month: Int, day: Int, hijriMonth: Int? = null, hijriDay: Int? = null): List<KurdishEvent> {
        val solarEvents = eventsByDateMap[Pair(month, day)].orEmpty()
        if (hijriMonth == null || hijriDay == null) return solarEvents

        val islamicEvents = islamicEventsMap[Pair(hijriMonth, hijriDay)].orEmpty()
        return if (islamicEvents.isNotEmpty()) solarEvents + islamicEvents else solarEvents
    }

    fun getEventsForMonth(month: Int): List<KurdishEvent> {
        return eventsByMonthMap[month].orEmpty()
    }
}
