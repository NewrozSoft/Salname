package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.WidgetTextSize
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode
import com.newrozSoft.rojhejmer.ui.theme.previewColors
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

@Composable
fun WidgetSettingsDialog(
    currentLanguage: AppLanguage,
    showEvent: Boolean,
    showHistory: Boolean,
    primaryCalendar: ActiveCalendarType,
    transparency: Int,
    textSize: WidgetTextSize,
    onSave: (
        showEvent: Boolean,
        showHistory: Boolean,
        primaryCalendar: ActiveCalendarType,
        transparency: Int,
        textSize: WidgetTextSize
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localShowEvent by remember { mutableStateOf(showEvent) }
    var localShowHistory by remember { mutableStateOf(showHistory) }
    var localPrimaryCalendar by remember { mutableStateOf(primaryCalendar) }
    var localTransparency by remember { mutableFloatStateOf(transparency.toFloat()) }
    var localTextSize by remember { mutableStateOf(textSize) }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Wîcetan"
        AppLanguage.SORANI -> "ڕێکخستنی ویجت"
        AppLanguage.PERSIAN -> "تنظیمات ویجت"
        AppLanguage.TURKISH -> "Widget Ayarları"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "اولویت تقویم (ڕۆژژمێری سەرەکی)"
        AppLanguage.PERSIAN -> "اولویت تقویم اصلی"
        AppLanguage.TURKISH -> "Ana Takvim Önceliği"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نمایش رویداد روز (بۆنەی ڕۆژ)"
        AppLanguage.PERSIAN -> "نمایش رویداد روز"
        AppLanguage.TURKISH -> "Günün etkinliğini göster"
    }
    val sectionHistory = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana di dîrokê de îro"
        AppLanguage.SORANI -> "نمایش امروز در تاریخ (لە مێژوودا ئەمڕۆ)"
        AppLanguage.PERSIAN -> "نمایش امروز در تاریخ"
        AppLanguage.TURKISH -> "Tarihte bugünü göster"
    }
    val sectionTransparency = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Şeffafiya paşxanê"
        AppLanguage.SORANI -> "ترنسپرنتی (شفافیت) پس زمینه"
        AppLanguage.PERSIAN -> "شفافیت پس‌زمینه"
        AppLanguage.TURKISH -> "Arka plan şeffaflığı"
    }
    val sectionTextSize = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Mezinahiya nivîsê"
        AppLanguage.SORANI -> "قەبارەی نووسین"
        AppLanguage.PERSIAN -> "اندازه متن"
        AppLanguage.TURKISH -> "Metin boyutu"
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
        AppLanguage.KURMANJI -> "Têkildar Bike"
        AppLanguage.SORANI -> "تۆمارکردن"
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.TURKISH -> "Kaydet"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bibe"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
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
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSave(
                            localShowEvent,
                            localShowHistory,
                            localPrimaryCalendar,
                            localTransparency.roundToInt(),
                            localTextSize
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
        AppLanguage.SORANI -> "ڕێکخستنی ناتیفیکیشن بار"
        AppLanguage.PERSIAN -> "تنظیمات نوار اعلان‌ها"
        AppLanguage.TURKISH -> "Bildirim Çubuğu Ayarları"
    }
    val labelEnable = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakikirina agahdarkirinê"
        AppLanguage.SORANI -> "چالاککردنی ناتیفیکیشن بار"
        AppLanguage.PERSIAN -> "فعال‌سازی نوار اعلان"
        AppLanguage.TURKISH -> "Bildirimleri etkinleştir"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "اولویت تقویم (ڕۆژژمێری سەرەکی)"
        AppLanguage.PERSIAN -> "اولویت تقویم اصلی"
        AppLanguage.TURKISH -> "Ana Takvim Önceliği"
    }
    val sectionTypes = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana cureyên salnamyê"
        AppLanguage.SORANI -> "نوع تقویم (دیاریکردنی ڕۆژژمێرەکان)"
        AppLanguage.PERSIAN -> "انواع تقویم‌های نمایشی"
        AppLanguage.TURKISH -> "Gösterilecek takvim türleri"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نمایش رویداد روز (بۆنەی ڕۆژ)"
        AppLanguage.PERSIAN -> "نمایش رویداد روز"
        AppLanguage.TURKISH -> "Günün etkinliğini göster"
    }

    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Têkildar Bike"
        AppLanguage.SORANI -> "تۆمارکردن"
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.TURKISH -> "Kaydet"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bibe"
        AppLanguage.SORANI -> "داخستن"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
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
                            AppLanguage.SORANI -> "قەمری / هجری"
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
        AppLanguage.SORANI -> "دەربارەی ڕۆژژمێری کوردی"
        AppLanguage.PERSIAN -> "درباره سالنامه کردی"
        AppLanguage.TURKISH -> "Kürtçe Takvim Hakkında"
    }
    val body = when (currentLanguage) {
        AppLanguage.KURMANJI ->
            "Salnameya Kurdî (Rojhejmer) salnameyeke rojî ye ku bi Newrozê (21ê Adarê) dest pê dike. " +
                "Sal di 12 mehan de tê dabeşkirin û bi gelemperî 365 roj e (di salên bereket de 366 roj). " +
                "Ev salname li ser çerxa rojê û kevneşopiya salnameya kurdî ya dîrokî hatiye avakirin."
        AppLanguage.SORANI ->
            "ڕۆژژمێری کوردی (ساڵنامەی کوردی) ڕۆژژمێرێکی خۆرییە کە بە نەورۆز (21ی ئازار) دەست پێدەکات. " +
                "ساڵ دەبەشێتەوە بۆ 12 مانگ و بەزۆری 365 ڕۆژە (لە ساڵی پڕدا 366 ڕۆژ). " +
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
    onSave: (enabled: Boolean, autoGps: Boolean) -> Unit,
    onRefreshGpsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localEnabled by remember { mutableStateOf(isEnabled) }

    val title = AppLocalization.getPrayerSettingsTitle(currentLanguage)
    val enableLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakbûna Demên Nêjê"
        AppLanguage.SORANI -> "چالاککردنی اوقات شرعی"
        AppLanguage.PERSIAN -> "فعالسازی اوقات شرعی"
        AppLanguage.TURKISH -> "Ezan Vakitlerini Etkinleştir"
    }
    val gpsSectionTitle = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Cihê GPS"
        AppLanguage.SORANI -> "شوێنی GPS"
        AppLanguage.PERSIAN -> "موقعیت مکانی GPS"
        AppLanguage.TURKISH -> "GPS Konumu"
    }
    val okLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Baş e"
        AppLanguage.SORANI -> "باشە"
        AppLanguage.PERSIAN -> "تأیید"
        AppLanguage.TURKISH -> "Tamam"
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
                            .clickable {
                                localEnabled = !localEnabled
                                onSave(localEnabled, true)
                            }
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
                            onCheckedChange = {
                                localEnabled = it
                                onSave(it, true)
                            }
                        )
                    }

                    if (localEnabled) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // Location & Refresh button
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
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📍 $cityName",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRefreshGpsClick) {
                                com.newrozSoft.rojhejmer.ui.components.VectorRefreshIcon(
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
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
