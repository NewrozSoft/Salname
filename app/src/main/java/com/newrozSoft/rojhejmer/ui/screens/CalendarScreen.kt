package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.FullCalendarDate
import com.newrozSoft.rojhejmer.model.HistoricalEvent
import com.newrozSoft.rojhejmer.model.KurdishEvent
import com.newrozSoft.rojhejmer.model.UserNote
import com.newrozSoft.rojhejmer.ui.CalendarUiState
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.components.KurdishKilimBorder
import com.newrozSoft.rojhejmer.ui.components.KurdishSunLogo
import com.newrozSoft.rojhejmer.ui.components.PrayerTimesCard
import com.newrozSoft.rojhejmer.ui.components.VectorAddIcon
import com.newrozSoft.rojhejmer.ui.components.VectorChevronIcon
import com.newrozSoft.rojhejmer.ui.components.VectorDeleteIcon
import com.newrozSoft.rojhejmer.ui.components.VectorGoToDateIcon
import com.newrozSoft.rojhejmer.ui.components.VectorRefreshIcon
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold
import com.newrozSoft.rojhejmer.ui.theme.LocalSalnameNightMode
import com.newrozSoft.rojhejmer.ui.theme.SalnameDarkSection
import com.newrozSoft.rojhejmer.ui.theme.SalnameLightSection
import com.newrozSoft.rojhejmer.ui.theme.SalnameOnGradient
import kotlin.math.abs

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState,
    modifier: Modifier = Modifier,
    onPrayerSettingsClick: () -> Unit = {},
    onRequestPrayerLocation: () -> Unit = {}
) {
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showGoToDateDialog by remember { mutableStateOf(false) }
    var showHistoricalEventsPage by remember { mutableStateOf(false) }
    val historicalEvents = viewModel.getHistoricalEventsForSelectedDate()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    if (isLandscape) {
        val layoutDir = LocalLayoutDirection.current
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (layoutDir == LayoutDirection.Ltr) {
                CalendarSidePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    CalendarOtherCardsContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        historicalEvents = historicalEvents,
                        onAddNoteClick = { showAddNoteDialog = true },
                        onGoToDateClick = { showGoToDateDialog = true },
                        onPrayerSettingsClick = onPrayerSettingsClick,
                        onRequestPrayerLocation = onRequestPrayerLocation
                    )
                }
                CalendarSidePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    CalendarMonthCardContent(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
            } else {
                CalendarSidePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    CalendarMonthCardContent(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
                CalendarSidePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    CalendarOtherCardsContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        historicalEvents = historicalEvents,
                        onAddNoteClick = { showAddNoteDialog = true },
                        onGoToDateClick = { showGoToDateDialog = true },
                        onPrayerSettingsClick = onPrayerSettingsClick,
                        onRequestPrayerLocation = onRequestPrayerLocation
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            CalendarOtherCardsContent(
                viewModel = viewModel,
                uiState = uiState,
                historicalEvents = historicalEvents,
                onAddNoteClick = { showAddNoteDialog = true },
                onGoToDateClick = { showGoToDateDialog = true },
                onPrayerSettingsClick = onPrayerSettingsClick,
                onRequestPrayerLocation = onRequestPrayerLocation
            )

            Spacer(modifier = Modifier.height(12.dp))

            KurdishKilimBorder(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                height = 8.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            CalendarMonthCardContent(
                viewModel = viewModel,
                uiState = uiState
            )
        }
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            uiState = uiState,
            onDismiss = { showAddNoteDialog = false },
            onConfirm = { title, content ->
                viewModel.addUserNote(title, content)
                showAddNoteDialog = false
            }
        )
    }

    if (showGoToDateDialog) {
        GoToDateDialog(
            uiState = uiState,
            onDismiss = { showGoToDateDialog = false },
            onConfirm = { targetDate ->
                viewModel.goToDate(targetDate)
                showGoToDateDialog = false
            }
        )
    }

    if (showHistoricalEventsPage && historicalEvents.isNotEmpty()) {
        Dialog(
            onDismissRequest = { showHistoricalEventsPage = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            CompositionLocalProvider(
                LocalLayoutDirection provides if (uiState.currentLanguage.isRtl) {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }
            ) {
                HistoricalEventsPage(
                    uiState = uiState,
                    selectedDate = uiState.selectedDate,
                    historicalEvents = historicalEvents,
                    onDismiss = { showHistoricalEventsPage = false }
                )
            }
        }
    }
}

@Composable
private fun CalendarSidePanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        content = content
    )
}

