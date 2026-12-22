package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode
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
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AppLanguage.entries.forEach { option ->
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
    isDarkTheme: Boolean,
    onThemeSelected: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tema Ron û Tarî"
        AppLanguage.SORANI -> "ڕووبەنگی ڕوون و تاریک"
    }
    val lightLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tema Ron"
        AppLanguage.SORANI -> "ڕووبەنگی ڕوون"
    }
    val darkLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Tema Tarî"
        AppLanguage.SORANI -> "ڕووبەنگی تاریک"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ThemeOptionRow(
                        label = lightLabel,
                        selected = !isDarkTheme,
                        onClick = { onThemeSelected(false) }
                    )
                    ThemeOptionRow(
                        label = darkLabel,
                        selected = isDarkTheme,
                        onClick = { onThemeSelected(true) }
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
private fun ThemeOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun WidgetSettingsDialog(
    currentLanguage: AppLanguage,
    showEvent: Boolean,
    showHistory: Boolean,
    primaryCalendar: ActiveCalendarType,
    transparency: Int,
    onSave: (showEvent: Boolean, showHistory: Boolean, primaryCalendar: ActiveCalendarType, transparency: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val layoutDir = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var localShowEvent by remember { mutableStateOf(showEvent) }
    var localShowHistory by remember { mutableStateOf(showHistory) }
    var localPrimaryCalendar by remember { mutableStateOf(primaryCalendar) }
    var localTransparency by remember { mutableFloatStateOf(transparency.toFloat()) }

    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Wîcetan"
        AppLanguage.SORANI -> "ڕێکخستنی ویجت"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "اولویت تقویم (ڕۆژژمێری سەرەکی)"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نمایش رویداد روز (بۆنەی ڕۆژ)"
    }
    val sectionHistory = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana di dîrokê de îro"
        AppLanguage.SORANI -> "نمایش امروز در تاریخ (لە مێژوودا ئەمڕۆ)"
    }
    val sectionTransparency = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Şeffafiya paşxanê"
        AppLanguage.SORANI -> "ترنسپرنتی (شفافیت) پس زمینه"
    }
    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Têkildar Bike"
        AppLanguage.SORANI -> "تۆمارکردن"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bibe"
        AppLanguage.SORANI -> "داخستن"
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
                            localTransparency.roundToInt()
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
    }
    val labelEnable = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Çalakikirina agahdarkirinê"
        AppLanguage.SORANI -> "چالاککردنی ناتیفیکیشن بار"
    }
    val sectionPriority = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Asta Yekem a Salnamyê"
        AppLanguage.SORANI -> "اولویت تقویم (ڕۆژژمێری سەرەکی)"
    }
    val sectionTypes = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana cureyên salnamyê"
        AppLanguage.SORANI -> "نوع تقویم (دیاریکردنی ڕۆژژمێرەکان)"
    }
    val sectionEvent = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Nîşandana bûyera rojê"
        AppLanguage.SORANI -> "نمایش رویداد روز (بۆنەی ڕۆژ)"
    }

    val saveLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Têkildar Bike"
        AppLanguage.SORANI -> "تۆمارکردن"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Betal bibe"
        AppLanguage.SORANI -> "داخستن"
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
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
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
                        text = "Newroz: 21 Adar / 21 ئازار",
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
