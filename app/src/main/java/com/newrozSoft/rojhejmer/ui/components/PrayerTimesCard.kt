package com.newrozSoft.rojhejmer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.NextPrayerInfo
import com.newrozSoft.rojhejmer.data.PrayerAsrMethod
import com.newrozSoft.rojhejmer.data.PrayerCalculationMethod
import com.newrozSoft.rojhejmer.data.PrayerTimes
import com.newrozSoft.rojhejmer.data.PrayerTimesCalculator
import com.newrozSoft.rojhejmer.data.PrayerType
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold
import kotlinx.coroutines.delay
import java.util.Date

@Suppress("UNUSED_PARAMETER")
@Composable
fun PrayerTimesCard(
    lang: AppLanguage,
    prayerTimes: PrayerTimes?,
    cityName: String,
    isUpdatingLocation: Boolean,
    isToday: Boolean = true,
    selectedDateText: String? = null,
    onRefreshLocationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(Date()) }

    // Live update countdown every second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            currentTime = Date()
        }
    }

    val cardTitle = AppLocalization.getPrayerTimesTitle(lang)

    val nextInfo: NextPrayerInfo? = remember(prayerTimes, currentTime) {
        prayerTimes?.let { PrayerTimesCalculator.getNextPrayerInfo(it, currentTime) }
    }

    val cardShape = RoundedCornerShape(22.dp)
    val isLight = MaterialTheme.colorScheme.surface.red > 0.5f
    val creamBgColor = if (isLight) Color(0xFFFFFDF3) else Color(0xFF241E15)

    val goldBorderBrush = Brush.linearGradient(
        colors = listOf(
            KurdishSunGold.copy(alpha = 0.95f),
            Color(0xFFFFD54F),
            KurdishSunGold.copy(alpha = 0.85f)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = cardShape,
                clip = false,
                spotColor = KurdishSunGold.copy(alpha = 0.3f),
                ambientColor = KurdishSunGold.copy(alpha = 0.2f)
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = creamBgColor,
            contentColor = if (isLight) Color(0xFF2B2110) else Color(0xFFFFF8E7)
        ),
        border = BorderStroke(1.5.dp, goldBorderBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            // Top Bar: Icon + Title + Location & Timer (in top-right corner)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        VectorMoonIcon(
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = cardTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "📍 $cityName",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isUpdatingLocation) {
                                Spacer(modifier = Modifier.width(6.dp))
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                IconButton(
                                    onClick = onRefreshLocationClick,
                                    modifier = Modifier.size(24.dp).padding(start = 4.dp)
                                ) {
                                    VectorRefreshIcon(
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Top-Right Corner: Shortened Timer (Prayer Name + Timer Countdown)
                if (isToday && nextInfo != null) {
                    val nextPrayerName = AppLocalization.getPrayerName(nextInfo.nextPrayer, lang)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = nextPrayerName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "⏳ ${nextInfo.formattedRemaining}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else if (!isToday && !selectedDateText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = selectedDateText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "📅",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6 Prayer Times Items Row
            if (prayerTimes != null) {
                val prayerList = listOf(
                    PrayerType.FAJR to prayerTimes.fajr,
                    PrayerType.SUNRISE to prayerTimes.sunrise,
                    PrayerType.DHUHR to prayerTimes.dhuhr,
                    PrayerType.ASR to prayerTimes.asr,
                    PrayerType.MAGHRIB to prayerTimes.maghrib,
                    PrayerType.ISHA to prayerTimes.isha
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    prayerList.forEach { (type, timeStr) ->
                        val isNext = nextInfo?.nextPrayer == type
                        PrayerTimeItem(
                            label = AppLocalization.getPrayerName(type, lang),
                            time = timeStr,
                            isHighlighted = isNext,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                val fromTable = prayerTimes.fromTable
                Text(
                    text = when (lang) {
                        AppLanguage.KURMANJI -> if (fromTable) "Çavkanî: tabloya amade" else "Çavkanî: hesabkirin"
                        AppLanguage.SORANI -> if (fromTable) "سەرچاوە: خشتەی ئامادە" else "سەرچاوە: ژمێریاری"
                        AppLanguage.PERSIAN -> if (fromTable) "منبع: جدول آماده" else "منبع: محاسبه"
                        AppLanguage.TURKISH -> if (fromTable) "Kaynak: hazır tablo" else "Kaynak: hesaplama"
                    },
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PrayerTimeItem(
    label: String,
    time: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.surface.red > 0.5f
    val defaultBg = if (isLight) Color(0xFFFFF7E6).copy(alpha = 0.6f) else Color(0xFF332B1E).copy(alpha = 0.6f)
    val bgColor by animateColorAsState(
        targetValue = if (isHighlighted) KurdishSunGold.copy(alpha = 0.35f) else defaultBg,
        label = "bgColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isHighlighted) KurdishSunGold else KurdishSunGold.copy(alpha = 0.3f),
        label = "borderColor"
    )

    Column(
        modifier = modifier
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isHighlighted) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = time,
            fontSize = 13.sp,
            fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}
