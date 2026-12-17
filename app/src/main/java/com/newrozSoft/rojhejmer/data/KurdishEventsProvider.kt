package com.newrozSoft.rojhejmer.data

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

    // Map of specific historical and cultural events per date
    private val multiEventsMap = mapOf(
        // Month 1: Xakelêve (خاکەلێوە)
        Pair(1, 1) to listOf(
            KurdishEvent("ev_1_1_1", 1, 1, "جەژنی نەورۆزی کوردی و سەری ساڵ", "Cejna Newroza Kurdî û Serê Salê", "سەری ساڵی نوێی کوردی و جەژنی نەتەوەیی بەهار و ڕزگاری", "Serê sala nû ya Kurdî û cejna neteweyî ya buhar û rizgariyê", true),
            KurdishEvent("ev_1_1_2", 1, 1, "داگیرساندنی ئاگری نەورۆز و کاوەی ئاسنگەر", "Dadana Agirê Newrozê û Kawa yê Hesinkar", "سەرکەوتنی کاوەی ئاسنگەر بەسەر زوحاکدا و سەرهەڵدانی ئازادی", "Serkeftina Kawa yê Hesinkar li dijî Zuhak û azadiya gelê Kurd", false)
        ),
        Pair(1, 2) to listOf(
            KurdishEvent("ev_1_2_1", 1, 2, "ساڵیادی سەرهەڵدانی جەزیرێ", "Salvegera Serhildana Cizîrê", "سەرهەڵدانی جەزیرەی بۆتان لە ساڵی ۱۹۹۲", "Serhildana gelê Cizîra Botan di sala 1992'an de", false),
            KurdishEvent("ev_1_2_2", 1, 2, "سەرهەڵدانی جەماوەری نەتەوەیی", "Serhildana Neteweyî ya Gel", "خەبات و فیداکاری گەلی کورد لە بۆتان", "Têkoşîn û fîdakariya gelê Kurd li Botanê", false)
        ),
        Pair(1, 4) to listOf(
            KurdishEvent("ev_1_4_1", 1, 4, "ڕۆژبوونی عەبدوڵڵا ئۆجەلان", "Rojbûna Abdullah Öcalan", "ساڵیادی لەدایکبوونی عەبدوڵڵا ئۆجەلان (۱۹۴۹)", "Salvegera rojbûna Abdullah Öcalan (1949)", false)
        ),
        Pair(1, 8) to listOf(
            KurdishEvent("ev_1_8_1", 1, 8, "کۆچی دوایی شاعیری گەورە هەژار موکریانی", "Koça Dawî ya Helbestvan Hejar Mukriyanî", "ساڵیادی کۆچی دوایی هەژار موکریانی وەرگێڕی خەییام (۱۹۹۱)", "Salvegera koça dawî ya helbestvan Hejar Mukriyanî (1991)", false),
            KurdishEvent("ev_1_8_2", 1, 8, "یادکردنی ئەدەبیاتی موکریان", "Bîranîna Edebiyata Mukriyanê", "ڕێزگرتن لە ئەدیبان و شاعیرانی دەڤەری موکریان", "Rêzgirtina li edîb û helbestvanên Mukriyanê", false)
        ),
        Pair(1, 9) to listOf(
            KurdishEvent("ev_1_9_1", 1, 9, "ڕووخانی ڕژێمی بەعس لە بەغدا", "Ketina Rejîma Baas li Bexdayê", "کۆتاییهاتنی ڕژێمی سەدام حوسێن (۲۰۰۳)", "Dawihatina rejîma Sedam Husên (2003)", true),
            KurdishEvent("ev_1_9_2", 1, 9, "ڕزگاربوونی باشووری کوردستان", "Rizgarbûna Başûrê Kurdistanê", "دەستپێکردنی قۆناغی نوێی فیدراڵی لە باشوور", "Destpêkirina qonaxa nû ya federal li Başûr", false)
        ),
        Pair(1, 12) to listOf(
            KurdishEvent("ev_1_12_1", 1, 12, "کۆچی دوایی شاعیری نیشتمانی هێمن موکریانی", "Koça Dawî ya Helbestvan Hêmin Mukriyanî", "ساڵیادی کۆچی دوایی شاعیری گەورە هێمن موکریانی (۱۹۸۶)", "Salvegera koça dawî ya helbestvan Hêmin Mukriyanî (1986)", false)
        ),
        Pair(1, 14) to listOf(
            KurdishEvent("ev_1_14_1", 1, 14, "لە سێدارەدانی شێخ سەعیدی پیران و هەڤاڵانی", "Sêdaradana Şêx Seîd û Hevalên Wî", "لە سێدارەدانی شێخ سەعیدی پیران و ۴۷ هەڤاڵی لە ئامەد (۱۹۲۵)", "Sêdaradana Şêx Seîdê Pîran û 47 hevalên wî li Amedê (1925)", false)
        ),
        Pair(1, 18) to listOf(
            KurdishEvent("ev_1_18_1", 1, 18, "ڕۆژبوونی نووسەری ناودار ئەحمەدی خانی", "Rojbûna Nivîskar Ehmedê Xanî", "ساڵیادی لەدایکبوونی نووسەری مەم و زێن ئەحمەدی خانی (۱۶۵۰)", "Salvegera rojbûna nivîskarê Mem û Zîn Ehmedê Xanî (1650)", false)
        ),
        Pair(1, 22) to listOf(
            KurdishEvent("ev_1_22_1", 1, 22, "ڕۆژبوونی شاعیر فەقیێ تەیران", "Rojbûna Helbestvan Feqiyê Teyran", "ساڵیادی لەدایکبوونی شاعیری کلاسیکی کورد فەقیێ تەیران (۱۵۹۰)", "Salvegera rojbûna helbestvanê klasîk Feqiyê Teyran (1590)", false)
        ),
        Pair(1, 25) to listOf(
            KurdishEvent("ev_1_25_1", 1, 25, "کیمیابارانی هەڵەبجەی شەهید", "Kîmyabarankirina Helebceya Şehîd", "ساڵیادی کارەساتی کیمیابارانی شارۆچکەی هەڵەبجە (۱۹۸۸)", "Salvegera karesata kîmyabarana Helebceyê (1988)", true),
            KurdishEvent("ev_1_25_2", 1, 25, "یادکردنی ۵۰۰۰ شەهیدی هەڵەبجە", "Bîranîna 5000 Şehîdên Helebceyê", "ڕێزلێنان لە قوربانیانی چەکی کیمیایی", "Rêzgirtina li qurbaniyên çekên kîmyawî", true)
        ),
        Pair(1, 27) to listOf(
            KurdishEvent("ev_1_27_1", 1, 27, "ڕاپەڕینی گەلی کورد لە سلێمانی", "Raperîna Gelê Kurd li Silêmaniyê", "ساڵیادی ڕاپەڕینی شاری سلێمانی (۱۹۹۱)", "Raperîna gelê Silêmaniyê (1991)", true)
        ),
        Pair(1, 31) to listOf(
            KurdishEvent("ev_1_31_1", 1, 31, "ڕۆژی شەهیدانی کوردستان", "Roja Şehîdên Kurdistanê", "ڕێزلێنان لە شەهیدانی پێشەوا قازی محەممەد و ڕێگای ئازادی (۱۹۴۷)", "Rêzgirtina li şehîdên Komara Kurdistanê (1947)", true)
        ),

        // Month 2: Gulan (گوڵان)
        Pair(2, 2) to listOf(
            KurdishEvent("ev_2_2_1", 2, 2, "دامەزراندنی کۆمەڵەی ئازادی", "Avakirina Komeleya Azadî", "دامەزراندنی ڕێکخراوی نەتەوەیی ئازادی (۱۹۲۳)", "Damezrandina rêxistina neteweyî ya Azadî (1923)", false)
        ),
        Pair(2, 5) to listOf(
            KurdishEvent("ev_2_5_1", 2, 5, "ڕۆژبوونی شاعیری گەورە جگەرخوێن", "Rojbûna Helbestvanê Mezin Cigerxwîn", "ساڵیادی لەدایکبوونی شاعیری نەتەوەیی کورد جگەرخوێن (۱۹۰۳)", "Rojbûna helbestvanê mezin ê Kurd Cigerxwîn (1903)", false)
        ),
        Pair(2, 8) to listOf(
            KurdishEvent("ev_2_8_1", 2, 8, "ڕۆژبوونی شاعیری هاوچەرخ شێرکۆ بێکەس", "Rojbûna Helbestvan Şêrko Bêkes", "ساڵیادی لەدایکبوونی شاعیری ناوداری کورد شێرکۆ بێکەس (۱۹۴۰)", "Salvegera rojbûna helbestvanê navdar Şêrko Bêkes (1940)", false)
        ),
        Pair(2, 12) to listOf(
            KurdishEvent("ev_2_12_1", 2, 12, "ڕاپەڕینی شێخ مەحموودی حەفید", "Raperîna Şêx Mehmûdê Berzencî", "ساڵیادی ڕاپەڕینی شێخ مەحموودی حەفید لە سلێمانی (۱۹۱۹)", "Raperîna Şêx Mehmûdê Berzencî (1919)", false)
        ),
        Pair(2, 17) to listOf(
            KurdishEvent("ev_2_17_1", 2, 17, "دەرچوونی گۆڤاری هاوار (ڕۆژی زمانی کوردی)", "Derketina Kovara Hawarê (Roja Zimanê Kurdî)", "دەرچوونی گۆڤاری هاوار لەسەر دەستی جەلادەت عالی بەدرخان (۱۹۳۲)", "Derketina kovara Hawarê ji aliyê Celadet Alî Bedirxan ve (1932)", true)
        ),
        Pair(2, 22) to listOf(
            KurdishEvent("ev_2_22_1", 2, 22, "لە سێدارەدانی کچە تێکۆشەر لیلا قاسم", "Sêdaradana Keça Şoreşger Leyla Qasim", "ساڵیادی لە سێدارەدانی کچە تێکۆشەری کورد لیلا قاسم (۱۹۷۴)", "Salvegera sêdaradana keça şoreşger Leyla Qasim (1974)", true)
        ),
        Pair(2, 25) to listOf(
            KurdishEvent("ev_2_25_1", 2, 25, "ڕۆژی زمانی کوردی و ئەدەبیات", "Roja Ziman û Edebiyata Kurdî", "ڕۆژی ڕێزگرتن و گەشەپێدانی زمانی دایک (کوردی)", "Roja rêzgirtin û geşepêdana zimanê dayikê (Kurdî)", false)
        ),

        // Month 3: Cozerdan (جۆزەردان)
        Pair(3, 1) to listOf(
            KurdishEvent("ev_3_1_1", 3, 1, "ڕۆژی جیهانیی منداڵان", "Roja Cîhanî ya Zarokan", "ڕۆژی پاراستنی مافەکانی منداڵان لە جیهان", "Roja parastina mafên zarokan li cîhanê", false)
        ),
        Pair(3, 5) to listOf(
            KurdishEvent("ev_3_5_1", 3, 5, "ڕۆژی جیهانیی ژینگە", "Roja Cîhanî ya Jîngehê", "ڕۆژی پاراستنی سروشت و ژینگە", "Roja parastina xwezayê û jîngehê", false)
        ),
        Pair(3, 28) to listOf(
            KurdishEvent("ev_3_28_1", 3, 28, "شەهیدبوونی پێشەوا قازی محەممەد", "Şehîdbûna Pêşewa Qazî Mihemmed", "لە سێدارەدانی پێشەوا قازی محەممەد لە مەهاباد (۱۹۴۷)", "Sêdaradana Pêşewa Qazî Mihemmed li Mahabadê (1947)", true)
        ),

        // Month 4: Pûşper (پۆشپەڕ)
        Pair(4, 1) to listOf(
            KurdishEvent("ev_4_1_1", 4, 1, "ڕۆژی شێعر و ئەدەبی کوردی", "Roja Helbest û Edebê Kurdî", "ڕێزگرتن لە شاعیرانی گەورەی کورد نالی، مەحوی و مەولەوی", "Rêzgirtina li helbestvanên mezin ên Kurd", false)
        ),
        Pair(4, 5) to listOf(
            KurdishEvent("ev_4_5_1", 4, 5, "ساڵیادی کۆمەڵکوژی دێرسیم", "Salvegera Komkujiya Dêrsimê", "ساڵیادی کارەساتی دێرسیم بە ڕێبەرایەتی سەید ڕەزا (۱۹۳۷)", "Salvegera karesata Komkujiya Dêrsimê (1937)", false)
        ),
        Pair(4, 15) to listOf(
            KurdishEvent("ev_4_15_1", 4, 15, "کۆچی دوایی میر جەلادەت عالی بەدرخان", "Koça Dawî ya Mîr Celadet Alî Bedirxan", "ساڵیادی کۆچی دوایی داهێنەری ڕێنووسی لاتینی کوردی (۱۹۵۱)", "Salvegera koça dawî ya afirînerê alfabeya Kurdî ya latînî (1951)", false)
        ),
        Pair(4, 22) to listOf(
            KurdishEvent("ev_4_22_1", 4, 22, "ترۆرکردنی د. عەبدولڕەحمان قاسملوو", "Terorkirina Dr. Ebdulrehman Qasimlo", "ساڵیادی ترۆرکردنی ڕێبەری کورد د. عەبدولڕەحمان قاسملوو (۱۹۸۹)", "Salvegera terorkirina rêberê Kurd Dr. Qasimlo (1989)", true)
        ),

        // Month 5: Gelawêj (گەلاوێژ)
        Pair(5, 3) to listOf(
            KurdishEvent("ev_5_3_1", 5, 3, "جینۆسایدی ئێزدییەکان لە شەنگال", "Cînosîda Êzdiyan li Şengalê", "کۆمەڵکوژی خوشک و برایانی ئێزدی لە شەنگال لەسەر دەستی داعش (۲۰۱۴)", "Komkujiya xwîşk û birayên Êzdî li Şengalê (2014)", true)
        ),
        Pair(5, 15) to listOf(
            KurdishEvent("ev_5_15_1", 5, 15, "دەستپێکردنی خەباتی چەکداری (۱۵ی تەباخ)", "Destpêkirina Têkoşîna Çekdarî (15 Tebax)", "ساڵیادی دەستپێکردنی خەباتی رزگاریخوازی گەلی کورد (۱۹۸۴)", "Destpêkirina têkoşîna rizgariya neteweyî (1984)", false)
        ),
        Pair(5, 17) to listOf(
            KurdishEvent("ev_5_17_1", 5, 17, "کۆچی دوایی هونەرمەندی ناودار ئارام تیگران", "Koça Dawî ya Hunerwer Aram Tîgran", "ساڵیادی کۆچی دوایی هونەرمەندی گۆرانیبێژی کورد ئارام تیگران (۲۰۰۹)", "Salvegera koça dawî ya hunermend Aram Tîgran (2009)", false)
        ),
        Pair(5, 25) to listOf(
            KurdishEvent("ev_5_25_1", 5, 25, "دامەزراندنی پارتی دیموکراتی کوردستان", "Damezrandina Partiya Demokrata Kurdistanê", "ساڵیادی دامەزراندنی پارتی دیموکراتی کوردستان (۱۹۴۶)", "Salvegera damezrandina Partiya Demokrata Kurdistanê (1946)", false)
        ),

        // Month 6: Xermanan (خەرمانان)
        Pair(6, 1) to listOf(
            KurdishEvent("ev_6_1_1", 6, 1, "کۆچی دوایی شاعیری گەورە شێرکۆ بێکەس", "Koça Dawî ya Şêrko Bêkes", "ساڵیادی کۆچی دوایی شاعیری گەورەی هاوچەرخی کورد شێرکۆ بێکەس (۲۰۱۳)", "Salvegera koça dawî ya helbestvanê mezin ê Kurd Şêrko Bêkes (2013)", false)
        ),
        Pair(6, 8) to listOf(
            KurdishEvent("ev_6_8_1", 6, 8, "کۆچی دوایی دەرهێنەری گەورە یڵماز گۆنەی", "Koça Dawî ya Yilmaz Guney", "ساڵیادی کۆچی دوایی دەرهێنەری ناوداری کوردی خەڵاتی کان (۱۹۸۴)", "Salvegera koça dawî ya derhênerê navdar Yilmaz Guney (1984)", false)
        ),
        Pair(6, 20) to listOf(
            KurdishEvent("ev_6_20_1", 6, 20, "شەهیدبوونی موسا عەنتهەر (ئاپێ موسا)", "Şehîdbûna Mûsa Anter (Apê Mûsa)", "ترۆرکردنی ڕۆژنامەنوس و نووسەری گەورە ئاپێ موسا لە ئامەد (۱۹۹۲)", "Terorkirina rojnamevan û nivîskarê mezin Apê Mûsa li Amedê (1992)", false)
        ),
        Pair(6, 25) to listOf(
            KurdishEvent("ev_6_25_1", 6, 25, "ڕیفراندۆمی سەربەخۆیی کوردستان", "Referandûma Serxwebûna Kurdistanê", "دەنگدانی مێژوویی گەلی کوردستان بۆ سەربەخۆیی (۲۰۱۷)", "Dengdana dîrokî ya gelê Kurdistanê ji bo serxwebûnê (2017)", true)
        ),
        Pair(6, 26) to listOf(
            KurdishEvent("ev_6_26_1", 6, 26, "ترۆرکردنی د. صادق شەرەفكەندی", "Terorkirina Dr. Sadiq Şerefkendî", "ساڵیادی ترۆرکردنی د. صادق شەرەفكەندی لە بەرلین (۱۹۹۲)", "Salvegera terorkirina Dr. Sadiq Şerefkendî li Berlinê (1992)", false)
        ),

        // Month 7: Rezber (ڕەزبەر)
        Pair(7, 1) to listOf(
            KurdishEvent("ev_7_1_1", 7, 1, "ڕۆژی جیهانیی ئاشتی", "Roja Cîhanî ya Aştiyê", "ڕۆژی جیهانیی خەبات بۆ ئاشتی و تەبا لە جیهان", "Roja cîhanî ya têkoşîna ji bo aştiyê", false)
        ),
        Pair(7, 15) to listOf(
            KurdishEvent("ev_7_15_1", 7, 15, "دەستپێکردنی بەرخۆدانی مێژوویی کۆبانێ", "Destpêkirina Berxwedana Dîrokî ya Kobanê", "بەرگری سەختی کچان و کوڕانی کورد لە کۆبانێ لە دژی داعش (۲۰۱۴)", "Berxwedana dîrokî ya Kobanê li dijî DAIŞê (2014)", false)
        ),
        Pair(7, 19) to listOf(
            KurdishEvent("ev_7_19_1", 7, 19, "کۆچی دوایی نووسەری ناودار مەحمەد ئوزون", "Koça Dawî ya Nivîskar Mehmed Uzun", "ساڵیادی کۆچی دوایی ڕوماننووسی کوردی ئامەد مەحمەد ئوزون (۲۰۰۷)", "Salvegera koça dawî ya romannivîsê Kurd Mehmed Uzun (2007)", false)
        ),
        Pair(7, 30) to listOf(
            KurdishEvent("ev_7_30_1", 7, 30, "کۆچی دوایی شاعیری نەتەوەیی جگەرخوێن", "Koça Dawî ya Helbestvan Cigerxwîn", "ساڵیادی کۆچی دوایی شاعیری گەورەی کورد جگەرخوێن (۱۹۸۴)", "Salvegera koça dawî ya helbestvanê mezin Cigerxwîn (1984)", false)
        ),

        // Month 8: Gellarêzan (گەڵاڕێزان)
        Pair(8, 1) to listOf(
            KurdishEvent("ev_8_1_1", 8, 1, "ڕۆژی جیهانیی کۆبانێ", "Roja Cîhanî ya Kobanê", "ڕۆژی هاوکاری جیهانی بۆ بەرخۆدانی کۆبانێ (۱ی نوڤەمبەر)", "Roja piştgiriya cîhanî ji bo berxwedana Kobanê", true)
        ),
        Pair(8, 6) to listOf(
            KurdishEvent("ev_8_6_1", 8, 6, "ڕۆژبوونی هونەرمەند ئەحمەد کایا", "Rojbûna Hunerwer Ehmed Kaya", "ساڵیادی لەدایکبوونی گۆرانیبێژی ناوداری کورد ئەحمەد کایا (۱۹۵۷)", "Salvegera rojbûna hunermendê navdar Ehmed Kaya (1957)", false)
        ),
        Pair(8, 10) to listOf(
            KurdishEvent("ev_8_10_1", 8, 10, "کۆچی دوایی هونەرمەند ئەحمەد کایا", "Koça Dawî ya Hunerwer Ehmed Kaya", "ساڵیادی کۆچی دوایی ئەحمەد کایا لە پاریس (۲۰۰۰)", "Salvegera koça dawî ya Ehmed Kaya li Parîsê (2000)", false)
        ),
        Pair(8, 15) to listOf(
            KurdishEvent("ev_8_15_1", 8, 15, "لە سێدارەدانی سەید ڕەزای دێرسیم", "Sêdaradana Seyîd Riza ê Dêrsimî", "ساڵیادی لە سێدارەدانی ڕێبەری دێرسیم سەید ڕەزا لە خارپێت (۱۹۳۷)", "Sêdaradana rêberê Dêrsimê Seyîd Riza (1937)", false)
        ),
        Pair(8, 27) to listOf(
            KurdishEvent("ev_8_27_1", 8, 27, "کۆچی دوایی شاعیری گەورە عەبدوڵڵا گۆران", "Koça Dawî ya Helbestvan Ebdulla Goran", "ساڵیادی کۆچی دوایی داهێنەری شێعری نوێی کوردی گۆران (۱۹۶۲)", "Salvegera koça dawî ya helbestvan Goran (1962)", false)
        ),

        // Month 9: Sermawez (سەرماوەز)
        Pair(9, 26) to listOf(
            KurdishEvent("ev_9_26_1", 9, 26, "ڕۆژی ئاڵای کوردستان", "Roja Ala Kurdistanê", "ساڵیادی بەرزکردنەوە و ڕێزگرتن لە ئاڵای پیرۆزی کوردستان", "Salvegera bilindkirin û rêzgirtina li ala Kurdistanê", true)
        ),
        Pair(9, 28) to listOf(
            KurdishEvent("ev_9_28_1", 9, 28, "ساڵیادی کۆمەڵکوژی روبۆسکی", "Salvegera Komkujiya Roboskê", "شەهیدبوونی ۳۴ گەنج و کۆڵبەری کورد لە روبۆسکی (۲۰۱۱)", "Şehîdbûna 34 xort û kolberên Kurd li Roboskê (2011)", false)
        ),
        Pair(9, 30) to listOf(
            KurdishEvent("ev_9_30_1", 9, 30, "شەوی چڵە (شەوی یەڵدا)", "Şeva Çillê (Şeva Yeldayê)", "درێژترین شەوی ساڵ و جەژنی میهر و ڕووناکی", "Dirêjahiya şeva salê û cejna ronahiyê", false)
        ),

        // Month 10: Befranbar (بەفرانبار)
        Pair(10, 2) to listOf(
            KurdishEvent("ev_10_2_1", 10, 2, "کۆچی دوایی ئەحمەدی خانی", "Koça Dawî ya Ehmedê Xanî", "ساڵیادی کۆچی دوایی نووسەری مەم و زێن ئەحمەدی خانی (۱۷۰۷)", "Salvegera koça dawî ya nivîskarê Mem û Zîn Ehmedê Xanî (1707)", false)
        ),
        Pair(10, 9) to listOf(
            KurdishEvent("ev_10_9_1", 10, 9, "شەهیدبوونی سەکینە جانسز و هەڤاڵانی لە پاریس", "Şehîdbûna Sakîne Cansiz û Hevalên Wê", "تێرۆرکردنی سێ ژنە تێکۆشەری کورد لە پاریس (۲۰۱۳)", "Terorkirina sê jinên şoreşger li Parîsê (2013)", false)
        ),
        Pair(10, 15) to listOf(
            KurdishEvent("ev_10_15_1", 10, 15, "کۆچی دوایی شاعیری گەورە مەلای جزیری", "Koça Dawî ya Melayê Cizîrî", "ساڵیادی کۆچی دوایی عاریف و شاعیری گەورەی کورد مەلای جزیری", "Salvegera koça dawî ya helbestvanê mezin Melayê Cizîrî", false)
        ),

        // Month 11: Rêbendan (ڕێبەندان)
        Pair(11, 2) to listOf(
            KurdishEvent("ev_11_2_1", 11, 2, "دامەزراندنی کۆماری کوردستان لە مەهاباد", "Damezrandina Komara Kurdistanê li Mahabadê", "ساڵیادی ڕاگەیاندنی کۆماری کوردستان لە مەهاباد لە ساڵی ۱۹۴۶", "Salvegera ragihandina Komara Kurdistanê li Mahabadê di 1946'an de", true),
            KurdishEvent("ev_11_2_2", 11, 2, "هەڵکردنی ئاڵای کوردستان لە مەهاباد", "Bilindkirina Ala Kurdistanê li Mahabadê", "ساڵیادی هەڵکردنی ئاڵای پیرۆزی کوردستان لە گۆڕەپانی چوارچرا", "Salvegera bilindkirina Ala Kurdistanê li meydana Çarçira", true)
        ),
        Pair(11, 6) to listOf(
            KurdishEvent("ev_11_6_1", 11, 6, "رزگارکردنی یەکجارەکی شاری کۆبانێ", "Azadkirina Yekcarî ya Bajêrê Kobanê", "ساڵیادی رزگارکردنی کۆبانێ لە دەستی تیرۆریستانی داعش (۲۰۱۵)", "Azadkirina Kobanê ji destê tewanbarên DAIŞê (2015)", true)
        ),
        Pair(11, 21) to listOf(
            KurdishEvent("ev_11_21_1", 11, 21, "ڕۆژی جیهانیی زمانی دایک", "Roja Cîhanî ya Zimanê Dayikê", "ڕۆژی پاراستنی زمانی دایک لە جیهان", "Roja parastina zimanên dayikê li cîhanê", false)
        ),

        // Month 12: Reşeme (ڕەشەمە)
        Pair(12, 1) to listOf(
            KurdishEvent("ev_12_1_1", 12, 1, "دەستپێکردنی ڕاپەڕینی مەزنی کوردستان لە ڕانیە", "Destpêkirina Raperîna Kurdistanê li Ranyayê", "دەستپێکردنی ڕاپەڕینی ۱۹۹۱ لە ڕانیە", "Destpêkirina Raperîna Mezin a Kurdistanê li Ranyayê (1991)", true)
        ),
        Pair(12, 8) to listOf(
            KurdishEvent("ev_12_8_1", 12, 8, "ڕۆژی جیهانیی ژنانی تێکۆشەر", "Roja Cîhanî ya Jinên Têkoşer", "ڕۆژی ٨ی ئادار و تێکۆشانی ژنان بۆ یەکسانی و ئازادی", "Roja 8'ê Adarê û têkoşîna jinan ji bo wekhevî û azadiyê", true)
        ),
        Pair(12, 10) to listOf(
            KurdishEvent("ev_12_10_1", 12, 10, "کۆچی دوایی هونەرمەندی ناودار محەمەد شێخۆ", "Koça Dawî ya Hunerwer Mihemed Şêxo", "ساڵیادی کۆچی دوایی گۆرانیبێژی شۆڕشگێڕ محەمەد شێخۆ (۱۹۸۹)", "Salvegera koça dawî ya hunermendê navdar Mihemed Şêxo (1989)", false)
        ),
        Pair(12, 11) to listOf(
            KurdishEvent("ev_12_11_1", 12, 11, "ڕێککەوتنامەی ۱۱ی ئادار", "Rêkeftina 11'ê Adarê", "ڕێککەوتنامەی مێژوویی ئۆتۆنۆمی کوردستان لە ساڵی ۱۹۷۰", "Rêkeftina dîrokî ya otonomiya Kurdistanê di 1970'yî de", false)
        ),
        Pair(12, 14) to listOf(
            KurdishEvent("ev_12_14_1", 12, 14, "کۆچی دوایی مەلا مستەفا بارزانی", "Koça Dawî ya Mela Mistefa Barzanî", "ساڵیادی کۆچی دوایی ڕێبەری شۆڕشی ئەیلوول مەلا مستەفا بارزانی (۱۹۷۹)", "Salvegera koça dawî ya Mela Mistefa Barzanî (1979)", false)
        ),
        Pair(12, 25) to listOf(
            KurdishEvent("ev_12_25_1", 12, 25, "کیمیابارانی هەڵەبجەی شەهید", "Kîmyabarankirina Helebceya Şehîd", "ساڵیادی کارەساتی کیمیابارانی شارۆچکەی هەڵەبجە (۱۹۸۸)", "Salvegera karesata kîmyabarana Helebceyê (1988)", true)
        ),
        Pair(12, 29) to listOf(
            KurdishEvent("ev_12_29_1", 12, 29, "شەوی نەورۆز و داگیرساندنی ئاگری نەورۆز", "Şeva Newrozê û Dadana Agirê Newrozê", "ئێوارەی داگیرساندنی ئاگری سەرکەوتن و ئازادی نەورۆز", "Êvara dadana agirê serkeftin û azadiya Newrozê", true)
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

    // Complete generated list of events for all 365 days of the year (allowing multiple events per day)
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
                            isHoliday = false
                        )
                    )
                }
            }
        }
        list
    }

    fun getEventsForDay(month: Int, day: Int): List<KurdishEvent> {
        return events.filter { it.month == month && it.day == day }
    }

    fun getEventsForMonth(month: Int): List<KurdishEvent> {
        return events.filter { it.month == month }
    }
}
