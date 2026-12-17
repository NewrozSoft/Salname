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
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.ui.components.MonthHeaderIllustration
import com.newrozSoft.rojhejmer.ui.components.VectorChevronIcon
import com.newrozSoft.rojhejmer.ui.components.VectorCompassIcon
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.components.VectorInfoIcon
import com.newrozSoft.rojhejmer.ui.components.VectorLanguageIcon
import com.newrozSoft.rojhejmer.ui.components.VectorThemeIcon

// Palette inspired by NewrozSoft / Kaniya Helbestan navigation drawer.
private val GoldAccent = Color(0xFFC8963E)
private val GoldLight = Color(0xFFE5C27B)
private val Parchment = Color(0xFFF7F4EC)
private val NightBackground = Color(0xFF0E1715)
private val ItemTitleLight = Color(0xFF1A231F)
private val ItemTitleDark = Color(0xFFF4F1EA)
private val ItemSubtitleLight = Color(0xFF5F6B64)
private val ItemSubtitleDark = Color(0xFF9BA8A1)
private val IconContainerLight = Color(0xFFE7F1EC)
private val IconBorderLight = Color(0xFFC4DBD0)
private val IconContainerDark = Color(0xFF1D332C)
private val IconBorderDark = Color(0xFF2E4D42)
private val IconTintLight = Color(0xFF0F5132)
private val IconTintDark = Color(0xFF6CC49B)
private val DividerLight = Color(0xFFE5DFD2)
private val DividerDark = Color(0xFF253832)

@Composable
fun AppDrawerContent(
    lang: AppLanguage,
    isDarkTheme: Boolean,
    appTitle: String,
    kurdishMonth: Int,
    onLanguageClick: () -> Unit,
    onThemeClick: () -> Unit,
    onConverterClick: () -> Unit,
    onAboutClick: () -> Unit,
    onCompassClick: () -> Unit
) {
    val drawerBackground = if (isDarkTheme) NightBackground else Parchment
    val titleColor = if (isDarkTheme) ItemTitleDark else ItemTitleLight
    val subtitleColor = if (isDarkTheme) ItemSubtitleDark else ItemSubtitleLight
    val iconContainer = if (isDarkTheme) IconContainerDark else IconContainerLight
    val iconBorder = if (isDarkTheme) IconBorderDark else IconBorderLight
    val iconTint = if (isDarkTheme) IconTintDark else IconTintLight
    val dividerColor = if (isDarkTheme) DividerDark else DividerLight
    val groupTitleColor = if (isDarkTheme) GoldLight else Color(0xFF0F5132)
    val chevronColor = ItemSubtitleLight.copy(alpha = 0.7f)

    val headerSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Rojhejmer"
        AppLanguage.SORANI -> "ڕۆژژمێری کوردی"
    }
    val monthLabel = AppLocalization.getKurdishMonthName(kurdishMonth, lang)
    val groupGeneral = when (lang) {
        AppLanguage.KURMANJI -> "Giştî"
        AppLanguage.SORANI -> "گشتی"
    }
    val groupAbout = when (lang) {
        AppLanguage.KURMANJI -> "Der barê"
        AppLanguage.SORANI -> "دەربارە"
    }
    val menuLanguageLabel = when (lang) {
        AppLanguage.KURMANJI -> "Rêkxistina Ziman"
        AppLanguage.SORANI -> "ڕێکخستنی زمان"
    }
    val menuThemeLabel = when (lang) {
        AppLanguage.KURMANJI -> "Tema Ron û Tarî"
        AppLanguage.SORANI -> "ڕووبەنگی ڕوون و تاریک"
    }
    val menuThemeSubtitle = when (lang) {
        AppLanguage.KURMANJI -> if (isDarkTheme) "Tema Tarî" else "Tema Ron"
        AppLanguage.SORANI -> if (isDarkTheme) "ڕووبەنگی تاریک" else "ڕووبەنگی ڕوون"
    }
    val menuConverterLabel = when (lang) {
        AppLanguage.KURMANJI -> "Gûhartin"
        AppLanguage.SORANI -> "گۆڕینی بەروار"
    }
    val menuConverterSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Zayînî · Şemsî · Hicrî"
        AppLanguage.SORANI -> "زایینی · شەمسی · قەمری"
    }
    val menuAboutLabel = when (lang) {
        AppLanguage.KURMANJI -> "Der barê Salnameya Kurdî"
        AppLanguage.SORANI -> "دەربارەی ڕۆژژمێری کوردی"
    }
    val menuCompassLabel = when (lang) {
        AppLanguage.KURMANJI -> "Kompas"
        AppLanguage.SORANI -> "قیبلەنما"
    }
    val menuCompassSubtitle = when (lang) {
        AppLanguage.KURMANJI -> "Aliyê Bakur"
        AppLanguage.SORANI -> "ئاراستەی باکوور"
    }

    ModalDrawerSheet(
        modifier = Modifier.width(306.dp),
        drawerShape = RectangleShape,
        drawerContainerColor = drawerBackground,
        drawerContentColor = titleColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Illustrated seasonal header: the artwork changes every Kurdish month
            // according to the device date (weather, farming and daily life in Kurdistan).
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                MonthHeaderIllustration(
                    month = kurdishMonth,
                    modifier = Modifier.matchParentSize()
                )

                // Scrim that keeps the title readable over the illustration.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color(0x00000000),
                                    0.35f to Color(0x22000000),
                                    0.62f to Color(0x9905100C),
                                    1.00f to Color(0xE6081712)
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
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(GoldLight, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = monthLabel,
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = appTitle,
                        color = Color(0xFFFDFBF5),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = headerSubtitle,
                        color = GoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(GoldAccent)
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
                iconTint = iconTint,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorLanguageIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onLanguageClick
            )

            DrawerMenuItem(
                title = menuThemeLabel,
                subtitle = menuThemeSubtitle,
                titleColor = titleColor,
                subtitleColor = subtitleColor,
                iconContainerColor = iconContainer,
                iconBorderColor = iconBorder,
                iconTint = iconTint,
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
                iconTint = iconTint,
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
                iconTint = iconTint,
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
                iconTint = iconTint,
                chevronColor = chevronColor,
                pointChevronLeft = lang.isRtl,
                dividerColor = dividerColor,
                icon = { VectorInfoIcon(modifier = Modifier.size(19.dp), tint = iconTint) },
                onClick = onAboutClick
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
    iconTint: Color,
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
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconContainerColor, RoundedCornerShape(11.dp))
                    .border(1.dp, iconBorderColor, RoundedCornerShape(11.dp)),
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
