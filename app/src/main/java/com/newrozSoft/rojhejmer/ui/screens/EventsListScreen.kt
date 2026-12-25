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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import com.newrozSoft.rojhejmer.model.EventCategory
import com.newrozSoft.rojhejmer.model.KurdishEvent
import com.newrozSoft.rojhejmer.ui.CalendarUiState
import com.newrozSoft.rojhejmer.ui.components.KurdishSunLogo
import com.newrozSoft.rojhejmer.ui.components.VectorEventsIcon
import com.newrozSoft.rojhejmer.ui.theme.SalnameOnGradient

@Composable
fun EventsListScreen(
    uiState: CalendarUiState,
    modifier: Modifier = Modifier
) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType

    val screenTitle = when (lang) {
        AppLanguage.KURMANJI -> "Bûyer û Cejnên Kurdistanê"
        AppLanguage.SORANI -> "بۆنە و ڕووداوەکانی کوردستان"
        AppLanguage.PERSIAN -> "رویدادها و جشن‌های کردستان"
        AppLanguage.TURKISH -> "Kürdistan Etkinlikleri ve Bayramları"
    }

    val searchPlaceholder = when (lang) {
        AppLanguage.KURMANJI -> "Lêgerîn di bûyeran de..."
        AppLanguage.SORANI -> "گەڕان لە بۆنەکاندا..."
        AppLanguage.PERSIAN -> "جستجو در رویدادها..."
        AppLanguage.TURKISH -> "Etkinliklerde ara..."
    }

    val labelAll = when (lang) {
        AppLanguage.KURMANJI -> "Hemû"
        AppLanguage.SORANI -> "هەموو"
        AppLanguage.PERSIAN -> "همه"
        AppLanguage.TURKISH -> "Hepsi"
    }

    val labelHolidays = when (lang) {
        AppLanguage.KURMANJI -> "Cejn / Pşû"
        AppLanguage.SORANI -> "پشووەکان"
        AppLanguage.PERSIAN -> "تعطیلات رسمی"
        AppLanguage.TURKISH -> "Resmi Tatiller"
    }

    val labelKurdish = when (lang) {
        AppLanguage.KURMANJI -> "Kurdî"
        AppLanguage.SORANI -> "کوردی"
        AppLanguage.PERSIAN -> "کردی"
        AppLanguage.TURKISH -> "Kürtçe"
    }

    val labelHistorical = when (lang) {
        AppLanguage.KURMANJI -> "Dîrokî"
        AppLanguage.SORANI -> "مێژوویی"
        AppLanguage.PERSIAN -> "تاریخی"
        AppLanguage.TURKISH -> "Tarihi"
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<EventCategory?>(null) }
    var onlyHolidaysFilter by remember { mutableStateOf(false) }

    val allEvents = remember { KurdishEventsProvider.events }

    val filteredEvents = remember(allEvents, searchQuery, selectedCategoryFilter, onlyHolidaysFilter, lang) {
        allEvents.filter { event ->
            val title = AppLocalization.toLatinDigits(if (lang.isRtl) event.titleSorani else event.titleKurmanji)
            val desc = AppLocalization.toLatinDigits(if (lang.isRtl) event.descriptionSorani else event.descriptionKurmanji)

            val matchesSearch = searchQuery.isBlank() || title.contains(searchQuery, ignoreCase = true) || desc.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == null || event.category == selectedCategoryFilter
            val matchesHoliday = !onlyHolidaysFilter || event.isHoliday

            matchesSearch && matchesCategory && matchesHoliday
        }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VectorEventsIcon(
                modifier = Modifier.size(26.dp),
                tint = SalnameOnGradient
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = screenTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SalnameOnGradient
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(searchPlaceholder) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryFilter == null && !onlyHolidaysFilter,
                    onClick = {
                        selectedCategoryFilter = null
                        onlyHolidaysFilter = false
                    },
                    label = { Text(labelAll) },
                    shape = RoundedCornerShape(20.dp),
                    colors = chipColors
                )
            }
            item {
                FilterChip(
                    selected = onlyHolidaysFilter,
                    onClick = {
                        onlyHolidaysFilter = !onlyHolidaysFilter
                        selectedCategoryFilter = null
                    },
                    label = { Text(labelHolidays) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.error,
                        selectedLabelColor = Color.White
                    )
                )
            }
            item {
                FilterChip(
                    selected = selectedCategoryFilter == EventCategory.KURDISH,
                    onClick = {
                        selectedCategoryFilter = if (selectedCategoryFilter == EventCategory.KURDISH) null else EventCategory.KURDISH
                        onlyHolidaysFilter = false
                    },
                    label = { Text(labelKurdish) },
                    shape = RoundedCornerShape(20.dp),
                    colors = chipColors
                )
            }
            item {
                FilterChip(
                    selected = selectedCategoryFilter == EventCategory.HISTORICAL,
                    onClick = {
                        selectedCategoryFilter = if (selectedCategoryFilter == EventCategory.HISTORICAL) null else EventCategory.HISTORICAL
                        onlyHolidaysFilter = false
                    },
                    label = { Text(labelHistorical) },
                    shape = RoundedCornerShape(20.dp),
                    colors = chipColors
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Events List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredEvents) { event ->
                EventCard(event = event, uiState = uiState)
            }
        }
    }
}

@Composable
fun EventCard(event: KurdishEvent, uiState: CalendarUiState) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType

    val monthName = AppLocalization.getKurdishMonthName(event.month, lang)
    val formattedDay = AppLocalization.formatNumber(event.day, digits)
    val title = AppLocalization.toLatinDigits(if (lang.isRtl) event.titleSorani else event.titleKurmanji)
    val desc = AppLocalization.toLatinDigits(if (lang.isRtl) event.descriptionSorani else event.descriptionKurmanji)

    val holidayLabel = when (lang) {
        AppLanguage.KURMANJI -> "Bêhnvedan"
        AppLanguage.SORANI -> "پشوو"
        AppLanguage.PERSIAN -> "تعطیل"
        AppLanguage.TURKISH -> "Tatil"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KurdishSunLogo(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$formattedDay $monthName",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (event.isHoliday) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(holidayLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (desc.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
