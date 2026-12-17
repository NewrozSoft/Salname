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
import androidx.compose.material3.Text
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
    }

    val yearLabel = when (lang) {
        AppLanguage.KURMANJI -> "Sal"
        AppLanguage.SORANI -> "ساڵ"
    }

    val monthLabel = when (lang) {
        AppLanguage.KURMANJI -> "Meh"
        AppLanguage.SORANI -> "مانگ"
    }

    val dayLabel = when (lang) {
        AppLanguage.KURMANJI -> "Roj"
        AppLanguage.SORANI -> "ڕۆژ"
    }

    val convertBtnText = when (lang) {
        AppLanguage.KURMANJI -> "Biguhêre"
        AppLanguage.SORANI -> "گۆڕینی بەروار"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VectorConverterIcon(
                modifier = Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = screenTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Type FilterChips (Kurdish | Persian | Gregorian)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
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
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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

            val kMonthName = AppLocalization.getKurdishMonthName(kDate.month, lang)
            val pMonthName = AppLocalization.getPersianMonthName(pDate.month, lang)
            val gMonthName = AppLocalization.getGregorianMonthName(gDate.month, lang)
            val hMonthName = AppLocalization.getHijriMonthName(hDate.month, lang)

            val kLabel = AppLocalization.getCalendarName(ActiveCalendarType.KURDISH, lang)
            val pLabel = AppLocalization.getCalendarName(ActiveCalendarType.PERSIAN, lang)
            val gLabel = AppLocalization.getCalendarName(ActiveCalendarType.GREGORIAN, lang)

            val hLabel = when (lang) {
                AppLanguage.KURMANJI -> "Kûçî"
                AppLanguage.SORANI -> "کۆچی"
            }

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
                            modifier = Modifier.size(26.dp),
                            sunColor = MaterialTheme.colorScheme.primary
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

                    Text(
                        text = "☀️ $kLabel: ${AppLocalization.formatNumber(kDate.day, digits)} $kMonthName ${AppLocalization.formatNumber(kDate.year, digits)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🇮🇷 $pLabel: ${AppLocalization.formatNumber(pDate.day, digits)} $pMonthName ${AppLocalization.formatNumber(pDate.year, digits)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.95f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🌐 $gLabel: ${AppLocalization.formatNumber(gDate.day, digits)} $gMonthName ${AppLocalization.formatNumber(gDate.year, digits)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🌙 $hLabel: ${AppLocalization.formatNumber(hDate.day, digits)} $hMonthName ${AppLocalization.formatNumber(hDate.year, digits)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}
