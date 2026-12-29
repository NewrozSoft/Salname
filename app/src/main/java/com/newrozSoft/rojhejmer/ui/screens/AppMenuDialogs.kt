package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PrayerAsrMethod
import com.newrozSoft.rojhejmer.data.PrayerCalculationMethod
import com.newrozSoft.rojhejmer.data.PrayerCity
import com.newrozSoft.rojhejmer.data.PrayerTimes
import com.newrozSoft.rojhejmer.data.PrayerTimesDatabaseHelper
import com.newrozSoft.rojhejmer.data.PrayerType
import com.newrozSoft.rojhejmer.data.WidgetEventType
import com.newrozSoft.rojhejmer.data.WidgetTextSize
import com.newrozSoft.rojhejmer.data.WidgetColorTheme
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode
import com.newrozSoft.rojhejmer.ui.theme.previewColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun LanguageSettingsDialog(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Ziman"
        AppLanguage.SORANI -> "ڕێکخستنی زمان"
        AppLanguage.PERSIAN -> "تنظیمات زبان"
        AppLanguage.TURKISH -> "Dil Ayarları"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.TURKISH -> "Kapat"
    }
    // Kurmanji is always listed first in the language picker.
    val languageOptions = remember {
        listOf(AppLanguage.KURMANJI) + AppLanguage.entries.filter { it != AppLanguage.KURMANJI }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    languageOptions.forEach { option ->
                        val isSelected = option == currentLanguage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLanguageSelected(option) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onLanguageSelected(option) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = option.nativeName,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
fun ThemeSettingsDialog(
    currentLanguage: AppLanguage,
    themeMode: AppThemeMode,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Hilbijartina Werzê (Temayê)"
        AppLanguage.SORANI -> "دیاریکردنی تمی فەسڵەکان"
        AppLanguage.PERSIAN -> "انتخاب پوسته فصل‌ها"
        AppLanguage.TURKISH -> "Mevsim Teması Seçimi"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.TURKISH -> "Kapat"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val isSelected = mode == themeMode
                        val modeTitle = when (mode) {
                            AppThemeMode.AUTO -> when (currentLanguage) {
                                AppLanguage.KURMANJI -> "Otomatîk (Li gorî demsalê) 🔄"
                                AppLanguage.SORANI -> "خودکار (بەپێی وەرز) 🔄"
                                AppLanguage.PERSIAN -> "خودکار (مطابق با فصل) 🔄"
                                AppLanguage.TURKISH -> "Otomatik (Mevsime göre) 🔄"
                            }
                            AppThemeMode.SPRING -> when (currentLanguage) {
                                AppLanguage.KURMANJI, AppLanguage.TURKISH -> "Bahar 🌸"
                                AppLanguage.SORANI -> "بەهار 🌸"
                                AppLanguage.PERSIAN -> "بهار 🌸"
                            }
                            AppThemeMode.SUMMER -> when (currentLanguage) {
                                AppLanguage.KURMANJI -> "Havîn ☀️"
                                AppLanguage.SORANI -> "هاوین ☀️"
                                AppLanguage.PERSIAN -> "تابستان ☀️"
                                AppLanguage.TURKISH -> "Yaz ☀️"
                            }
                            AppThemeMode.AUTUMN -> when (currentLanguage) {
                                AppLanguage.KURMANJI -> "Payîz 🍁"
                                AppLanguage.SORANI -> "پاییز 🍁"
                                AppLanguage.PERSIAN -> "پاییز 🍁"
                                AppLanguage.TURKISH -> "Sonbahar 🍁"
                            }
                            AppThemeMode.WINTER -> when (currentLanguage) {
                                AppLanguage.KURMANJI -> "Zivistan ❄️"
                                AppLanguage.SORANI -> "زستان ❄️"
                                AppLanguage.PERSIAN -> "زمستان ❄️"
                                AppLanguage.TURKISH -> "Kış ❄️"
                            }
                        }

                        SeasonalThemeOptionRow(
                            mode = mode,
                            title = modeTitle,
                            selected = isSelected,
                            onClick = {
                                onThemeModeSelected(mode)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
private fun SeasonalThemeOptionRow(
    mode: AppThemeMode,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeasonalColorPreviewBadge(mode = mode)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            RadioButton(selected = selected, onClick = null)
        }
    }
}

/** Three-dot Material You style preview of a season's primary color roles. */
@Composable
private fun SeasonalColorPreviewBadge(mode: AppThemeMode) {
    val swatchColors = mode.previewColors()
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        swatchColors.forEach { swatchColor ->
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
            )
        }
    }
}

enum class WidgetKind {
    CALENDAR,
    TRANSPARENT_CALENDAR,
    PRAYER_TIMES,
    SMALL_DATE
}

@Composable
fun WidgetSettingsDialog(
    currentLanguage: AppLanguage,
    showEvent: Boolean,
    showHistory: Boolean,
    showClock: Boolean = false,
    showPrayerTimes: Boolean = false,
    eventType: WidgetEventType,
    primaryCalendar: ActiveCalendarType,
    transparency: Int,
    textSize: WidgetTextSize,
    isCentered: Boolean,
    onAddWidget: (WidgetKind) -> Unit,
    onSave: (
        showEvent: Boolean,
        showHistory: Boolean,
        showClock: Boolean,
        showPrayerTimes: Boolean,
        eventType: WidgetEventType,
        primaryCalendar: ActiveCalendarType,
        transparency: Int,
        textSize: WidgetTextSize,
        isCentered: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localShowEvent by remember { mutableStateOf(showEvent) }
    var localShowHistory by remember { mutableStateOf(showHistory) }
    var localShowClock by remember { mutableStateOf(showClock) }
    var localShowPrayerTimes by remember { mutableStateOf(showPrayerTimes) }
    var localEventType by remember { mutableStateOf(eventType) }
    var localPrimaryCalendar by remember { mutableStateOf(primaryCalendar) }
    var localTransparency by remember { mutableFloatStateOf(transparency.toFloat()) }
    var localTextSize by remember { mutableStateOf(textSize) }
    var localIsCentered by remember { mutableStateOf(isCentered) }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Wîcetan"
        AppLanguage.SORANI -> "ڕێکخستنی ویجت"
        AppLanguage.PERSIAN -> "تنظیمات ویجت"
        AppLanguage.TURKISH -> "Widget Ayarları"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "سەرەکیترین ڕۆژژمێر"
        AppLanguage.PERSIAN -> "اولویت تقویم اصلی"
        AppLanguage.TURKISH -> "Ana Takvim Önceliği"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نیشاندانی بۆنەی ڕۆژ"
        AppLanguage.PERSIAN -> "نمایش رویداد روز"
        AppLanguage.TURKISH -> "Günün etkinliğini göster"
    }
    val sectionHistory = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana di dîrokê de îro"
        AppLanguage.SORANI -> "نیشاندانی لە مێژوودا ئەمڕۆ"
        AppLanguage.PERSIAN -> "نمایش امروز در تاریخ"
        AppLanguage.TURKISH -> "Tarihte bugünü göster"
    }
    val sectionClock = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana saetê di wîcetê de"
        AppLanguage.SORANI -> "نیشاندانی کاتژمێر لە ویجتدا"
        AppLanguage.PERSIAN -> "نمایش ساعت در ویجت"
        AppLanguage.TURKISH -> "Widget'ta saati göster"
    }
    val sectionPrayerTimes = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana demên nimêjê di wîcetê de"
        AppLanguage.SORANI -> "نیشاندانی کاتەکانی نوێژ لە ویجتدا"
        AppLanguage.PERSIAN -> "نمایش اوقات شرعی در ویجت"
        AppLanguage.TURKISH -> "Widget'ta namaz vakitlerini göster"
    }
    val sectionTransparency = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Şeffafiya paşxanê"
        AppLanguage.SORANI -> "ڕوونیی پاشبنەما"
        AppLanguage.PERSIAN -> "شفافیت پس‌زمینه"
        AppLanguage.TURKISH -> "Arka plan şeffaflığı"
    }
    val sectionTextSize = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Mezinahiya nivîsê"
        AppLanguage.SORANI -> "قەبارەی نووسین"
        AppLanguage.PERSIAN -> "اندازه متن"
        AppLanguage.TURKISH -> "Metin boyutu"
    }
    val sectionEnable = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakkirina Wîcetan"
        AppLanguage.SORANI -> "چالاککردنی ویجتەکان"
        AppLanguage.PERSIAN -> "فعال‌سازی ویجت"
        AppLanguage.TURKISH -> "Widget'ı Etkinleştir"
    }
    val enableHint = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Wîcetê li ser rûpela sereke zêde bike"
        AppLanguage.SORANI -> "ویجتەکە زیاد بکە بۆ پەڕەی سەرەکی"
        AppLanguage.PERSIAN -> "ویجت را به صفحه اصلی اضافه کنید"
        AppLanguage.TURKISH -> "Widget'ı ana ekrana ekleyin"
    }
    val addLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Zêde bike"
        AppLanguage.SORANI -> "زیادکردن"
        AppLanguage.PERSIAN -> "افزودن"
        AppLanguage.TURKISH -> "Ekle"
    }
    val widgetCalendarLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Wîceta Salnameyê"
        AppLanguage.SORANI -> "ویجتی ڕۆژژمێر"
        AppLanguage.PERSIAN -> "ویجت تقویم"
        AppLanguage.TURKISH -> "Takvim Widget'ı"
    }
    val widgetTransparentLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Wîceta Salnameyê ya Şeffaf"
        AppLanguage.SORANI -> "ویجتی ڕۆژژمێری شەفاف"
        AppLanguage.PERSIAN -> "ویجت تقویم شفاف"
        AppLanguage.TURKISH -> "Şeffaf Takvim Widget'ı"
    }
    val widgetPrayerLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Wîceta Demên Nimêjê"
        AppLanguage.SORANI -> "ویجتی کاتەکانی نوێژ"
        AppLanguage.PERSIAN -> "ویجت اوقات شرعی"
        AppLanguage.TURKISH -> "Namaz Vakitleri Widget'ı"
    }
    val widgetSmallDateLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Wîceta Dîroka Piçûk"
        AppLanguage.SORANI -> "ویجتی بچووکی بەروار"
        AppLanguage.PERSIAN -> "ویجت کوچک تاریخ"
        AppLanguage.TURKISH -> "Küçük Tarih Widget'ı"
    }
    val sectionEventType = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Cureyê bûyerê"
        AppLanguage.SORANI -> "جۆری بۆنە"
        AppLanguage.PERSIAN -> "نوع رویداد"
        AppLanguage.TURKISH -> "Etkinlik türü"
    }
    val eventTypeLabel: (WidgetEventType) -> String = { type ->
        when (type) {
            WidgetEventType.ALL -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Hemû"
                AppLanguage.SORANI -> "هەموو"
                AppLanguage.PERSIAN -> "همه"
                AppLanguage.TURKISH -> "Tümü"
            }
            WidgetEventType.HOLIDAYS -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Betlaneyên fermî"
                AppLanguage.SORANI -> "پشووە فەرمییەکان"
                AppLanguage.PERSIAN -> "تعطیلات رسمی"
                AppLanguage.TURKISH -> "Resmi tatiller"
            }
            WidgetEventType.KURDISH -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Kurdî"
                AppLanguage.SORANI -> "کوردی"
                AppLanguage.PERSIAN -> "کردی"
                AppLanguage.TURKISH -> "Kürtçe"
            }
            WidgetEventType.HISTORICAL -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Dîrokî"
                AppLanguage.SORANI -> "مێژوویی"
                AppLanguage.PERSIAN -> "تاریخی"
                AppLanguage.TURKISH -> "Tarihi"
            }
        }
    }
    val textSizeLabel: (WidgetTextSize) -> String = { size ->
        when (size) {
            WidgetTextSize.SMALL -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Biçûk"
                AppLanguage.SORANI -> "بچووک"
                AppLanguage.PERSIAN -> "کوچک"
                AppLanguage.TURKISH -> "Küçük"
            }
            WidgetTextSize.MEDIUM -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Navîn"
                AppLanguage.SORANI -> "ناوەند"
                AppLanguage.PERSIAN -> "متوسط"
                AppLanguage.TURKISH -> "Orta"
            }
            WidgetTextSize.LARGE -> when (currentLanguage) {
                AppLanguage.KURMANJI -> "Mezin"
                AppLanguage.SORANI -> "گەورە"
                AppLanguage.PERSIAN -> "بزرگ"
                AppLanguage.TURKISH -> "Büyük"
            }
        }
    }
    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tomar bike"
        AppLanguage.SORANI -> "تۆمارکردن"
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.TURKISH -> "Kaydet"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bike"
        AppLanguage.SORANI -> "پاشگەزبوونەوە"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
    }
    val sectionCentered = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Naverok û nivîs li navendê"
        AppLanguage.SORANI -> "ناوەڕاستکردنی نووسین و ناوەڕۆک"
        AppLanguage.PERSIAN -> "وسط‌چین کردن متن‌ها و محتوا"
        AppLanguage.TURKISH -> "Metinleri ve içeriği ortala"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // 1. Enable / add widgets from inside the app
                    Text(
                        text = sectionEnable,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = enableHint,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    listOf(
                        WidgetKind.CALENDAR to widgetCalendarLabel,
                        WidgetKind.TRANSPARENT_CALENDAR to widgetTransparentLabel,
                        WidgetKind.PRAYER_TIMES to widgetPrayerLabel,
                        WidgetKind.SMALL_DATE to widgetSmallDateLabel
                    ).forEach { (kind, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            FilledTonalButton(
                                onClick = { onAddWidget(kind) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = addLabel, fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 2. Widget text size
                    Text(
                        text = sectionTextSize,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WidgetTextSize.entries.forEach { size ->
                            val isSelected = localTextSize == size
                            FilterChip(
                                selected = isSelected,
                                onClick = { localTextSize = size },
                                label = {
                                    Text(
                                        text = textSizeLabel(size),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 3. Primary calendar type
                    Text(
                        text = sectionPriority,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ActiveCalendarType.entries.forEach { calType ->
                        val isSelected = calType == localPrimaryCalendar
                        val label = AppLocalization.getCalendarName(calType, currentLanguage)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { localPrimaryCalendar = calType }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { localPrimaryCalendar = calType }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, fontSize = 15.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 4. Daily event show/hide and event type
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localShowEvent = !localShowEvent }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionEvent,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = localShowEvent,
                            onCheckedChange = { localShowEvent = it }
                        )
                    }

                    if (localShowEvent) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sectionEventType,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        WidgetEventType.entries.chunked(2).forEach { rowTypes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowTypes.forEach { type ->
                                    val isSelected = localEventType == type
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { localEventType = type },
                                        label = {
                                            Text(
                                                text = eventTypeLabel(type),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowTypes.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localShowHistory = !localShowHistory }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionHistory,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = localShowHistory,
                            onCheckedChange = { localShowHistory = it }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localShowClock = !localShowClock }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionClock,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = localShowClock,
                            onCheckedChange = { localShowClock = it }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localShowPrayerTimes = !localShowPrayerTimes }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionPrayerTimes,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = localShowPrayerTimes,
                            onCheckedChange = { localShowPrayerTimes = it }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 5. Background transparency
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionTransparency,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${localTransparency.roundToInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = localTransparency,
                        onValueChange = { localTransparency = it },
                        valueRange = 0f..100f,
                        steps = 19
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localIsCentered = !localIsCentered }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionCentered,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = localIsCentered,
                            onCheckedChange = { localIsCentered = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSave(
                            localShowEvent,
                            localShowHistory,
                            localShowClock,
                            localShowPrayerTimes,
                            localEventType,
                            localPrimaryCalendar,
                            localTransparency.roundToInt(),
                            localTextSize,
                            localIsCentered
                        )
                        onDismiss()
                    }
                ) {
                    Text(saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
fun NotificationSettingsDialog(
    currentLanguage: AppLanguage,
    enabled: Boolean,
    showEvent: Boolean,
    primaryCalendar: ActiveCalendarType,
    showKurdish: Boolean,
    showPersian: Boolean,
    showGregorian: Boolean,
    showHijri: Boolean,
    onSave: (
        enabled: Boolean,
        showEvent: Boolean,
        primaryCalendar: ActiveCalendarType,
        showKurdish: Boolean,
        showPersian: Boolean,
        showGregorian: Boolean,
        showHijri: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localEnabled by remember { mutableStateOf(enabled) }
    var localShowEvent by remember { mutableStateOf(showEvent) }
    var localPrimaryCalendar by remember { mutableStateOf(primaryCalendar) }
    var localShowKurdish by remember { mutableStateOf(showKurdish) }
    var localShowPersian by remember { mutableStateOf(showPersian) }
    var localShowGregorian by remember { mutableStateOf(showGregorian) }
    var localShowHijri by remember { mutableStateOf(showHijri) }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Agahdarkirinê"
        AppLanguage.SORANI -> "ڕێکخستنی ئاگادارییەکان"
        AppLanguage.PERSIAN -> "تنظیمات نوار اعلان‌ها"
        AppLanguage.TURKISH -> "Bildirim Çubuğu Ayarları"
    }
    val labelEnable = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakkirina agahdarkirinê"
        AppLanguage.SORANI -> "چالاککردنی ئاگادارییەکان"
        AppLanguage.PERSIAN -> "فعال‌سازی نوار اعلان"
        AppLanguage.TURKISH -> "Bildirimleri etkinleştir"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "سەرەکیترین ڕۆژژمێر"
        AppLanguage.PERSIAN -> "اولویت تقویم اصلی"
        AppLanguage.TURKISH -> "Ana Takvim Önceliği"
    }
    val sectionTypes = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana cureyên salnamyê"
        AppLanguage.SORANI -> "دیاریکردنی جۆرەکانی ڕۆژژمێر"
        AppLanguage.PERSIAN -> "انواع تقویم‌های نمایشی"
        AppLanguage.TURKISH -> "Gösterilecek takvim türleri"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نیشاندانی بۆنەی ڕۆژ"
        AppLanguage.PERSIAN -> "نمایش رویداد روز"
        AppLanguage.TURKISH -> "Günün etkinliğini göster"
    }

    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tomar bike"
        AppLanguage.SORANI -> "تۆمارکردن"
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.TURKISH -> "Kaydet"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bike"
        AppLanguage.SORANI -> "پاشگەزبوونەوە"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
    }
    val sectionCentered = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Naverok û nivîs li navendê"
        AppLanguage.SORANI -> "ناوەڕاستکردنی نووسین و ناوەڕۆک"
        AppLanguage.PERSIAN -> "وسط‌چین کردن متن‌ها و محتوا"
        AppLanguage.TURKISH -> "Metinleri ve içeriği ortala"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localEnabled = !localEnabled }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = labelEnable,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = localEnabled,
                            onCheckedChange = { localEnabled = it }
                        )
                    }

                    if (localEnabled) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = sectionPriority,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ActiveCalendarType.entries.forEach { calType ->
                            val isSelected = calType == localPrimaryCalendar
                            val label = AppLocalization.getCalendarName(calType, currentLanguage)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { localPrimaryCalendar = calType }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { localPrimaryCalendar = calType }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = label, fontSize = 15.sp)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = sectionTypes,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        val kLabel = AppLocalization.getCalendarName(ActiveCalendarType.KURDISH, currentLanguage)
                        val pLabel = AppLocalization.getCalendarName(ActiveCalendarType.PERSIAN, currentLanguage)
                        val gLabel = AppLocalization.getCalendarName(ActiveCalendarType.GREGORIAN, currentLanguage)
                        val hLabel = when (currentLanguage) {
                            AppLanguage.KURMANJI -> "Hicrî / Qemerî"
                            AppLanguage.SORANI -> "کۆچی / هجری"
                            AppLanguage.PERSIAN -> "قمری / هجری"
                            AppLanguage.TURKISH -> "Hicri"
                        }

                        CheckboxRow(
                            label = kLabel,
                            checked = localShowKurdish,
                            onCheckedChange = { localShowKurdish = it }
                        )
                        CheckboxRow(
                            label = pLabel,
                            checked = localShowPersian,
                            onCheckedChange = { localShowPersian = it }
                        )
                        CheckboxRow(
                            label = gLabel,
                            checked = localShowGregorian,
                            onCheckedChange = { localShowGregorian = it }
                        )
                        CheckboxRow(
                            label = hLabel,
                            checked = localShowHijri,
                            onCheckedChange = { localShowHijri = it }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { localShowEvent = !localShowEvent }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sectionEvent,
                                modifier = Modifier.weight(1f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Switch(
                                checked = localShowEvent,
                                onCheckedChange = { localShowEvent = it }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSave(
                            localEnabled,
                            localShowEvent,
                            localPrimaryCalendar,
                            localShowKurdish,
                            localShowPersian,
                            localShowGregorian,
                            localShowHijri
                        )
                        onDismiss()
                    }
                ) {
                    Text(saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, fontSize = 14.sp)
    }
}

@Composable
fun AboutKurdishCalendarDialog(
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Der barê Salnameya Kurdî"
        AppLanguage.SORANI -> "دەربارەی ساڵنامەی کوردی"
        AppLanguage.PERSIAN -> "درباره سالنامه کردی"
        AppLanguage.TURKISH -> "Kürtçe Takvim Hakkında"
    }
    val body = when (currentLanguage) {
        AppLanguage.KURMANJI ->
            "Salnameya Kurdî salnameyeke rojî ye ku bi Newrozê (21ê Adarê) dest pê dike. " +
                "Sal di 12 mehan de tê dabeşkirin û bi gelemperî 365 roj e (di salên kebese de 366 roj). " +
                "Ev salname li ser çerxa rojê û kevneşopiya salnameya kurdî ya dîrokî hatiye avakirin."
        AppLanguage.SORANI ->
            "ساڵنامەی کوردی ڕۆژژمێرێکی خۆرییە کە بە نەورۆز (21ی ئازار) دەست پێدەکات. " +
                "ساڵ دابەش دەبێت بۆ 12 مانگ و بەزۆری 365 ڕۆژە (لە ساڵی پڕدا 366 ڕۆژ). " +
                "ئەم ڕۆژژمێرە لەسەر بنەمای خولگەی خۆر و نەریتی ڕۆژژمێری کوردی دامەزراوە."
        AppLanguage.PERSIAN ->
            "سالنامه کردی یک تقویم خورشیدی است که با نوروز (۲۱ مارس / ۱ فروردین) آغاز می‌شود. " +
                "سال شامل ۱۲ ماه بوده و معمولاً ۳۶۵ روز است (در سال کبیسه ۳۶۶ روز). " +
                "این تقویم بر پایه گردش خورشید و سنت‌های تاریخی کردی شکل گرفته است."
        AppLanguage.TURKISH ->
            "Kürtçe Takvim, Nevruz ile (21 Mart) başlayan güneş tabanlı bir takvimdir. " +
                "Yıl 12 aya bölünmüş olup genellikle 365 gündür (artık yıllarda 366 gün). " +
                "Bu takvim güneş döngüsüne ve tarihi Kürt takvimi geleneklerine dayanmaktadır."
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.TURKISH -> "Kapat"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = body,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Newroz: 21 Adar / 21 ئازار / ۱ فروردین / 21 Mart",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
fun PrayerSettingsDialog(
    currentLanguage: AppLanguage,
    isEnabled: Boolean,
    autoGps: Boolean,
    cityName: String,
    isUpdatingLocation: Boolean = false,
    prayerTimes: PrayerTimes? = null,
    fajrOffset: Int = 0,
    dhuhrOffset: Int = 0,
    asrOffset: Int = 0,
    maghribOffset: Int = 0,
    ishaOffset: Int = 0,
    onSave: (
        enabled: Boolean,
        autoGps: Boolean,
        fajrOffset: Int,
        dhuhrOffset: Int,
        asrOffset: Int,
        maghribOffset: Int,
        ishaOffset: Int
    ) -> Unit,
    onEnableWithoutCity: () -> Unit = {},
    onCityClick: () -> Unit = {},
    onRefreshGpsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localEnabled by remember { mutableStateOf(isEnabled) }
    var localFajrOffset by remember { mutableIntStateOf(fajrOffset) }
    var localDhuhrOffset by remember { mutableIntStateOf(dhuhrOffset) }
    var localAsrOffset by remember { mutableIntStateOf(asrOffset) }
    var localMaghribOffset by remember { mutableIntStateOf(maghribOffset) }
    var localIshaOffset by remember { mutableIntStateOf(ishaOffset) }

    LaunchedEffect(isEnabled, fajrOffset, dhuhrOffset, asrOffset, maghribOffset, ishaOffset) {
        localEnabled = isEnabled
        localFajrOffset = fajrOffset
        localDhuhrOffset = dhuhrOffset
        localAsrOffset = asrOffset
        localMaghribOffset = maghribOffset
        localIshaOffset = ishaOffset
    }

    val title = AppLocalization.getPrayerSettingsTitle(currentLanguage)
    val offsetsTitle = AppLocalization.getPrayerOffsetsTitle(currentLanguage)
    val enableLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakkirina Demên Nimêjê"
        AppLanguage.SORANI -> "چالاککردنی کاتەکانی نوێژ"
        AppLanguage.PERSIAN -> "فعالسازی اوقات شرعی"
        AppLanguage.TURKISH -> "Ezan Vakitlerini Etkinleştir"
    }
    val gpsSectionTitle = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Cihê GPS / Bajar"
        AppLanguage.SORANI -> "شوێنی GPS / شار"
        AppLanguage.PERSIAN -> "موقعیت مکانی GPS / شهر"
        AppLanguage.TURKISH -> "GPS Konumu / Şehir"
    }
    val noCityLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tu bajar nehatiye hilbijartin"
        AppLanguage.SORANI -> "هیچ شارێک هەڵنەبژێردراوە"
        AppLanguage.PERSIAN -> "هیچ شهری انتخاب نشده است"
        AppLanguage.TURKISH -> "Henüz şehir seçilmedi"
    }
    val chooseCityLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Bajar hilbijêre"
        AppLanguage.SORANI -> "شار هەڵبژێرە"
        AppLanguage.PERSIAN -> "انتخاب شهر"
        AppLanguage.TURKISH -> "Şehir seç"
    }
    val okLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Baş e"
        AppLanguage.SORANI -> "باشە"
        AppLanguage.PERSIAN -> "تأیید"
        AppLanguage.TURKISH -> "Tamam"
    }

    val saveCurrent: (Boolean, Int, Int, Int, Int, Int) -> Unit = { enabled, fajr, dhuhr, asr, maghrib, isha ->
        onSave(enabled, autoGps, fajr, dhuhr, asr, maghrib, isha)
    }

    val toggleEnabled: (Boolean) -> Unit = { checked ->
        if (checked && cityName.isBlank()) {
            onEnableWithoutCity()
        } else {
            localEnabled = checked
            saveCurrent(checked, localFajrOffset, localDhuhrOffset, localAsrOffset, localMaghribOffset, localIshaOffset)
        }
    }

    val updateOffset: (PrayerType, Int) -> Unit = { prayerType, newOffset ->
        val clamped = newOffset.coerceIn(-60, 60)
        when (prayerType) {
            PrayerType.FAJR -> localFajrOffset = clamped
            PrayerType.DHUHR -> localDhuhrOffset = clamped
            PrayerType.ASR -> localAsrOffset = clamped
            PrayerType.MAGHRIB -> localMaghribOffset = clamped
            PrayerType.ISHA -> localIshaOffset = clamped
            else -> {}
        }
        saveCurrent(localEnabled, localFajrOffset, localDhuhrOffset, localAsrOffset, localMaghribOffset, localIshaOffset)
    }

    val dailyPrayers = remember {
        listOf(
            PrayerType.FAJR,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Enable switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { toggleEnabled(!localEnabled) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = enableLabel,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = localEnabled,
                            onCheckedChange = toggleEnabled
                        )
                    }

                    if (localEnabled || cityName.isBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // Location & city picker
                        Text(
                            text = gpsSectionTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCityClick() }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (cityName.isBlank()) noCityLabel else "📍 $cityName",
                                    fontSize = 14.sp,
                                    color = if (cityName.isBlank()) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (cityName.isBlank()) {
                                    Text(
                                        text = chooseCityLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isUpdatingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                IconButton(onClick = onRefreshGpsClick) {
                                    com.newrozSoft.rojhejmer.ui.components.VectorRefreshIcon(
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (cityName.isNotBlank()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            Text(
                                text = offsetsTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            dailyPrayers.forEach { pType ->
                                val currentOffset = when (pType) {
                                    PrayerType.FAJR -> localFajrOffset
                                    PrayerType.DHUHR -> localDhuhrOffset
                                    PrayerType.ASR -> localAsrOffset
                                    PrayerType.MAGHRIB -> localMaghribOffset
                                    PrayerType.ISHA -> localIshaOffset
                                    else -> 0
                                }
                                val prayerTimeStr = when (pType) {
                                    PrayerType.FAJR -> prayerTimes?.fajr
                                    PrayerType.DHUHR -> prayerTimes?.dhuhr
                                    PrayerType.ASR -> prayerTimes?.asr
                                    PrayerType.MAGHRIB -> prayerTimes?.maghrib
                                    PrayerType.ISHA -> prayerTimes?.isha
                                    else -> null
                                }
                                val prayerName = AppLocalization.getPrayerName(pType, currentLanguage)
                                val labelText = if (!prayerTimeStr.isNullOrBlank()) "$prayerName ($prayerTimeStr)" else prayerName

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = labelText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clickable(enabled = currentOffset > -60) {
                                                    updateOffset(pType, currentOffset - 1)
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "-",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentOffset > -60) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (currentOffset != 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        ) {
                                            Text(
                                                text = AppLocalization.formatOffsetMinutes(currentOffset, currentLanguage),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (currentOffset != 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clickable(enabled = currentOffset < 60) {
                                                    updateOffset(pType, currentOffset + 1)
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "+",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentOffset < 60) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(okLabel)
                }
            }
        )
    }
}

@Composable
fun PrayerCityDialog(
    currentLanguage: AppLanguage,
    currentCity: String,
    isUpdatingLocation: Boolean,
    locationError: String?,
    onRequestLocation: () -> Unit,
    onCitySelected: (PrayerCity) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    val dbHelper = remember { PrayerTimesDatabaseHelper.getInstance(context.applicationContext) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PrayerCity>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.isEmpty()) {
            results = emptyList()
            isSearching = false
        } else {
            isSearching = true
            results = withContext(Dispatchers.IO) {
                dbHelper.searchCities(q, 40)
            }
            isSearching = false
        }
    }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Hilbijartina Bajarê Nimêjê"
        AppLanguage.SORANI -> "هەڵبژاردنی شاری نوێژ"
        AppLanguage.PERSIAN -> "انتخاب شهر برای اوقات شرعی"
        AppLanguage.TURKISH -> "Namaz İçin Şehir Seçimi"
    }
    val message = when (currentLanguage) {
        AppLanguage.KURMANJI ->
            "Ji bo dîtina demên nimêjê, cihê xwe bi GPS çalak bike an jî bajarê xwe hilbijêre."
        AppLanguage.SORANI ->
            "بۆ پیشاندانی کاتەکانی نوێژ، شوێنی خۆت بە GPS چالاک بکە یان شارەکەت هەڵبژێرە."
        AppLanguage.PERSIAN ->
            "برای نمایش اوقات شرعی، موقعیت مکانی خود را با GPS فعال کنید یا شهر خود را انتخاب کنید."
        AppLanguage.TURKISH ->
            "Namaz vakitlerini görmek için konumunuzu GPS ile etkinleştirin veya şehrinizi seçin."
    }
    val gpsLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakkirina GPS û girtina cihê min"
        AppLanguage.SORANI -> "چالاککردنی GPS و وەرگرتنی شوێنم"
        AppLanguage.PERSIAN -> "فعال‌سازی GPS و دریافت موقعیت من"
        AppLanguage.TURKISH -> "GPS'i Etkinleştir ve Konumumu Al"
    }
    val currentCityPrefix = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Bajarê niha:"
        AppLanguage.SORANI -> "شاری ئێستا:"
        AppLanguage.PERSIAN -> "شهر فعلی:"
        AppLanguage.TURKISH -> "Mevcut şehir:"
    }
    val searchTitle = when (currentLanguage) {
        AppLanguage.KURMANJI -> "An jî bajarî hilbijêre"
        AppLanguage.SORANI -> "یان شار هەڵبژێرە"
        AppLanguage.PERSIAN -> "یا شهر را انتخاب کنید"
        AppLanguage.TURKISH -> "Veya şehir seçin"
    }
    val searchHint = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Navê bajarî binivîse..."
        AppLanguage.SORANI -> "ناوی شار بنووسە..."
        AppLanguage.PERSIAN -> "نام شهر را وارد کنید..."
        AppLanguage.TURKISH -> "Şehir adını yazın..."
    }
    val emptyResultsLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Bajar nehat dîtin"
        AppLanguage.SORANI -> "شار نەدۆزرایەوە"
        AppLanguage.PERSIAN -> "شهری یافت نشد"
        AppLanguage.TURKISH -> "Şehir bulunamadı"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.TURKISH -> "Kapat"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (currentCity.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$currentCityPrefix $currentCity",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onRequestLocation,
                        enabled = !isUpdatingLocation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isUpdatingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(text = "📍 $gpsLabel", fontSize = 13.sp)
                    }
                    if (!locationError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = locationError,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text(
                        text = searchTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = {
                            Text(text = searchHint, fontSize = 13.sp)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (query.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        when {
                            isSearching -> {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                            results.isEmpty() -> {
                                Text(
                                    text = emptyResultsLabel,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            else -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                ) {
                                    items(results) { city ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onCitySelected(city) }
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = city.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (city.country.isNotBlank()) {
                                                    Text(
                                                        text = city.country,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(closeLabel)
                }
            }
        )
    }
}

@Composable
fun CalendarSettingsDialog(
    currentLanguage: AppLanguage,
    activeCalendar: ActiveCalendarType,
    firstDayOfWeek: Int,
    weekendDays: Set<Int>,
    showDiDirokeDeIro: Boolean,
    hijriOffsetDays: Int,
    onSave: (
        activeCalendar: ActiveCalendarType,
        firstDayOfWeek: Int,
        weekendDays: Set<Int>,
        showDiDirokeDeIro: Boolean,
        hijriOffsetDays: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    var localActiveCalendar by remember { mutableStateOf(activeCalendar) }
    var localFirstDayOfWeek by remember { mutableIntStateOf(firstDayOfWeek) }
    var localWeekendDays by remember { mutableStateOf(weekendDays) }
    var localShowDiDiroke by remember { mutableStateOf(showDiDirokeDeIro) }

    var localHijriOffset by remember { mutableIntStateOf(hijriOffsetDays) }

    val sectionHijriOffset = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rastkirina dîroka Hicrî (roj)"
        AppLanguage.SORANI -> "ڕاستکردنەوەی ڕێکەوتی کۆچی (ڕۆژ)"
        AppLanguage.PERSIAN -> "تنظیم تاریخ قمری (روز)"
        AppLanguage.TURKISH -> "Hicri tarih düzeltmesi (gün)"
    }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Salnameyê"
        AppLanguage.SORANI -> "ڕێکخستنی ڕۆژژمێر"
        AppLanguage.PERSIAN -> "تنظیمات تقویم"
        AppLanguage.TURKISH -> "Takvim Ayarları"
    }

    val sectionPrimaryCalendar = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Salnameya Pêşferz (Sereke)"
        AppLanguage.SORANI -> "ڕۆژژمێری پێش‌فەرز (سەرەکی)"
        AppLanguage.PERSIAN -> "تقویم پیش‌فرض (اصلی)"
        AppLanguage.TURKISH -> "Varsayılan Takvim"
    }

    val sectionFirstDayOfWeek = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Roja destpêka hefteyê"
        AppLanguage.SORANI -> "ڕۆژی دەستپێکی هەفتە"
        AppLanguage.PERSIAN -> "روز ابتدای هفته"
        AppLanguage.TURKISH -> "Haftanın İlk Günü"
    }

    val sectionWeekendDays = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rojên dawiya hefteyê (Bêhnvedan)"
        AppLanguage.SORANI -> "ڕۆژەکانی کۆتایی هەفتە (پشوو)"
        AppLanguage.PERSIAN -> "روزهای انتهای هفته (تعطیلات)"
        AppLanguage.TURKISH -> "Hafta Sonu Günleri"
    }

    val sectionShowDiDiroke = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana kadrê «di dîrokê de îro»"
        AppLanguage.SORANI -> "نیشاندانی کادری «لە مێژوودا ئەمڕۆ»"
        AppLanguage.PERSIAN -> "نمایش کادر «در تاریخ امروز»"
        AppLanguage.TURKISH -> "«Tarihte Bugün» kutusunu göster"
    }

    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tomar bike"
        AppLanguage.SORANI -> "پاشەکەوت"
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.TURKISH -> "Kaydet"
    }

    val cancelLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bike"
        AppLanguage.SORANI -> "پاشگەزبوونەوە"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
    }

    val dayNames = AppLocalization.getDaysOfWeek(currentLanguage)

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // 1. Primary Calendar Selection
                    Text(
                        text = sectionPrimaryCalendar,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ActiveCalendarType.entries.forEach { calType ->
                        val isSelected = calType == localActiveCalendar
                        val label = AppLocalization.getCalendarName(calType, currentLanguage)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { localActiveCalendar = calType }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { localActiveCalendar = calType }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, fontSize = 15.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 2. First Day of Week Selection
                    Text(
                        text = sectionFirstDayOfWeek,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dayNames.forEachIndexed { index, dayName ->
                            val isSelected = (index == localFirstDayOfWeek)
                            FilterChip(
                                selected = isSelected,
                                onClick = { localFirstDayOfWeek = index },
                                label = {
                                    Text(
                                        text = dayName,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 3. Weekend Days Selection (Multi-select)
                    Text(
                        text = sectionWeekendDays,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dayNames.forEachIndexed { index, dayName ->
                            val isSelected = localWeekendDays.contains(index)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    localWeekendDays = if (isSelected) {
                                        localWeekendDays - index
                                    } else {
                                        localWeekendDays + index
                                    }
                                },
                                label = {
                                    Text(
                                        text = dayName,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Text(
                        text = sectionHijriOffset,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (-2..2).forEach { days ->
                            FilterChip(
                                selected = days == localHijriOffset,
                                onClick = { localHijriOffset = days },
                                // LTR mark keeps the sign on the left in RTL languages.
                                label = { Text("\u200E" + if (days > 0) "+$days" else "$days") }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // 4. Di Dîrokê De Îro Card Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { localShowDiDiroke = !localShowDiDiroke }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionShowDiDiroke,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = localShowDiDiroke,
                            onCheckedChange = { localShowDiDiroke = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSave(
                            localActiveCalendar,
                            localFirstDayOfWeek,
                            localWeekendDays,
                            localShowDiDiroke,
                            localHijriOffset
                        )
                    }
                ) {
                    Text(saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(cancelLabel)
                }
            }
        )
    }
}