@Composable
private fun CalendarOtherCardsContent(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState,
    historicalEvents: List<HistoricalEvent>,
    onAddNoteClick: () -> Unit,
    onGoToDateClick: () -> Unit,
    onPrayerSettingsClick: () -> Unit,
    onRequestPrayerLocation: () -> Unit
) {
    // Selected Day Multi-Calendar Details Card (date & events) at the top — LIGHT SECTION
    SalnameLightSection(
        themeMode = uiState.themeMode
    ) {
        SelectedDayDetailsCard(
            selectedDate = uiState.selectedDate,
            uiState = uiState,
            events = viewModel.getEventsForSelectedDate(),
            notes = viewModel.getNotesForSelectedDate(),
            onAddNoteClick = onAddNoteClick,
            onGoToDateClick = onGoToDateClick,
            onDeleteNote = { noteId -> viewModel.deleteUserNote(noteId) },
            modifier = Modifier.fillMaxWidth()
        )
    }

    // "Di dîrokê de îro" card placed outside and below the golden card — LIGHT SECTION
    if (uiState.showDiDirokeDeIro && historicalEvents.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        SalnameLightSection(
            themeMode = uiState.themeMode
        ) {
            HistoricalEventsCard(
                uiState = uiState,
                historicalEvents = historicalEvents,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Sunnite Prayer Times Card - placed below "Di dîrokê de îro" card for selected date
    if (uiState.prayerTimesEnabled && uiState.prayerCityName.isNotBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        val isTodaySelected = (uiState.selectedDate.kurdishDate == uiState.todayDate.kurdishDate)
        val selectedDateFormatted = AppLocalization.formatKurdishDate(
            day = uiState.selectedDate.kurdishDate.day,
            month = uiState.selectedDate.kurdishDate.month,
            year = uiState.selectedDate.kurdishDate.year,
            digits = uiState.digitType,
            lang = uiState.currentLanguage,
            showType = false
        )
        PrayerTimesCard(
            lang = uiState.currentLanguage,
            prayerTimes = uiState.prayerTimes,
            cityName = uiState.prayerCityName,
            isUpdatingLocation = uiState.isUpdatingLocation,
            isToday = isTodaySelected,
            selectedDateText = selectedDateFormatted,
            onRefreshLocationClick = onRequestPrayerLocation,
            onSettingsClick = onPrayerSettingsClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CalendarMonthCardContent(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    // Calendar pager section (mode switcher, month header, weekdays & days grid) — DARK SECTION
    SalnameDarkSection(
        themeMode = uiState.themeMode
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Active Calendar Mode Switcher (Kurdish | Persian / Solar | Gregorian)
                Box(modifier = Modifier.weight(1f)) {
                    CalendarModeSelector(
                        activeCalendar = uiState.activeCalendar,
                        lang = uiState.currentLanguage,
                        onCalendarSelected = { calendarType ->
                            viewModel.setActiveCalendar(calendarType)
                        }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Go to today button at the corner of the calendar pager
                FilledIconButton(
                    onClick = { viewModel.goToToday() },
                    modifier = Modifier
                        .size(34.dp)
                        .semantics {
                            contentDescription = AppLocalization.getTodayLabel(uiState.currentLanguage)
                        },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    VectorRefreshIcon(
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Luxury Animated Month & Year Header
            MonthHeader(
                year = uiState.displayedYear,
                month = uiState.displayedMonth,
                uiState = uiState,
                onPreviousMonth = { viewModel.previousMonth() },
                onNextMonth = { viewModel.nextMonth() },
                onPreviousYear = { viewModel.previousYear() },
                onNextYear = { viewModel.nextYear() }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Weekday Names Row
            WeekdayHeader(uiState = uiState)

            Spacer(modifier = Modifier.height(6.dp))

            // Swipeable & Animated Month Days Grid
            SwipeableMonthGrid(
                uiState = uiState,
                onMonthSelected = { year, month -> viewModel.setDisplayedMonth(year, month) },
                onDayClick = { fullDate -> viewModel.selectDate(fullDate) }
            )
        }
    }
}

@Composable
fun CalendarModeSelector(
    activeCalendar: ActiveCalendarType,
    lang: AppLanguage,
    onCalendarSelected: (ActiveCalendarType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActiveCalendarType.entries.forEach { calType ->
            val isSelected = activeCalendar == calType
            val label = AppLocalization.getCalendarName(calType, lang)

            FilterChip(
                selected = isSelected,
                onClick = { onCalendarSelected(calType) },
                label = {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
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
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MonthHeader(
    year: Int,
    month: Int,
    uiState: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit
) {
    val lang = uiState.currentLanguage
    val monthName = AppLocalization.getMonthName(month, lang, uiState.activeCalendar)
    val formattedYear = AppLocalization.formatNumber(year, uiState.digitType)

    val isLeapYear = when (uiState.activeCalendar) {
        ActiveCalendarType.KURDISH -> KurdishCalendarHelper.isJalaliLeapYear(year - KurdishCalendarHelper.KURDISH_JALALI_OFFSET)
        ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.isJalaliLeapYear(year)
        ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.isGregorianLeapYear(year)
    }

    val labelLeap = AppLocalization.getLeapYearLabel(lang)
    val isRtl = lang.isRtl
    val prevMonthIcon = if (isRtl) "▶" else "◀"
    val nextMonthIcon = if (isRtl) "◀" else "▶"

    val isNightMode = LocalSalnameNightMode.current || uiState.isDarkTheme
    val headerBgColor = if (isNightMode) Color(0xFF154026) else MaterialTheme.colorScheme.primaryContainer
    val headerContentColor = if (isNightMode) SalnameOnGradient else MaterialTheme.colorScheme.onPrimaryContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = headerBgColor,
            contentColor = headerContentColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledIconButton(
                    onClick = onPreviousYear,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = headerContentColor.copy(alpha = 0.15f),
                        contentColor = headerContentColor
                    )
                ) {
                    Text(text = "«", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                FilledIconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = headerContentColor.copy(alpha = 0.20f),
                        contentColor = headerContentColor
                    )
                ) {
                    Text(text = prevMonthIcon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$monthName $formattedYear",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = headerContentColor
                )

                if (isLeapYear) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isNightMode) KurdishSunGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "★ $labelLeap",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNightMode) KurdishSunGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledIconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = headerContentColor.copy(alpha = 0.20f),
                        contentColor = headerContentColor
                    )
                ) {
                    Text(text = nextMonthIcon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                FilledIconButton(
                    onClick = onNextYear,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = headerContentColor.copy(alpha = 0.15f),
                        contentColor = headerContentColor
                    )
                ) {
                    Text(text = "»", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WeekdayHeader(uiState: CalendarUiState) {
    val lang = uiState.currentLanguage
    val days = AppLocalization.getShortDaysOfWeek(lang)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for (col in 0 until 7) {
            val dayOfWeekIndex = (uiState.firstDayOfWeek + col) % 7
            val dayName = days[dayOfWeekIndex]
            val isWeekend = uiState.weekendDays.contains(dayOfWeekIndex)

            Text(
                text = dayName,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isWeekend) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SwipeableMonthGrid(
    uiState: CalendarUiState,
    onMonthSelected: (Int, Int) -> Unit,
    onDayClick: (FullCalendarDate) -> Unit
) {
    val activeCalendar = uiState.activeCalendar
    val today = uiState.todayDate
    val todayYear = when (activeCalendar) {
        ActiveCalendarType.KURDISH -> today.kurdishDate.year
        ActiveCalendarType.PERSIAN -> today.persianDate.year
        ActiveCalendarType.GREGORIAN -> today.gregorianDate.year
    }
    val todayMonth = when (activeCalendar) {
        ActiveCalendarType.KURDISH -> today.kurdishDate.month
        ActiveCalendarType.PERSIAN -> today.persianDate.month
        ActiveCalendarType.GREGORIAN -> today.gregorianDate.month
    }
    val todayMonthIndex = todayYear * 12 + (todayMonth - 1)

    val pageCount = 2400 // ±100 years around today
    val centerPage = pageCount / 2

    fun pageForMonth(year: Int, month: Int): Int {
        val targetIndex = year * 12 + (month - 1)
        return (centerPage + targetIndex - todayMonthIndex).coerceIn(0, pageCount - 1)
    }

    fun monthForPage(page: Int): Pair<Int, Int> {
        val monthIndex = todayMonthIndex + (page - centerPage)
        val year = Math.floorDiv(monthIndex, 12)
        val month = Math.floorMod(monthIndex, 12) + 1
        return year to month
    }

    val targetPage = pageForMonth(uiState.displayedYear, uiState.displayedMonth)

    // Recreate the pager state when the active calendar changes so the
    // displayed month stays aligned with the selected calendar.
    val pagerState = key(activeCalendar) {
        rememberPagerState(initialPage = targetPage, pageCount = { pageCount })
    }

    val currentOnMonthSelected by rememberUpdatedState(onMonthSelected)

    // Keep the pager in sync when month/year changes from buttons or "go to date".
    LaunchedEffect(pagerState, targetPage) {
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(
                page = targetPage,
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = 1800f
                )
            )
        }
    }

    // Reflect the settled page back into the ViewModel.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val (year, month) = monthForPage(page)
            currentOnMonthSelected(year, month)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            pagerSnapDistance = PagerSnapDistance.atMost(1),
            snapAnimationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = 2000f
            )
        )
    ) { page ->
        val (year, month) = monthForPage(page)
        MonthGrid(
            activeCalendar = activeCalendar,
            displayedYear = year,
            displayedMonth = month,
            todayDate = today,
            selectedDate = uiState.selectedDate,
            uiState = uiState,
            userNotes = uiState.userNotes,
            onDayClick = onDayClick,
            modifier = Modifier.graphicsLayer {
                val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = abs(offset).coerceIn(0f, 1f)
                alpha = 1f - absOffset * 0.15f
                val scale = 1f - absOffset * 0.02f
                scaleX = scale
                scaleY = scale
            }
        )
    }
}

private data class MonthGridCellData(
    val dayNumber: Int,
    val fullDate: FullCalendarDate,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isWeekend: Boolean,
    val hasEvents: Boolean,
    val hasNotes: Boolean
)

@Composable
fun MonthGrid(
    activeCalendar: ActiveCalendarType,
    displayedYear: Int,
    displayedMonth: Int,
    todayDate: FullCalendarDate,
    selectedDate: FullCalendarDate,
    uiState: CalendarUiState,
    userNotes: List<UserNote>,
    onDayClick: (FullCalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val (rows, cellsData) = remember(
        activeCalendar, displayedYear, displayedMonth,
        todayDate.jdn, selectedDate.jdn, userNotes,
        uiState.firstDayOfWeek, uiState.weekendDays, uiState.hijriOffsetDays
    ) {
        val firstDayOfMonthFullDate = when (activeCalendar) {
            ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(displayedYear, displayedMonth, 1)
            ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(displayedYear, displayedMonth, 1)
            ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(displayedYear, displayedMonth, 1)
        }

        val startDayOfWeekOffset = (firstDayOfMonthFullDate.dayOfWeek - uiState.firstDayOfWeek + 7) % 7
        val totalDaysInMonth = when (activeCalendar) {
            ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getKurdishMonthDays(displayedYear, displayedMonth)
            ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getJalaliMonthDays(displayedYear, displayedMonth)
            ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getGregorianMonthDays(displayedYear, displayedMonth)
        }

        val totalCells = startDayOfWeekOffset + totalDaysInMonth
        val numRows = (totalCells + 6) / 7
        val list = ArrayList<MonthGridCellData?>(numRows * 7)

        for (cellIndex in 0 until (numRows * 7)) {
            val dayNum = cellIndex - startDayOfWeekOffset + 1
            if (dayNum in 1..totalDaysInMonth) {
                val fullDate = when (activeCalendar) {
                    ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(displayedYear, displayedMonth, dayNum)
                    ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(displayedYear, displayedMonth, dayNum)
                    ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(displayedYear, displayedMonth, dayNum)
                }

                val isToday = (fullDate.jdn == todayDate.jdn)
                val isSelected = (fullDate.jdn == selectedDate.jdn)
                val isWeekend = uiState.weekendDays.contains(fullDate.dayOfWeek)
                val hasEvents = KurdishEventsProvider.getEventsForDay(
                    fullDate.kurdishDate.month,
                    fullDate.kurdishDate.day,
                    fullDate.hijriDate.month,
                    fullDate.hijriDate.day
                ).isNotEmpty()
                val hasNotes = userNotes.any {
                    it.kurdishYear == fullDate.kurdishDate.year &&
                            it.kurdishMonth == fullDate.kurdishDate.month &&
                            it.kurdishDay == fullDate.kurdishDate.day
                }
                list.add(MonthGridCellData(dayNum, fullDate, isToday, isSelected, isWeekend, hasEvents, hasNotes))
            } else {
                list.add(null)
            }
        }
        numRows to list
    }

    Column(modifier = modifier.fillMaxWidth()) {
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val cellIndex = r * 7 + c
                    val cellData = cellsData.getOrNull(cellIndex)

                    if (cellData != null) {
                        DayCell(
                            dayNumber = cellData.dayNumber,
                            isToday = cellData.isToday,
                            isSelected = cellData.isSelected,
                            isWeekend = cellData.isWeekend,
                            hasEvents = cellData.hasEvents,
                            hasNotes = cellData.hasNotes,
                            uiState = uiState,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp),
                            onClick = { onDayClick(cellData.fullDate) }
                        )
                    } else {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    dayNumber: Int,
    isToday: Boolean,
    isSelected: Boolean,
    isWeekend: Boolean = false,
    hasEvents: Boolean,
    hasNotes: Boolean,
    uiState: CalendarUiState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }

    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isWeekend -> Color(0xFFE53935)
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val borderWidth = when {
        isSelected -> 0.dp
        isToday -> 2.dp
        else -> 1.dp
    }

    val borderColor = when {
        isSelected -> Color.Transparent
        isToday -> MaterialTheme.colorScheme.primary
        isWeekend -> Color(0xFFE53935).copy(alpha = 0.40f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    val formattedDay = AppLocalization.formatNumber(dayNumber, uiState.digitType)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = formattedDay,
                fontSize = 15.sp,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )

            if (hasEvents || hasNotes) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (hasEvents) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error)
                        )
                    }
                    if (hasEvents && hasNotes) Spacer(modifier = Modifier.width(3.dp))
                    if (hasNotes) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedDayDetailsCard(
    selectedDate: FullCalendarDate,
    uiState: CalendarUiState,
    events: List<KurdishEvent>,
    notes: List<UserNote>,
    onAddNoteClick: () -> Unit,
    onGoToDateClick: () -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType
    val kDate = selectedDate.kurdishDate
    val pDate = selectedDate.persianDate
    val gDate = selectedDate.gregorianDate
    val hDate = selectedDate.hijriDate
    val dowName = AppLocalization.getDayOfWeekName(selectedDate.dayOfWeek, lang)

    val kFormatted = AppLocalization.formatKurdishDate(kDate.day, kDate.month, kDate.year, digits, lang)
    val pFormatted = AppLocalization.formatPersianDate(pDate.day, pDate.month, pDate.year, digits, lang)
    val gFormatted = "🌐 " + AppLocalization.formatGregorianDate(gDate.day, gDate.month, gDate.year, digits, lang)
    val hFormatted = "🌙 " + AppLocalization.formatHijriDate(hDate.day, hDate.month, hDate.year, digits, lang)

    val labelEvents = AppLocalization.getEventsLabel(lang)
    val labelNotes = AppLocalization.getNotesLabel(lang)

    val cardShape = RoundedCornerShape(26.dp)
    val themePrimary = MaterialTheme.colorScheme.primary
    val themeSecondary = MaterialTheme.colorScheme.secondary
    val themeOnSurface = MaterialTheme.colorScheme.onSurface
    val themeOnSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val themePrimaryContainer = MaterialTheme.colorScheme.primaryContainer
    val themeOnPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val themeOutline = MaterialTheme.colorScheme.outline

    val cardBorderBrush = remember(themePrimary, themeSecondary) {
        Brush.linearGradient(
            colors = listOf(
                themePrimary.copy(alpha = 0.9f),
                themeSecondary.copy(alpha = 0.8f),
                themePrimary.copy(alpha = 0.7f)
            )
        )
    }

    Card(
        modifier = modifier.shadow(
            elevation = 4.dp,
            shape = cardShape,
            clip = false,
            ambientColor = themePrimary.copy(alpha = 0.20f),
            spotColor = themePrimary.copy(alpha = 0.20f)
        ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, cardBorderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KurdishSunLogo(
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dowName,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        color = themePrimary,
                        style = TextStyle(
                            shadow = Shadow(
                                color = themePrimary.copy(alpha = 0.4f),
                                offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                blurRadius = 8f
                            )
                        )
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onGoToDateClick,
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = "Go to date" },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = themePrimaryContainer,
                            contentColor = themeOnPrimaryContainer
                        )
                    ) {
                        VectorGoToDateIcon(modifier = Modifier.size(22.dp), tint = themeOnPrimaryContainer)
                    }
                    FilledTonalIconButton(
                        onClick = onAddNoteClick,
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = themePrimaryContainer,
                            contentColor = themeOnPrimaryContainer
                        )
                    ) {
                        VectorAddIcon(modifier = Modifier.size(22.dp), tint = themeOnPrimaryContainer)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-Calendar Representations Summary with subtle seasonal frame
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, themeOutline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KurdishSunLogo(modifier = Modifier.size(15.4.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = kFormatted,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif,
                            color = themeOnSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = gFormatted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = themeOnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hFormatted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = themeOnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = "Shamsi",
                            modifier = Modifier.size(16.dp),
                            tint = themeOnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pFormatted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Serif,
                            color = themeOnSurfaceVariant
                        )
                    }
                }
            }

            // Section 1: Cejn û Bûyer (Kurdish Holidays & Events)
            if (events.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = themePrimary.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = labelEvents,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = themePrimary
                    )
                }

                events.forEach { event ->
                    val title = AppLocalization.toLatinDigits(if (lang.isRtl) event.titleSorani else event.titleKurmanji)
                    val desc = AppLocalization.toLatinDigits(if (lang.isRtl) event.descriptionSorani else event.descriptionKurmanji)
                    Column(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
                        Text(
                            text = "• $title",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = themeOnSurface
                        )
                        if (desc.isNotEmpty()) {
                            Text(
                                text = desc,
                                fontSize = 13.sp,
                                color = themeOnSurfaceVariant,
                                modifier = Modifier.padding(start = 12.dp, top = 3.dp)
                            )
                        }
                    }
                }
            }

            // Section 3: User Notes
            if (notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = themePrimary.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "★ $labelNotes",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = themePrimary
                )

                notes.forEach { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = themeOnSurface
                            )
                            if (note.content.isNotEmpty()) {
                                Text(
                                    text = note.content,
                                    fontSize = 13.sp,
                                    color = themeOnSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteNote(note.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            VectorDeleteIcon(tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoricalEventsCard(
    uiState: CalendarUiState,
    historicalEvents: List<HistoricalEvent>,
    modifier: Modifier = Modifier
) {
    val lang = uiState.currentLanguage
    val selectedJdn = uiState.selectedDate.jdn
    var isHistoricalExpanded by remember(selectedJdn) { mutableStateOf(false) }

    val labelHistorical = AppLocalization.getHistoricalLabel(lang)
    val themePrimary = MaterialTheme.colorScheme.primary
    val themeSurface = MaterialTheme.colorScheme.surface
    val themeOnSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val themePrimaryContainer = MaterialTheme.colorScheme.primaryContainer
    val themeOnPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    val groupedEvents = historicalEvents.groupBy {
        it.getCategoryName(lang)
    }

    val isRtl = lang.isRtl
    val layoutDir = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val textAlign = if (isRtl) TextAlign.Right else TextAlign.Left
    val textDir = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr

    Surface(
        modifier = modifier.shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = themeSurface,
        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📜 $labelHistorical",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = themePrimary,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = { isHistoricalExpanded = !isHistoricalExpanded },
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = themePrimaryContainer,
                        contentColor = themeOnPrimaryContainer
                    )
                ) {
                    VectorChevronIcon(
                        modifier = Modifier.size(16.dp),
                        tint = themeOnPrimaryContainer,
                        pointDown = !isHistoricalExpanded,
                        pointUp = isHistoricalExpanded
                    )
                }
            }

            // Collapsed: small preview. Expanded: full list shown in place.
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                if (!isHistoricalExpanded) {
                    var remainingPreview = 2
                    groupedEvents.forEach { (categoryName, categoryEvents) ->
                        if (remainingPreview > 0) {
                            Text(
                                text = "▫ $categoryName:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = themePrimary,
                                textAlign = textAlign,
                                style = TextStyle(textDirection = textDir),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, top = 8.dp)
                            )

                            categoryEvents.take(remainingPreview).forEach { hEvent ->
                                remainingPreview--
                                val rawText = if (isRtl) hEvent.textSorani else hEvent.textKurmanji
                                val hText = AppLocalization.formatNumber(rawText, uiState.digitType)
                                Text(
                                    text = "• $hText",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = themeOnSurfaceVariant,
                                    textAlign = textAlign,
                                    style = TextStyle(textDirection = textDir),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    groupedEvents.forEach { (categoryName, categoryEvents) ->
                        Text(
                            text = "▫ $categoryName:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = themePrimary,
                            textAlign = textAlign,
                            style = TextStyle(textDirection = textDir),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 10.dp)
                        )

                        categoryEvents.forEach { hEvent ->
                            val rawText = if (isRtl) hEvent.textSorani else hEvent.textKurmanji
                            val hText = AppLocalization.formatNumber(rawText, uiState.digitType)
                            Text(
                                text = "• $hText",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = themeOnSurfaceVariant,
                                textAlign = textAlign,
                                style = TextStyle(textDirection = textDir),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, top = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoricalEventsPage(
    uiState: CalendarUiState,
    selectedDate: FullCalendarDate,
    historicalEvents: List<HistoricalEvent>,
    onDismiss: () -> Unit
) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType
    val labelHistorical = AppLocalization.getHistoricalLabel(lang)
    val backLabel = when (lang) {
        AppLanguage.KURMANJI -> "Vegere"
        AppLanguage.SORANI -> "گەڕانەوە"
        AppLanguage.PERSIAN -> "بازگشت"
        AppLanguage.TURKISH -> "Geri"
    }

    val kDate = selectedDate.kurdishDate
    val gDate = selectedDate.gregorianDate
    val kDateText = AppLocalization.formatKurdishDate(kDate.day, kDate.month, kDate.year, digits, lang, showType = false)
    val gDateText = AppLocalization.formatGregorianDate(gDate.day, gDate.month, gDate.year, digits, lang, showType = false)

    val groupedEvents = historicalEvents.groupBy {
        it.getCategoryName(lang)
    }

    val isRtl = lang.isRtl
    val layoutDir = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val textAlign = if (isRtl) TextAlign.Right else TextAlign.Left
    val textDir = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .semantics { contentDescription = backLabel }
                ) {
                    VectorChevronIcon(
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                        pointLeft = !lang.isRtl
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📜 $labelHistorical",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$kDateText  •  🌐 $gDateText",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            KurdishKilimBorder(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                height = 8.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(groupedEvents.entries.toList(), key = { it.key }) { (categoryName, categoryEvents) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = categoryName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = textAlign,
                                    style = TextStyle(textDirection = textDir),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                categoryEvents.forEach { hEvent ->
                                    val rawText = if (isRtl) hEvent.textSorani else hEvent.textKurmanji
                                    val hText = AppLocalization.formatNumber(rawText, uiState.digitType)
                                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Text(
                                            text = "•",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                        Text(
                                            text = hText,
                                            fontSize = 14.sp,
                                            lineHeight = 21.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = textAlign,
                                            style = TextStyle(textDirection = textDir),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun extractDateFields(
    date: FullCalendarDate,
    calendar: ActiveCalendarType
): Triple<Int, Int, Int> = when (calendar) {
    ActiveCalendarType.KURDISH -> Triple(date.kurdishDate.year, date.kurdishDate.month, date.kurdishDate.day)
    ActiveCalendarType.PERSIAN -> Triple(date.persianDate.year, date.persianDate.month, date.persianDate.day)
    ActiveCalendarType.GREGORIAN -> Triple(date.gregorianDate.year, date.gregorianDate.month, date.gregorianDate.day)
}

private fun parseInputDate(
    calendar: ActiveCalendarType,
    yearText: String,
    monthText: String,
    dayText: String
): FullCalendarDate? {
    val year = yearText.toIntOrNull() ?: return null
    val month = monthText.toIntOrNull() ?: return null
    val day = dayText.toIntOrNull() ?: return null
    if (year <= 0 || month !in 1..12) return null

    val maxDays = when (calendar) {
        ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getKurdishMonthDays(year, month)
        ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getJalaliMonthDays(year, month)
        ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getGregorianMonthDays(year, month)
    }
    if (day !in 1..maxDays) return null

    return when (calendar) {
        ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(year, month, day)
        ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(year, month, day)
        ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(year, month, day)
    }
}

@Composable
fun GoToDateDialog(
    uiState: CalendarUiState,
    onDismiss: () -> Unit,
    onConfirm: (FullCalendarDate) -> Unit
) {
    val lang = uiState.currentLanguage
    val digits = uiState.digitType

    val titleText = when (lang) {
        AppLanguage.KURMANJI -> "Biçe Dîrokê"
        AppLanguage.SORANI -> "چوون بۆ بەروار"
        AppLanguage.PERSIAN -> "رفتن به تاریخ"
        AppLanguage.TURKISH -> "Tarihe Git"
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
    val goText = when (lang) {
        AppLanguage.KURMANJI -> "Biçe"
        AppLanguage.SORANI -> "بڕۆ"
        AppLanguage.PERSIAN -> "برو"
        AppLanguage.TURKISH -> "Git"
    }
    val cancelText = when (lang) {
        AppLanguage.KURMANJI -> "Betal"
        AppLanguage.SORANI -> "پاشگەزبوونەوە"
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.TURKISH -> "İptal"
    }

    var inputCalendar by remember { mutableStateOf(uiState.activeCalendar) }
    val initialFields = remember(uiState.selectedDate, uiState.activeCalendar) {
        extractDateFields(uiState.selectedDate, uiState.activeCalendar)
    }
    var yearText by remember { mutableStateOf(initialFields.first.toString()) }
    var monthText by remember { mutableStateOf(initialFields.second.toString()) }
    var dayText by remember { mutableStateOf(initialFields.third.toString()) }

    val sanitize: (String) -> String = { raw ->
        AppLocalization.toLatinDigits(raw).filter { it.isDigit() }.take(6)
    }

    val targetDate = parseInputDate(inputCalendar, yearText, monthText, dayText)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = titleText) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActiveCalendarType.entries.forEach { calType ->
                        val isSelected = inputCalendar == calType
                        val label = AppLocalization.getCalendarName(calType, lang)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (calType != inputCalendar) {
                                    val current = parseInputDate(inputCalendar, yearText, monthText, dayText)
                                        ?: uiState.selectedDate
                                    val fields = extractDateFields(current, calType)
                                    yearText = fields.first.toString()
                                    monthText = fields.second.toString()
                                    dayText = fields.third.toString()
                                    inputCalendar = calType
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            leadingIcon = {
                                when (calType) {
                                    ActiveCalendarType.KURDISH -> KurdishSunLogo(modifier = Modifier.size(14.dp))
                                    ActiveCalendarType.PERSIAN -> Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = "Shamsi",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    ActiveCalendarType.GREGORIAN -> Text("🌐", fontSize = 12.sp)
                                }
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = sanitize(it) },
                        label = { Text(yearLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = sanitize(it) },
                        label = { Text(monthLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = sanitize(it) },
                        label = { Text(dayLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (targetDate != null) {
                    val kDate = targetDate.kurdishDate
                    val gDate = targetDate.gregorianDate
                    val kFormatted = AppLocalization.formatKurdishDate(kDate.day, kDate.month, kDate.year, digits, lang)
                    val gFormatted = AppLocalization.formatGregorianDate(gDate.day, gDate.month, gDate.year, digits, lang)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = kFormatted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = gFormatted,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { targetDate?.let(onConfirm) },
                enabled = targetDate != null
            ) {
                Text(goText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}

@Composable
fun AddNoteDialog(
    uiState: CalendarUiState,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val isRtl = uiState.currentLanguage.isRtl
    val titleLabel = if (isRtl) "سەردێڕی تێبینی / عنوان یادداشت" else "Serdêra Têbînî / Note Title"
    val contentLabel = if (isRtl) "ناوۆکی تێبینی / متن یادداشت" else "Naveroka Têbînî / Note Content"
    val cancelText = if (isRtl) "پاشگەزبوونەوە" else "Pashgezbun"
    val saveText = if (isRtl) "پاشەکەوتکردن" else "Tomarkirin"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = titleLabel) },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(titleLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(contentLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, content)
                    }
                }
            ) {
                Text(saveText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}
