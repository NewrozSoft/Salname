package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.ui.components.MonthHeaderIllustration
import com.newrozSoft.rojhejmer.ui.components.VectorCalendarIcon
import com.newrozSoft.rojhejmer.ui.components.VectorChevronIcon
import com.newrozSoft.rojhejmer.ui.components.VectorCompassIcon
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.components.VectorInfoIcon
import com.newrozSoft.rojhejmer.ui.components.VectorLanguageIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMoonIcon
import com.newrozSoft.rojhejmer.ui.components.VectorNotificationIcon
import com.newrozSoft.rojhejmer.ui.components.VectorStarIcon
import com.newrozSoft.rojhejmer.ui.components.VectorThemeIcon
import com.newrozSoft.rojhejmer.ui.components.VectorWidgetIcon
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold

@Composable
fun AppDrawerContent(
    lang: AppLanguage,
    isDarkTheme: Boolean,
    themeMode: AppThemeMode = AppThemeMode.SPRING,
    appTitle: String,
    kurdishMonth: Int,
    todayDayText: String = "",
    onLanguageClick: () -> Unit,
    onThemeClick: () -> Unit,
    onWidgetClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onPrayerClick: () -> Unit,
    onConverterClick: () -> Unit,
    onAboutClick: () -> Unit,
    onRateClick: () -> Unit,
    onCompassClick: () -> Unit
) {
    val drawerBackground = MaterialTheme.colorScheme.surface
    val titleColor = MaterialTheme.colorScheme.onSurface
    val subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val iconContainer = MaterialTheme.colorScheme.secondaryContainer
    val iconBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val iconTint = MaterialTheme.colorScheme.onSecondaryContainer
    // The drawer header sits on a dark illustrated gradient, so keep a bright
    // brand accent regardless of the active light/dark palette.
    val headerAccent = KurdishSunGold
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val groupTitleColor = MaterialTheme.colorScheme.primary
    val chevronColor = subtitleColor.copy(alpha = 0.7f)

    val headerSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Salnameya Kurdî"
        AppLanguage.SORANI -> "ساڵنامەی کوردی"
        AppLanguage.PERSIAN -> "تقویم کردی"
        AppLanguage.TURKISH -> "Kürtçe Takvim"
    }
    val monthLabel = AppLocalization.getKurdishMonthName(kurdishMonth, lang)
    val groupGeneral = when (lang) {
        AppLanguage.KURMANJI -> "Giştî"
        AppLanguage.SORANI -> "گشتی"
        AppLanguage.PERSIAN -> "عمومی"
        AppLanguage.TURKISH -> "Genel"
    }
    val groupAbout = when (lang) {
        AppLanguage.KURMANJI -> "Derbarê"
        AppLanguage.SORANI -> "دەربارە"
        AppLanguage.PERSIAN -> "درباره"
        AppLanguage.TURKISH -> "Hakkında"
    }
    val menuLanguageLabel = when (lang) {
        AppLanguage.KURMANJI -> "Ziman"
        AppLanguage.SORANI -> "زمان"
        AppLanguage.PERSIAN -> "زبان"
        AppLanguage.TURKISH -> "Dil"
    }
    val menuWidgetLabel = when (lang) {
        AppLanguage.KURMANJI -> "Wîcet"
        AppLanguage.SORANI -> "ویجت"
        AppLanguage.PERSIAN -> "ویجت"
        AppLanguage.TURKISH -> "Widget"
    }
    val menuWidgetSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Çalakkirin · Mezinahî · Salname · Bûyer"
        AppLanguage.SORANI -> "چالاککردن · قەبارە · ڕۆژژمێر · بۆنە"
        AppLanguage.PERSIAN -> "فعال‌سازی · اندازه متن · تقویم · رویداد"
        AppLanguage.TURKISH -> "Etkinleştir · Boyut · Takvim · Etkinlik"
    }
    val menuNotifLabel = when (lang) {
        AppLanguage.KURMANJI -> "Agahdarî"
        AppLanguage.SORANI -> "ئاگاداری"
        AppLanguage.PERSIAN -> "اعلان‌ها"
        AppLanguage.TURKISH -> "Bildirimler"
    }
    val menuNotifSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Bûyer û Cureyên Salnamyê"
        AppLanguage.SORANI -> "بۆنەی ڕۆژ · جۆری ڕۆژژمێر"
        AppLanguage.PERSIAN -> "رویداد روز · اولویت تقویم"
        AppLanguage.TURKISH -> "Günün Etkinliği · Takvim Önceliği"
    }
    val menuPrayerLabel = when (lang) {
        AppLanguage.KURMANJI -> "Demên nimêjê"
        AppLanguage.SORANI -> "کاتەکانی نوێژ"
        AppLanguage.PERSIAN -> "اوقات شرعی"
        AppLanguage.TURKISH -> "Ezan Vakitleri"
    }
    val menuPrayerSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Demên nimêjê yên bajarê te · GPS"
        AppLanguage.SORANI -> "کاتەکانی نوێژی شاری تۆ · GPS"
        AppLanguage.PERSIAN -> "اوقات شرعی شهر شما · GPS"
        AppLanguage.TURKISH -> "Ezan vakitleri · GPS"
    }
    val menuThemeLabel = when (lang) {
        AppLanguage.KURMANJI -> "Têma"
        AppLanguage.SORANI -> "ڕووکار"
        AppLanguage.PERSIAN -> "تم"
        AppLanguage.TURKISH -> "Tema"
    }
    val seasonName = when (themeMode) {
        AppThemeMode.SPRING -> when (lang) {
            AppLanguage.KURMANJI, AppLanguage.TURKISH -> "Bahar 🌸"
            AppLanguage.SORANI -> "بەهار 🌸"
            AppLanguage.PERSIAN -> "بهار 🌸"
        }
        AppThemeMode.SUMMER -> when (lang) {
            AppLanguage.KURMANJI -> "Havîn ☀️"
            AppLanguage.SORANI -> "هاوین ☀️"
            AppLanguage.PERSIAN -> "تابستان ☀️"
            AppLanguage.TURKISH -> "Yaz ☀️"
        }
        AppThemeMode.AUTUMN -> when (lang) {
            AppLanguage.KURMANJI -> "Payîz 🍁"
            AppLanguage.SORANI -> "پاییز 🍁"
            AppLanguage.PERSIAN -> "پاییز 🍁"
            AppLanguage.TURKISH -> "Sonbahar 🍁"
        }
        AppThemeMode.WINTER -> when (lang) {
            AppLanguage.KURMANJI -> "Zivistan ❄️"
            AppLanguage.SORANI -> "زستان ❄️"
            AppLanguage.PERSIAN -> "زمستان ❄️"
            AppLanguage.TURKISH -> "Kış ❄️"
        }
    }
    val menuThemeSubtitle = seasonName
    val menuConverterLabel = when (lang) {
        AppLanguage.KURMANJI -> "Guhervana dîrokê"
        AppLanguage.SORANI -> "گۆڕینی بەروار"
        AppLanguage.PERSIAN -> "مبدل تاریخ"
        AppLanguage.TURKISH -> "Tarih Dönüştürücü"
    }
    val menuConverterSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Zayînî · Şemsî · Hicrî"
        AppLanguage.SORANI -> "زایینی · شەمسی · قەمری"
        AppLanguage.PERSIAN -> "میلادی · شمسی · قمری"
        AppLanguage.TURKISH -> "Miladi · Şemsi · Hicri"
    }
    val menuCompassLabel = when (lang) {
        AppLanguage.KURMANJI -> "Rûgehnas"
        AppLanguage.SORANI -> "ڕووگەناس"
        AppLanguage.PERSIAN -> "قبله‌نما"
        AppLanguage.TURKISH -> "Pusula"
    }
    val menuCompassSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Aliyê Bakur"
        AppLanguage.SORANI -> "ئاراستەی باکوور"
        AppLanguage.PERSIAN -> "جهت شمال"
        AppLanguage.TURKISH -> "Kuzey Yönü"
    }
    val menuAboutLabel = when (lang) {
        AppLanguage.KURMANJI -> "Derbare"
        AppLanguage.SORANI -> "دەربارە"
        AppLanguage.PERSIAN -> "درباره"
        AppLanguage.TURKISH -> "Hakkında"
    }
    val menuRateLabel = when (lang) {
        AppLanguage.KURMANJI -> "Nirx dayînê"
        AppLanguage.SORANI -> "هەڵسەنگاندنی بەرنامە"
        AppLanguage.PERSIAN -> "امتیاز به برنامه"
        AppLanguage.TURKISH -> "Uygulamayı Puanla"
    }
    val menuRateSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Li ser Google Play"
        AppLanguage.SORANI -> "لە Google Play"
        AppLanguage.PERSIAN -> "در Google Play"
        AppLanguage.TURKISH -> "Google Play'de"
    }

    ModalDrawerSheet(
        modifier = Modifier.width(316.dp),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = drawerBackground,
        drawerContentColor = titleColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Illustrated seasonal header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                MonthHeaderIllustration(
                    month = kurdishMonth,
                    modifier = Modifier.matchParentSize()
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color(0x00000000),
                                    0.35f to Color(0x22000000),
                                    0.65f to Color(0xCC000000),
                                    1.00f to Color(0xF2000000)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, bottom = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (todayDayText.isNotEmpty()) {
                            VectorCalendarIcon(
                                modifier = Modifier.size(20.dp),
                                tint = headerAccent,
                                dayNumber = todayDayText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(headerAccent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = monthLabel,
                            color = headerAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = appTitle,
                        color = Color(0xFFFFFFFF),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = headerSubtitle,
                        color = headerAccent.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(headerAccent)
                )
            }

            // Group 1: General settings & tools
            DrawerGroupHeader(title = groupGeneral, color = groupTitleColor, dividerColor = dividerColor)

            DrawerMenuItem(
                title = menuLanguageLabel,
                subtitle = lang.nativeName,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorLanguageIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onLanguageClick
            )

            DrawerMenuItem(
                title = menuWidgetLabel,
                subtitle = menuWidgetSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorWidgetIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onWidgetClick
            )

            DrawerMenuItem(
                title = menuNotifLabel,
                subtitle = menuNotifSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorNotificationIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onNotificationClick
            )

            DrawerMenuItem(
                title = menuPrayerLabel,
                subtitle = menuPrayerSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorMoonIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onPrayerClick
            )

            DrawerMenuItem(
                title = menuThemeLabel,
                subtitle = menuThemeSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorThemeIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onThemeClick
            )

            DrawerMenuItem(
                title = menuConverterLabel,
                subtitle = menuConverterSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorConverterIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onConverterClick
            )

            DrawerMenuItem(
                title = menuCompassLabel,
                subtitle = menuCompassSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorCompassIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onCompassClick
            )

            // Group 2: About
            DrawerGroupHeader(title = groupAbout, color = groupTitleColor, dividerColor = dividerColor)

            DrawerMenuItem(
                title = menuAboutLabel,
                subtitle = null,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorInfoIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onAboutClick
            )

            DrawerMenuItem(
                title = menuRateLabel,
                subtitle = menuRateSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorStarIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onRateClick
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerGroupHeader(
    title: String,
    color: Color,
    dividerColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 14.dp),
            thickness = 1.dp,
            color = dividerColor
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 18.dp),
            color = color,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun DrawerMenuItem(
    title: String,
    subtitle: String?,
    titleColor: Color,
    subtitleColor: Color,
    iconContainerColor: Color,
    iconBorderColor: Color,
    chevronColor: Color,
    pointChevronLeft: Boolean,
    dividerColor: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconContainerColor, RoundedCornerShape(14.dp))
                    .border(1.dp, iconBorderColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = subtitleColor,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            VectorChevronIcon(
                modifier = Modifier.size(16.dp),
                tint = chevronColor,
                pointLeft = pointChevronLeft
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 12.dp),
            thickness = 0.75.dp,
            color = dividerColor.copy(alpha = 0.75f)
        )
    }
}
