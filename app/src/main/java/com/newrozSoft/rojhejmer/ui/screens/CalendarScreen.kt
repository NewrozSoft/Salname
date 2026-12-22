package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
import com.newrozSoft.rojhejmer.ui.components.KurdistanFlagIcon
import com.newrozSoft.rojhejmer.ui.components.VectorAddIcon
import com.newrozSoft.rojhejmer.ui.components.VectorChevronIcon
import com.newrozSoft.rojhejmer.ui.components.VectorDeleteIcon
import com.newrozSoft.rojhejmer.ui.components.VectorRefreshIcon
import com.newrozSoft.rojhejmer.ui.theme.SalnameDarkSection
import com.newrozSoft.rojhejmer.ui.theme.SalnameLightSection

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState,
    modifier: Modifier = Modifier
) {
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showHistoricalEventsPage by remember { mutableStateOf(false) }
    val historicalEvents = viewModel.getHistoricalEventsForSelectedDate()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Selected Day Multi-Calendar Details Card (date & events) at the top — dark section
        SalnameDarkSection {
            SelectedDayDetailsCard(
                selectedDate = uiState.selectedDate,
                uiState = uiState,
                events = viewModel.getEventsForSelectedDate(),
                notes = viewModel.getNotesForSelectedDate(),
                onAddNoteClick = { showAddNoteDialog = true },
                onDeleteNote = { noteId -> viewModel.deleteUserNote(noteId) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // "Di dîrokê de îro" card placed outside and below the golden card
        if (historicalEvents.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            SalnameDarkSection {
                HistoricalEventsCard(
                    uiState = uiState,
                    historicalEvents = historicalEvents,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        KurdishKilimBorder(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            height = 8.dp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Calendar pager section (mode switcher, month header, weekdays & days grid) — light section
        SalnameLightSection {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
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
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            VectorRefreshIcon(
                                modifier = Modifier.size(22.dp),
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
                        onNextMonth = { viewModel.nextMonth() },
                        onPreviousMonth = { viewModel.previousMonth() },
                        onDayClick = { fullDate -> viewModel.selectDate(fullDate) }
                    )
                }
            }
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
                    if (calType == ActiveCalendarType.KURDISH) {
                        KurdishSunLogo(modifier = Modifier.size(16.dp))
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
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
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = "«", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                FilledIconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = prevMonthIcon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KurdishSunLogo(
                        modifier = Modifier.size(24.dp),
                        sunColor = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$monthName $formattedYear",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                if (isLeapYear) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "★ $labelLeap",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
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
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = nextMonthIcon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                FilledIconButton(
                    onClick = onNextYear,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary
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
        days.forEachIndexed { index, dayName ->
            val isFriday = (index == 6)
            Text(
                text = dayName,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isFriday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SwipeableMonthGrid(
    uiState: CalendarUiState,
    onNextMonth: () -> Unit,
    onPreviousMonth: () -> Unit,
    onDayClick: (FullCalendarDate) -> Unit
) {
    val isRtl = uiState.currentLanguage.isRtl
    val currentOnNextMonth by rememberUpdatedState(onNextMonth)
    val currentOnPreviousMonth by rememberUpdatedState(onPreviousMonth)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(isRtl) {
                val swipeThreshold = 56.dp.toPx()
                var totalDrag = 0f

                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        val drag = totalDrag
                        totalDrag = 0f
                        when {
                            drag <= -swipeThreshold -> {
                                if (isRtl) currentOnPreviousMonth() else currentOnNextMonth()
                            }
                            drag >= swipeThreshold -> {
                                if (isRtl) currentOnNextMonth() else currentOnPreviousMonth()
                            }
                        }
                    },
                    onDragCancel = { totalDrag = 0f }
                )
            }
    ) {
        AnimatedContent(
            targetState = Triple(uiState.activeCalendar, uiState.displayedYear, uiState.displayedMonth),
            transitionSpec = {
                val monthDelta = if (initialState.first == targetState.first) {
                    (targetState.second * 12 + targetState.third) -
                        (initialState.second * 12 + initialState.third)
                } else {
                    0
                }

                val enterTransition = when {
                    monthDelta > 0 -> if (isRtl) {
                        slideInHorizontally(animationSpec = tween(340)) { -it } + fadeIn(tween(240))
                    } else {
                        slideInHorizontally(animationSpec = tween(340)) { it } + fadeIn(tween(240))
                    }
                    monthDelta < 0 -> if (isRtl) {
                        slideInHorizontally(animationSpec = tween(340)) { it } + fadeIn(tween(240))
                    } else {
                        slideInHorizontally(animationSpec = tween(340)) { -it } + fadeIn(tween(240))
                    }
                    else -> fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(220)
                    )
                }

                val exitTransition = when {
                    monthDelta > 0 -> if (isRtl) {
                        slideOutHorizontally(animationSpec = tween(340)) { it } + fadeOut(tween(180))
                    } else {
                        slideOutHorizontally(animationSpec = tween(340)) { -it } + fadeOut(tween(180))
                    }
                    monthDelta < 0 -> if (isRtl) {
                        slideOutHorizontally(animationSpec = tween(340)) { -it } + fadeOut(tween(180))
                    } else {
                        slideOutHorizontally(animationSpec = tween(340)) { it } + fadeOut(tween(180))
                    }
                    else -> fadeOut(tween(150))
                }

                (enterTransition togetherWith exitTransition).using(SizeTransform(clip = false))
            },
            label = "MonthGridTransition"
        ) { (activeCal, targetYear, targetMonth) ->
            MonthGrid(
                activeCalendar = activeCal,
                displayedYear = targetYear,
                displayedMonth = targetMonth,
                todayDate = uiState.todayDate,
                selectedDate = uiState.selectedDate,
                uiState = uiState,
                userNotes = uiState.userNotes,
                onDayClick = onDayClick
            )
        }
    }
}

@Composable
fun MonthGrid(
    activeCalendar: ActiveCalendarType,
    displayedYear: Int,
    displayedMonth: Int,
    todayDate: FullCalendarDate,
    selectedDate: FullCalendarDate,
    uiState: CalendarUiState,
    userNotes: List<UserNote>,
    onDayClick: (FullCalendarDate) -> Unit
) {
    val firstDayOfMonthFullDate = when (activeCalendar) {
        ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(displayedYear, displayedMonth, 1)
        ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(displayedYear, displayedMonth, 1)
        ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(displayedYear, displayedMonth, 1)
    }

    val startDayOfWeek = firstDayOfMonthFullDate.dayOfWeek
    val totalDaysInMonth = when (activeCalendar) {
        ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getKurdishMonthDays(displayedYear, displayedMonth)
        ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getJalaliMonthDays(displayedYear, displayedMonth)
        ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getGregorianMonthDays(displayedYear, displayedMonth)
    }

    val totalCells = startDayOfWeek + totalDaysInMonth
    val rows = (totalCells + 6) / 7

    Column(modifier = Modifier.fillMaxWidth()) {
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val cellIndex = r * 7 + c
                    val dayNum = cellIndex - startDayOfWeek + 1

                    if (dayNum in 1..totalDaysInMonth) {
                        val fullDate = when (activeCalendar) {
                            ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(displayedYear, displayedMonth, dayNum)
                            ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(displayedYear, displayedMonth, dayNum)
                            ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(displayedYear, displayedMonth, dayNum)
                        }

                        val isToday = (fullDate.jdn == todayDate.jdn)
                        val isSelected = (fullDate.jdn == selectedDate.jdn)
                        val hasEvents = KurdishEventsProvider.getEventsForDay(fullDate.kurdishDate.month, fullDate.kurdishDate.day).isNotEmpty()
                        val hasNotes = userNotes.any {
                            it.kurdishYear == fullDate.kurdishDate.year &&
                                    it.kurdishMonth == fullDate.kurdishDate.month &&
                                    it.kurdishDay == fullDate.kurdishDate.day
                        }

                        DayCell(
                            dayNumber = dayNum,
                            isToday = isToday,
                            isSelected = isSelected,
                            hasEvents = hasEvents,
                            hasNotes = hasNotes,
                            uiState = uiState,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.1f)
                                .padding(2.dp),
                            onClick = { onDayClick(fullDate) }
                        )
                    } else {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.1f)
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
    hasEvents: Boolean,
    hasNotes: Boolean,
    uiState: CalendarUiState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val formattedDay = AppLocalization.formatNumber(dayNumber, uiState.digitType)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(
                width = if (isToday && !isSelected) 2.dp else 0.dp,
                color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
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

    val kMonthName = AppLocalization.getKurdishMonthName(kDate.month, lang)
    val pMonthName = AppLocalization.getPersianMonthName(pDate.month, lang)
    val gMonthName = AppLocalization.getGregorianMonthName(gDate.month, lang)
    val hMonthName = AppLocalization.getHijriMonthName(hDate.month, lang)

    val kFormatted = "${AppLocalization.formatNumber(kDate.day, digits)} $kMonthName ${AppLocalization.formatNumber(kDate.year, digits)} (Kurdî)"
    val pFormatted = "🇮🇷 ${AppLocalization.formatNumber(pDate.day, digits)} $pMonthName ${AppLocalization.formatNumber(pDate.year, digits)} (شمسی/فارسی)"
    val gFormatted = "🌐 ${AppLocalization.formatNumber(gDate.day, digits)} $gMonthName ${AppLocalization.formatNumber(gDate.year, digits)} (Zayînî/میلادی)"
    val hFormatted = "🌙 ${AppLocalization.formatNumber(hDate.day, digits)} $hMonthName ${AppLocalization.formatNumber(hDate.year, digits)} (Hijri/قمری)"

    val labelEvents = AppLocalization.getEventsLabel(lang)
    val labelNotes = AppLocalization.getNotesLabel(lang)

    val cardShape = RoundedCornerShape(26.dp)
    val goldBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFE082),
            Color(0xFFFFB300),
            Color(0xFF8D6E00),
            Color(0xFFFFD54F),
            Color(0xFFFF8F00)
        )
    )
    val goldAccent = Color(0xFFFFD54F)
    val cardTitleText = Color(0xFFFFF8E1)
    val cardBodyText = Color(0xFFE6DFD0)

    Card(
        modifier = modifier.shadow(
            elevation = 14.dp,
            shape = cardShape,
            clip = false,
            ambientColor = Color(0xAAFFB300),
            spotColor = Color(0xAAFFB300)
        ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141821)),
        border = BorderStroke(2.dp, goldBrush),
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
                        modifier = Modifier.size(28.dp),
                        sunColor = goldAccent
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = dowName,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        color = goldAccent,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color(0x80FFB300),
                                offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                blurRadius = 10f
                            )
                        )
                    )
                }

                FilledTonalIconButton(
                    onClick = onAddNoteClick,
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0x33FFB300),
                        contentColor = goldAccent
                    )
                ) {
                    VectorAddIcon(modifier = Modifier.size(22.dp), tint = goldAccent)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-Calendar Representations Summary with subtle golden frame
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1E2430),
                border = BorderStroke(1.dp, Color(0x66FFD54F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KurdistanFlagIcon(modifier = Modifier.size(width = 14.dp, height = 10.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = kFormatted,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif,
                            color = cardTitleText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = gFormatted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = cardBodyText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hFormatted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = cardBodyText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pFormatted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif,
                        color = cardBodyText
                    )
                }
            }

            // Section 1: Cejn û Bûyer (Kurdish Holidays & Events)
            if (events.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0x55FFB300))
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    KurdishSunLogo(
                        modifier = Modifier.size(18.dp),
                        sunColor = Color(0xFFFF6B6B)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = labelEvents,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFFFF6B6B)
                    )
                }

                events.forEach { event ->
                    val title = AppLocalization.toLatinDigits(if (lang == AppLanguage.SORANI) event.titleSorani else event.titleKurmanji)
                    val desc = AppLocalization.toLatinDigits(if (lang == AppLanguage.SORANI) event.descriptionSorani else event.descriptionKurmanji)
                    Column(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
                        Text(
                            text = "• $title",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cardTitleText
                        )
                        if (desc.isNotEmpty()) {
                            Text(
                                text = desc,
                                fontSize = 13.sp,
                                color = cardBodyText,
                                modifier = Modifier.padding(start = 12.dp, top = 3.dp)
                            )
                        }
                    }
                }
            }

            // Section 3: User Notes
            if (notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0x55FFB300))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "★ $labelNotes",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = goldAccent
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
                                color = cardTitleText
                            )
                            if (note.content.isNotEmpty()) {
                                Text(
                                    text = note.content,
                                    fontSize = 13.sp,
                                    color = cardBodyText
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
    val goldAccent = Color(0xFFFFD54F)
    val cardBodyText = Color(0xFFE6DFD0)
    val groupedEvents = historicalEvents.groupBy {
        if (lang == AppLanguage.SORANI) it.categorySorani else it.categoryKurmanji
    }

    Surface(
        modifier = modifier.shadow(5.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF1C2433),
        border = BorderStroke(1.5.dp, Color(0x55FFD54F))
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
                    color = goldAccent,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = { isHistoricalExpanded = !isHistoricalExpanded },
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0x33FFB300),
                        contentColor = goldAccent
                    )
                ) {
                    VectorChevronIcon(
                        modifier = Modifier.size(16.dp),
                        tint = goldAccent,
                        // Collapsed points down; expanded points up.
                        pointDown = !isHistoricalExpanded,
                        pointUp = isHistoricalExpanded
                    )
                }
            }

            // Collapsed: small preview. Expanded: full list shown in place.
            if (!isHistoricalExpanded) {
                var remainingPreview = 2
                groupedEvents.forEach { (categoryName, categoryEvents) ->
                    if (remainingPreview > 0) {
                        Text(
                            text = "▫ $categoryName:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = goldAccent,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                        )

                        categoryEvents.take(remainingPreview).forEach { hEvent ->
                            remainingPreview--
                            val hText = AppLocalization.toLatinDigits(if (lang == AppLanguage.SORANI) hEvent.textSorani else hEvent.textKurmanji)
                            Text(
                                text = "• $hText",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = cardBodyText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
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
                        color = goldAccent,
                        modifier = Modifier.padding(start = 4.dp, top = 10.dp)
                    )

                    categoryEvents.forEach { hEvent ->
                        val hText = AppLocalization.toLatinDigits(if (lang == AppLanguage.SORANI) hEvent.textSorani else hEvent.textKurmanji)
                        Text(
                            text = "• $hText",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = cardBodyText,
                            modifier = Modifier.padding(start = 12.dp, top = 5.dp)
                        )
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
    val backLabel = if (lang == AppLanguage.SORANI) "گەڕانەوە" else "Vegere"

    val kDate = selectedDate.kurdishDate
    val gDate = selectedDate.gregorianDate
    val kMonthName = AppLocalization.getKurdishMonthName(kDate.month, lang)
    val gMonthName = AppLocalization.getGregorianMonthName(gDate.month, lang)
    val kDateText = "${AppLocalization.formatNumber(kDate.day, digits)} $kMonthName ${AppLocalization.formatNumber(kDate.year, digits)}"
    val gDateText = "${AppLocalization.formatNumber(gDate.day, digits)} $gMonthName ${AppLocalization.formatNumber(gDate.year, digits)}"

    val groupedEvents = historicalEvents.groupBy {
        if (lang == AppLanguage.SORANI) it.categorySorani else it.categoryKurmanji
    }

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
                        text = "☀️ $kDateText  •  🌐 $gDateText",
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
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            categoryEvents.forEach { hEvent ->
                                val hText = AppLocalization.toLatinDigits(if (lang == AppLanguage.SORANI) hEvent.textSorani else hEvent.textKurmanji)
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
                                        color = MaterialTheme.colorScheme.onSurface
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
