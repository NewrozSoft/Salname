package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.ui.components.KurdishSunLogo

@Composable
fun LanguageOnboardingScreen(
    onLanguageSelected: (AppLanguage) -> Unit
) {
    var selectedLang by remember { mutableStateOf(AppLanguage.SORANI) }

    val welcomeTitle = when (selectedLang) {
        AppLanguage.KURMANJI -> "Bi xêr hatî Salnameya Kurdî"
        AppLanguage.SORANI -> "بەخێر بێیت بۆ ساڵنامەی کوردی"
        AppLanguage.PERSIAN -> "به سالنامه کردی خوش آمدید"
        AppLanguage.TURKISH -> "Kürtçe Takvime Hoş Geldiniz"
    }

    val welcomeSubtitle = when (selectedLang) {
        AppLanguage.KURMANJI -> "Ji bo berdewamkirinê zimanê xwe hilbijêrin"
        AppLanguage.SORANI -> "تکایە زمانەکەت هەڵبژێرە بۆ بەردەوامبوون"
        AppLanguage.PERSIAN -> "لطفاً برای ادامه زبان خود را انتخاب کنید"
        AppLanguage.TURKISH -> "Devam etmek için dilinizi seçin"
    }

    val continueButtonText = when (selectedLang) {
        AppLanguage.KURMANJI -> "Berdewam bike ➔"
        AppLanguage.SORANI -> "◄ بەردەوامبە"
        AppLanguage.PERSIAN -> "◄ ادامه"
        AppLanguage.TURKISH -> "Devam et ➔"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Kurdish Sun Header Symbol
            KurdishSunLogo(
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = welcomeTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = welcomeSubtitle,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Language Cards
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppLanguage.entries.forEach { language ->
                    val isSelected = selectedLang == language
                    LanguageOptionCard(
                        language = language,
                        isSelected = isSelected,
                        onClick = { selectedLang = language }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = { onLanguageSelected(selectedLang) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = continueButtonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun LanguageOptionCard(
    language: AppLanguage,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val flagSymbol = when (language) {
        AppLanguage.KURMANJI -> "☀️"
        AppLanguage.SORANI -> "☀️"
        AppLanguage.PERSIAN -> "☀️"
        AppLanguage.TURKISH -> "☀️"
    }

    val subtitle = when (language) {
        AppLanguage.KURMANJI -> "Kurdî - Kurmancî (Latînî)"
        AppLanguage.SORANI -> "کوردی - سۆرانی (ئارامی)"
        AppLanguage.PERSIAN -> "فارسی"
        AppLanguage.TURKISH -> "Türkçe"
    }

    val cardBg = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = flagSymbol,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = language.nativeName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
