package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage

@Composable
fun LanguageSettingsDialog(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val title = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Rêkxistina Ziman"
        AppLanguage.SORANI -> "ڕێکخستنی زمان"
    }
    val closeLabel = when (currentLanguage) {
        AppLanguage.KURMANJI -> "Girtin"
        AppLanguage.SORANI -> "داخستن"
    }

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

@Composable
fun ThemeSettingsDialog(
    currentLanguage: AppLanguage,
    isDarkTheme: Boolean,
    onThemeSelected: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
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
fun AboutKurdishCalendarDialog(
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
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
