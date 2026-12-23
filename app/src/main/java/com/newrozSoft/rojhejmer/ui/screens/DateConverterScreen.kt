package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.ui.CalendarUiState
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.components.KurdishSunLogo
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.theme.SalnameOnGradient

@Composable
fun DateConverterScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState,
    modifier: Modifier = Modifier
) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType

    val screenTitle = AppLocalization.getTabConverter(lang)
    val convertFromLabel = when (lang) {
        AppLanguage.KURMANJI -> "Cûreya Têketinê:"
        AppLanguage.SORANI -> "جۆری تێکردن:"
        AppLanguage.PERSIAN -> "نوع ورودی:"
        AppLanguage.TURKISH -> "Giriş Türü:"
    }

    val yearLabel = when (lang) {
        AppLanguage.KURMANJI -> "Sal"
        AppLanguage.SORANI -> "ساڵ"
        AppLanguage.PERSIAN -> "سال"
        AppLanguage.TURKISH -> "Yıl"
    }

    val monthLabel = when (lang) {
        AppLanguage.KURMANJI -> "Meh"
        AppLanguage.SORANI -> "مانگ"
        AppLanguage.PERSIAN -> "ماه"
        AppLanguage.TURKISH -> "Ay"
    }

    val dayLabel = when (lang) {
        AppLanguage.KURMANJI -> "Roj"
        AppLanguage.SORANI -> "ڕۆژ"
        AppLanguage.PERSIAN -> "روز"
        AppLanguage.TURKISH -> "Gün"
    }

    val convertBtnText = when (lang) {
        AppLanguage.KURMANJI -> "Biguhêre"
        AppLanguage.SORANI -> "گۆڕینی بەروار"
        AppLanguage.PERSIAN -> "تبدیل تاریخ"
        AppLanguage.TURKISH -> "Tarihi Dönüştür"
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VectorConverterIcon(
                modifier = Modifier.size(26.dp),
                tint = SalnameOnGradient
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = screenTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SalnameOnGradient
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Type FilterChips (Kurdish | Persian | Gregorian)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = convertFromLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActiveCalendarType.entries.forEach { calType ->
                        val isSelected = uiState.converterInputCalendar == calType
                        val label = AppLocalization.getCalendarName(calType, lang)

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.updateConverterInput(
                                    uiState.converterInputYear,
                                    uiState.converterInputMonth,
                                    uiState.converterInputDay,
                                    inputCalendar = calType
                                )
                            },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            leadingIcon = {
                                when (calType) {
                                    ActiveCalendarType.KURDISH -> KurdishSunLogo(modifier = Modifier.size(16.dp))
                                    ActiveCalendarType.PERSIAN -> Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = "Shamsi",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    ActiveCalendarType.GREGORIAN -> Text("🌐", fontSize = 13.sp)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Fields (Year, Month, Day)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = uiState.converterInputYear,
                onValueChange = {
                    viewModel.updateConverterInput(it, uiState.converterInputMonth, uiState.converterInputDay, uiState.converterInputCalendar)
                },
                label = { Text(yearLabel) },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.5f)
            )
            OutlinedTextField(
                value = uiState.converterInputMonth,
                onValueChange = {
                    viewModel.updateConverterInput(uiState.converterInputYear, it, uiState.converterInputDay, uiState.converterInputCalendar)
                },
                label = { Text(monthLabel) },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.converterInputDay,
                onValueChange = {
                    viewModel.updateConverterInput(uiState.converterInputYear, uiState.converterInputMonth, it, uiState.converterInputCalendar)
                },
                label = { Text(dayLabel) },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.performConversion() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            VectorConverterIcon(tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = convertBtnText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Conversion Result Card
        uiState.converterResultDate?.let { result ->
            val kDate = result.kurdishDate
            val pDate = result.persianDate
            val gDate = result.gregorianDate
            val hDate = result.hijriDate
            val dowName = AppLocalization.getDayOfWeekName(result.dayOfWeek, lang)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KurdishSunLogo(
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = dowName,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KurdishSunLogo(modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppLocalization.formatKurdishDate(kDate.day, kDate.month, kDate.year, digits, lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "☀️ " + AppLocalization.formatPersianDate(pDate.day, pDate.month, pDate.year, digits, lang),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.95f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🌐 " + AppLocalization.formatGregorianDate(gDate.day, gDate.month, gDate.year, digits, lang),
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🌙 " + AppLocalization.formatHijriDate(hDate.day, hDate.month, hDate.year, digits, lang),
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}
