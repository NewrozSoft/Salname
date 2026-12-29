package com.newrozSoft.rojhejmer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.DiDirokeDeIroProvider
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.data.PrayerAsrMethod
import com.newrozSoft.rojhejmer.data.PrayerCalculationMethod
import com.newrozSoft.rojhejmer.data.PrayerLocationManager
import com.newrozSoft.rojhejmer.data.PrayerTimes
import com.newrozSoft.rojhejmer.data.PrayerTimesCalculator
import com.newrozSoft.rojhejmer.data.PrayerTimesDatabaseHelper
import com.newrozSoft.rojhejmer.data.WidgetEventType
import com.newrozSoft.rojhejmer.data.WidgetTextSize
import com.newrozSoft.rojhejmer.data.WidgetColorTheme
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import com.newrozSoft.rojhejmer.model.FullCalendarDate
import com.newrozSoft.rojhejmer.model.HistoricalEvent
import com.newrozSoft.rojhejmer.model.KurdishEvent
import com.newrozSoft.rojhejmer.model.LanguageDialect
import com.newrozSoft.rojhejmer.model.UserNote
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode
import com.newrozSoft.rojhejmer.widget.PrayerTimesWidgetProvider
import com.newrozSoft.rojhejmer.widget.SalnameWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

enum class AppNavigationTab {
    CALENDAR,
    CONVERTER,
    EVENTS
}

data class CalendarUiState(
    val currentLanguage: AppLanguage = AppLanguage.SORANI,
    val isOnboardingCompleted: Boolean = false,
    val isDarkTheme: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.AUTO,
    val selectedTab: AppNavigationTab = AppNavigationTab.CALENDAR,
    val activeCalendar: ActiveCalendarType = ActiveCalendarType.KURDISH,
    val firstDayOfWeek: Int = 0,
    val weekendDays: Set<Int> = setOf(6),
    val showDiDirokeDeIro: Boolean = true,
    val hijriOffsetDays: Int = 0,
    val digitType: DigitType = DigitType.LATIN,
    val displayedYear: Int = 2726,
    val displayedMonth: Int = 1,
    val todayDate: FullCalendarDate,
    val selectedDate: FullCalendarDate,
    val userNotes: List<UserNote> = emptyList(),
    // Widget settings
    val widgetShowEvent: Boolean = true,
    val widgetShowHistory: Boolean = false,
    val widgetShowClock: Boolean = false,
    val widgetShowPrayerTimes: Boolean = false,
    val widgetEventType: WidgetEventType = WidgetEventType.ALL,
    val widgetPrimaryCalendar: ActiveCalendarType = ActiveCalendarType.KURDISH,
    val widgetTransparency: Int = 20,
    val widgetTextSize: WidgetTextSize = WidgetTextSize.MEDIUM,
    val widgetColorTheme: WidgetColorTheme = WidgetColorTheme.DEFAULT,
    val isWidgetCentered: Boolean = false,
    // Notification Bar settings
    val notificationEnabled: Boolean = true,
    val notificationShowEvent: Boolean = false,
    val notificationPrimaryCalendar: ActiveCalendarType = ActiveCalendarType.KURDISH,
    val notificationShowKurdish: Boolean = true,
    val notificationShowPersian: Boolean = false,
    val notificationShowGregorian: Boolean = true,
    val notificationShowHijri: Boolean = false,
    // Date Converter State
    val converterInputYear: String = "2026",
    val converterInputMonth: String = "3",
    val converterInputDay: String = "21",
    val converterInputCalendar: ActiveCalendarType = ActiveCalendarType.GREGORIAN,
    val converterResultDate: FullCalendarDate? = null,
    // Prayer Times State
    val prayerTimesEnabled: Boolean = false,
    val prayerAutoGps: Boolean = true,
    val prayerLatitude: Double = 0.0,
    val prayerLongitude: Double = 0.0,
    val prayerCityName: String = "",
    val prayerFajrOffset: Int = 0,
    val prayerDhuhrOffset: Int = 0,
    val prayerAsrOffset: Int = 0,
    val prayerMaghribOffset: Int = 0,
    val prayerIshaOffset: Int = 0,
    val prayerTimes: PrayerTimes? = null,
    val isUpdatingLocation: Boolean = false
) {
    val currentDialect: LanguageDialect
        get() = if (currentLanguage == AppLanguage.KURMANJI) LanguageDialect.KURMANJI else LanguageDialect.SORANI
}

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsManager = PreferencesManager(application)
    private val locationManager = PrayerLocationManager(application)
    private val prayerDbHelper = PrayerTimesDatabaseHelper.getInstance(application)
    private val _uiState: MutableStateFlow<CalendarUiState>
    val uiState: StateFlow<CalendarUiState>

    init {
        val cal = Calendar.getInstance()
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val todayFullDate = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)

        val savedLang = prefsManager.language
        val savedOnboarding = prefsManager.isOnboardingCompleted
        val savedActiveCalendar = prefsManager.activeCalendar
        val savedDarkTheme = prefsManager.isDarkTheme
        val savedThemeMode = prefsManager.themeMode

        val initialDispYear = when (savedActiveCalendar) {
            ActiveCalendarType.KURDISH -> todayFullDate.kurdishDate.year
            ActiveCalendarType.PERSIAN -> todayFullDate.persianDate.year
            ActiveCalendarType.GREGORIAN -> todayFullDate.gregorianDate.year
        }

        val initialDispMonth = when (savedActiveCalendar) {
            ActiveCalendarType.KURDISH -> todayFullDate.kurdishDate.month
            ActiveCalendarType.PERSIAN -> todayFullDate.persianDate.month
            ActiveCalendarType.GREGORIAN -> todayFullDate.gregorianDate.month
        }

        val savedPrayerPrefEnabled = prefsManager.isPrayerTimesEnabled
        val savedPrayerAutoGps = prefsManager.isPrayerAutoGps
        val savedPrayerLat = prefsManager.prayerLatitude
        val savedPrayerLng = prefsManager.prayerLongitude
        val savedPrayerCity = prefsManager.prayerCityName
        val savedPrayerFajrOffset = prefsManager.prayerFajrOffset
        val savedPrayerDhuhrOffset = prefsManager.prayerDhuhrOffset
        val savedPrayerAsrOffset = prefsManager.prayerAsrOffset
        val savedPrayerMaghribOffset = prefsManager.prayerMaghribOffset
        val savedPrayerIshaOffset = prefsManager.prayerIshaOffset
        val savedPrayerEnabled = savedPrayerPrefEnabled && savedPrayerCity.isNotBlank()
        if (savedPrayerPrefEnabled && !savedPrayerEnabled) {
            // Do not keep prayer times enabled without a selected city.
            prefsManager.isPrayerTimesEnabled = false
        }

        val initialPrayerTimes = if (savedPrayerEnabled) {
            calculateCurrentPrayerTimes(
                date = todayFullDate,
                lat = savedPrayerLat,
                lng = savedPrayerLng
            )
        } else null

        val initialState = CalendarUiState(
            currentLanguage = savedLang,
            isOnboardingCompleted = savedOnboarding,
            isDarkTheme = savedDarkTheme,
            themeMode = savedThemeMode,
            activeCalendar = savedActiveCalendar,
            firstDayOfWeek = prefsManager.firstDayOfWeek,
            weekendDays = prefsManager.weekendDays,
            showDiDirokeDeIro = prefsManager.isDiDirokeDeIroShow,
            userNotes = prefsManager.userNotes,
            hijriOffsetDays = prefsManager.hijriOffsetDays,
            todayDate = todayFullDate,
            selectedDate = todayFullDate,
            displayedYear = initialDispYear,
            displayedMonth = initialDispMonth,
            widgetShowEvent = prefsManager.isWidgetShowEvent,
            widgetShowHistory = prefsManager.isWidgetShowHistory,
            widgetShowClock = prefsManager.isWidgetShowClock,
            widgetShowPrayerTimes = prefsManager.isWidgetShowPrayerTimes,
            widgetEventType = prefsManager.widgetEventType,
            widgetPrimaryCalendar = prefsManager.widgetPrimaryCalendar,
            widgetTransparency = prefsManager.widgetTransparency,
            widgetTextSize = prefsManager.widgetTextSize,
            widgetColorTheme = prefsManager.widgetColorTheme,
            isWidgetCentered = prefsManager.isWidgetCentered,
            notificationEnabled = prefsManager.isNotificationEnabled,
            notificationShowEvent = prefsManager.isNotificationShowEvent,
            notificationPrimaryCalendar = prefsManager.notificationPrimaryCalendar,
            notificationShowKurdish = prefsManager.isNotificationShowKurdish,
            notificationShowPersian = prefsManager.isNotificationShowPersian,
            notificationShowGregorian = prefsManager.isNotificationShowGregorian,
            notificationShowHijri = prefsManager.isNotificationShowHijri,
            converterResultDate = todayFullDate,
            prayerTimesEnabled = savedPrayerEnabled,
            prayerAutoGps = savedPrayerAutoGps,
            prayerLatitude = savedPrayerLat,
            prayerLongitude = savedPrayerLng,
            prayerCityName = savedPrayerCity,
            prayerFajrOffset = savedPrayerFajrOffset,
            prayerDhuhrOffset = savedPrayerDhuhrOffset,
            prayerAsrOffset = savedPrayerAsrOffset,
            prayerMaghribOffset = savedPrayerMaghribOffset,
            prayerIshaOffset = savedPrayerIshaOffset,
            prayerTimes = initialPrayerTimes
        )

        _uiState = MutableStateFlow(initialState)
        uiState = _uiState.asStateFlow()

        runInBackground {
            SalnameNotificationManager.updateNotification(application)
        }
    }

    private fun runInBackground(block: () -> Unit) {
        backgroundExecutor.execute {
            try {
                block()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        prefsManager.language = language
        _uiState.value = _uiState.value.copy(currentLanguage = language)
        runInBackground {
            SalnameWidgetProvider.updateAllWidgets(getApplication())
            PrayerTimesWidgetProvider.updateAllWidgets(getApplication())
            SalnameNotificationManager.updateNotification(getApplication())
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        prefsManager.isDarkTheme = enabled
        _uiState.value = _uiState.value.copy(isDarkTheme = enabled)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefsManager.themeMode = mode
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun completeOnboarding(language: AppLanguage) {
        prefsManager.language = language
        prefsManager.isOnboardingCompleted = true
        _uiState.value = _uiState.value.copy(
            currentLanguage = language,
            isOnboardingCompleted = true
        )
        runInBackground {
            SalnameWidgetProvider.updateAllWidgets(getApplication())
            SalnameNotificationManager.updateNotification(getApplication())
        }
    }

    fun setActiveCalendar(calendarType: ActiveCalendarType) {
        prefsManager.activeCalendar = calendarType
        runInBackground {
            SalnameWidgetProvider.updateAllWidgets(getApplication())
        }
        val selected = _uiState.value.selectedDate
        val newYear = when (calendarType) {
            ActiveCalendarType.KURDISH -> selected.kurdishDate.year
            ActiveCalendarType.PERSIAN -> selected.persianDate.year
            ActiveCalendarType.GREGORIAN -> selected.gregorianDate.year
        }
        val newMonth = when (calendarType) {
            ActiveCalendarType.KURDISH -> selected.kurdishDate.month
            ActiveCalendarType.PERSIAN -> selected.persianDate.month
            ActiveCalendarType.GREGORIAN -> selected.gregorianDate.month
        }
        _uiState.value = _uiState.value.copy(
            activeCalendar = calendarType,
            displayedYear = newYear,
            displayedMonth = newMonth
        )
    }

    fun updateCalendarSettings(
        activeCalendar: ActiveCalendarType,
        firstDayOfWeek: Int,
        weekendDays: Set<Int>,
        showDiDirokeDeIro: Boolean
    ) {
        if (_uiState.value.activeCalendar != activeCalendar) {
            setActiveCalendar(activeCalendar)
        }
        prefsManager.firstDayOfWeek = firstDayOfWeek
        prefsManager.weekendDays = weekendDays
        prefsManager.isDiDirokeDeIroShow = showDiDirokeDeIro
        _uiState.value = _uiState.value.copy(
            firstDayOfWeek = firstDayOfWeek,
            weekendDays = weekendDays,
            showDiDirokeDeIro = showDiDirokeDeIro
        )
    }

    fun setHijriOffset(days: Int) {
        prefsManager.hijriOffsetDays = days
        val offset = prefsManager.hijriOffsetDays
        if (offset == _uiState.value.hijriOffsetDays) return
        KurdishCalendarHelper.hijriOffsetDays = offset

        // Dates already held in the state carry the old Hijri value, so rebuild them.
        fun FullCalendarDate.refreshed() = KurdishCalendarHelper.getFullCalendarDateFromJdn(jdn)
        val state = _uiState.value
        _uiState.value = state.copy(
            hijriOffsetDays = offset,
            todayDate = state.todayDate.refreshed(),
            selectedDate = state.selectedDate.refreshed(),
            converterResultDate = state.converterResultDate?.refreshed()
        )

        runInBackground {
            SalnameWidgetProvider.updateAllWidgets(getApplication())
            PrayerTimesWidgetProvider.updateAllWidgets(getApplication())
            SalnameNotificationManager.updateNotification(getApplication())
        }
    }

    fun updateWidgetSettings(
        showEvent: Boolean,
        showHistory: Boolean,
        showClock: Boolean,
        showPrayerTimes: Boolean,
        eventType: WidgetEventType,
        primaryCalendar: ActiveCalendarType,
        transparency: Int,
        textSize: WidgetTextSize,
        isCentered: Boolean
    ) {
        prefsManager.isWidgetShowEvent = showEvent
        prefsManager.isWidgetShowHistory = showHistory
        prefsManager.isWidgetShowClock = showClock
        prefsManager.isWidgetShowPrayerTimes = showPrayerTimes
        prefsManager.widgetEventType = eventType
        prefsManager.widgetPrimaryCalendar = primaryCalendar
        prefsManager.widgetTransparency = transparency
        prefsManager.widgetTextSize = textSize
        prefsManager.isWidgetCentered = isCentered

        _uiState.value = _uiState.value.copy(
            widgetShowEvent = showEvent,
            widgetShowHistory = showHistory,
            widgetShowClock = showClock,
            widgetShowPrayerTimes = showPrayerTimes,
            widgetEventType = eventType,
            widgetPrimaryCalendar = primaryCalendar,
            widgetTransparency = transparency,
            widgetTextSize = textSize,
            isWidgetCentered = isCentered
        )

        runInBackground {
            SalnameWidgetProvider.updateAllWidgets(getApplication())
            PrayerTimesWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun updateNotificationSettings(
        enabled: Boolean,
        showEvent: Boolean,
        primaryCalendar: ActiveCalendarType,
        showKurdish: Boolean,
        showPersian: Boolean,
        showGregorian: Boolean,
        showHijri: Boolean
    ) {
        prefsManager.isNotificationEnabled = enabled
        prefsManager.isNotificationShowEvent = showEvent
        prefsManager.notificationPrimaryCalendar = primaryCalendar
        prefsManager.isNotificationShowKurdish = showKurdish
        prefsManager.isNotificationShowPersian = showPersian
        prefsManager.isNotificationShowGregorian = showGregorian
        prefsManager.isNotificationShowHijri = showHijri

        _uiState.value = _uiState.value.copy(
            notificationEnabled = enabled,
            notificationShowEvent = showEvent,
            notificationPrimaryCalendar = primaryCalendar,
            notificationShowKurdish = showKurdish,
            notificationShowPersian = showPersian,
            notificationShowGregorian = showGregorian,
            notificationShowHijri = showHijri
        )

        runInBackground {
            SalnameNotificationManager.updateNotification(getApplication())
        }
    }

    fun selectTab(tab: AppNavigationTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun toggleLanguageDialect() {
        val entries = AppLanguage.entries
        val currentIndex = entries.indexOf(_uiState.value.currentLanguage)
        val nextIndex = (currentIndex + 1) % entries.size
        setAppLanguage(entries[nextIndex])
    }

    fun selectDate(fullDate: FullCalendarDate) {
        val newPrayerTimes = if (_uiState.value.prayerTimesEnabled) {
            calculateCurrentPrayerTimes(date = fullDate)
        } else null

        _uiState.value = _uiState.value.copy(
            selectedDate = fullDate,
            prayerTimes = newPrayerTimes
        )
    }

    fun goToToday() {
        goToDate(_uiState.value.todayDate)
    }

    fun goToDate(fullDate: FullCalendarDate) {
        val dispYear = when (_uiState.value.activeCalendar) {
            ActiveCalendarType.KURDISH -> fullDate.kurdishDate.year
            ActiveCalendarType.PERSIAN -> fullDate.persianDate.year
            ActiveCalendarType.GREGORIAN -> fullDate.gregorianDate.year
        }
        val dispMonth = when (_uiState.value.activeCalendar) {
            ActiveCalendarType.KURDISH -> fullDate.kurdishDate.month
            ActiveCalendarType.PERSIAN -> fullDate.persianDate.month
            ActiveCalendarType.GREGORIAN -> fullDate.gregorianDate.month
        }

        val newPrayerTimes = if (_uiState.value.prayerTimesEnabled) {
            calculateCurrentPrayerTimes(date = fullDate)
        } else null

        _uiState.value = _uiState.value.copy(
            selectedDate = fullDate,
            displayedYear = dispYear,
            displayedMonth = dispMonth,
            prayerTimes = newPrayerTimes
        )
    }

    fun setDisplayedMonth(year: Int, month: Int) {
        val state = _uiState.value
        if (state.displayedYear != year || state.displayedMonth != month) {
            _uiState.value = state.copy(displayedYear = year, displayedMonth = month)
        }
    }

    fun previousMonth() {
        var year = _uiState.value.displayedYear
        var month = _uiState.value.displayedMonth - 1
        if (month < 1) {
            month = 12
            year--
        }

        _uiState.value = _uiState.value.copy(
            displayedYear = year,
            displayedMonth = month
        )
    }

    fun nextMonth() {
        var year = _uiState.value.displayedYear
        var month = _uiState.value.displayedMonth + 1
        if (month > 12) {
            month = 1
            year++
        }

        _uiState.value = _uiState.value.copy(
            displayedYear = year,
            displayedMonth = month
        )
    }

    fun previousYear() {
        _uiState.value = _uiState.value.copy(displayedYear = _uiState.value.displayedYear - 1)
    }

    fun nextYear() {
        _uiState.value = _uiState.value.copy(displayedYear = _uiState.value.displayedYear + 1)
    }

    fun addUserNote(title: String, content: String) {
        val selectedKurdishDate = _uiState.value.selectedDate.kurdishDate
        val newNote = UserNote(
            id = UUID.randomUUID().toString(),
            kurdishYear = selectedKurdishDate.year,
            kurdishMonth = selectedKurdishDate.month,
            kurdishDay = selectedKurdishDate.day,
            title = title,
            content = content
        )
        val updatedNotes = _uiState.value.userNotes + newNote
        prefsManager.userNotes = updatedNotes
        _uiState.value = _uiState.value.copy(userNotes = updatedNotes)
    }

    fun deleteUserNote(noteId: String) {
        val updatedNotes = _uiState.value.userNotes.filterNot { it.id == noteId }
        prefsManager.userNotes = updatedNotes
        _uiState.value = _uiState.value.copy(userNotes = updatedNotes)
    }

    fun updateConverterInput(year: String, month: String, day: String, inputCalendar: ActiveCalendarType) {
        _uiState.value = _uiState.value.copy(
            converterInputYear = year,
            converterInputMonth = month,
            converterInputDay = day,
            converterInputCalendar = inputCalendar
        )
        performConversion()
    }

    fun performConversion() {
        val rawY = AppLocalization.toLatinDigits(_uiState.value.converterInputYear)
        val rawM = AppLocalization.toLatinDigits(_uiState.value.converterInputMonth)
        val rawD = AppLocalization.toLatinDigits(_uiState.value.converterInputDay)

        val y = rawY.toIntOrNull() ?: return
        val m = rawM.toIntOrNull()?.coerceIn(1, 12) ?: 1

        val maxDays = when (_uiState.value.converterInputCalendar) {
            ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getKurdishMonthDays(y, m)
            ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getJalaliMonthDays(y, m)
            ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getGregorianMonthDays(y, m)
        }
        val d = rawD.toIntOrNull()?.coerceIn(1, maxDays) ?: 1

        val result = when (_uiState.value.converterInputCalendar) {
            ActiveCalendarType.KURDISH -> KurdishCalendarHelper.getFullCalendarDateFromKurdish(y, m, d)
            ActiveCalendarType.PERSIAN -> KurdishCalendarHelper.getFullCalendarDateFromPersian(y, m, d)
            ActiveCalendarType.GREGORIAN -> KurdishCalendarHelper.getFullCalendarDateFromGregorian(y, m, d)
        }
        _uiState.value = _uiState.value.copy(converterResultDate = result)
    }

    fun getNotesForSelectedDate(): List<UserNote> {
        val kDate = _uiState.value.selectedDate.kurdishDate
        return _uiState.value.userNotes.filter {
            it.kurdishYear == kDate.year && it.kurdishMonth == kDate.month && it.kurdishDay == kDate.day
        }
    }

    fun getEventsForSelectedDate(): List<KurdishEvent> {
        val selected = _uiState.value.selectedDate
        val kDate = selected.kurdishDate
        val hDate = selected.hijriDate
        return KurdishEventsProvider.getEventsForDay(
            month = kDate.month,
            day = kDate.day,
            hijriMonth = hDate.month,
            hijriDay = hDate.day
        )
    }

    fun getHistoricalEventsForSelectedDate(): List<HistoricalEvent> {
        val gDate = _uiState.value.selectedDate.gregorianDate
        return DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gDate.month, gDate.day)
    }

    // --- Prayer Times Logic ---

    fun calculateCurrentPrayerTimes(
        date: FullCalendarDate = _uiState.value.selectedDate,
        lat: Double = _uiState.value.prayerLatitude,
        lng: Double = _uiState.value.prayerLongitude
    ): PrayerTimes {
        val gDate = date.gregorianDate
        return computePrayerTimes(
            year = gDate.year,
            month = gDate.month,
            day = gDate.day,
            lat = lat,
            lng = lng
        )
    }

    private fun computePrayerTimes(
        year: Int, month: Int, day: Int,
        lat: Double, lng: Double
    ): PrayerTimes {
        val dateString = String.format(Locale.US, "%02d-%02d", month, day) // format MM-DD for muslim db
        val zone = com.newrozSoft.rojhejmer.data.prayerTimeZone(getApplication<Application>(), lat, lng)
        val dbTimes = prayerDbHelper.getPrayerTimesForLocation(lat, lng, dateString, year, zone)

        val fajrOffset = prefsManager.prayerFajrOffset
        val dhuhrOffset = prefsManager.prayerDhuhrOffset
        val asrOffset = prefsManager.prayerAsrOffset
        val maghribOffset = prefsManager.prayerMaghribOffset
        val ishaOffset = prefsManager.prayerIshaOffset

        if (dbTimes != null) {
            return PrayerTimes(
                fajr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.fajr, fajrOffset),
                sunrise = dbTimes.sunrise,
                dhuhr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.dhuhr, dhuhrOffset),
                asr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.asr, asrOffset),
                maghrib = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.maghrib, maghribOffset),
                isha = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.isha, ishaOffset),
                fajrDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.fajr, fajrOffset, zone),
                sunriseDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.sunrise, 0, zone),
                dhuhrDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.dhuhr, dhuhrOffset, zone),
                asrDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.asr, asrOffset, zone),
                maghribDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.maghrib, maghribOffset, zone),
                ishaDate = PrayerTimesCalculator.parseDbTimeToDate(year, month, day, dbTimes.isha, ishaOffset, zone),
                fromTable = true
            )
        }

        // Fallback to offline calculation (using saved methods and offsets)
        return PrayerTimesCalculator.calculatePrayerTimes(
            year = year,
            month = month,
            day = day,
            latitude = lat,
            longitude = lng,
            timeZone = zone,
            method = prefsManager.prayerCalculationMethod,
            asrMethod = prefsManager.prayerAsrMethod,
            fajrOffsetMinutes = fajrOffset,
            dhuhrOffsetMinutes = dhuhrOffset,
            asrOffsetMinutes = asrOffset,
            maghribOffsetMinutes = maghribOffset,
            ishaOffsetMinutes = ishaOffset
        )
    }

    fun updatePrayerSettings(
        enabled: Boolean,
        autoGps: Boolean,
        fajrOffset: Int = prefsManager.prayerFajrOffset,
        dhuhrOffset: Int = prefsManager.prayerDhuhrOffset,
        asrOffset: Int = prefsManager.prayerAsrOffset,
        maghribOffset: Int = prefsManager.prayerMaghribOffset,
        ishaOffset: Int = prefsManager.prayerIshaOffset
    ): Boolean {
        if (enabled && !prefsManager.hasPrayerCity) {
            prefsManager.isPrayerTimesEnabled = false
            _uiState.value = _uiState.value.copy(
                prayerTimesEnabled = false,
                prayerTimes = null
            )
            return false
        }

        val wasEnabled = prefsManager.isPrayerTimesEnabled
        val wasAutoGps = prefsManager.isPrayerAutoGps

        prefsManager.isPrayerTimesEnabled = enabled
        prefsManager.isPrayerAutoGps = autoGps
        prefsManager.prayerFajrOffset = fajrOffset
        prefsManager.prayerDhuhrOffset = dhuhrOffset
        prefsManager.prayerAsrOffset = asrOffset
        prefsManager.prayerMaghribOffset = maghribOffset
        prefsManager.prayerIshaOffset = ishaOffset

        val pTimes = if (enabled) {
            calculateCurrentPrayerTimes()
        } else null

        _uiState.value = _uiState.value.copy(
            prayerTimesEnabled = enabled,
            prayerAutoGps = autoGps,
            prayerFajrOffset = fajrOffset,
            prayerDhuhrOffset = dhuhrOffset,
            prayerAsrOffset = asrOffset,
            prayerMaghribOffset = maghribOffset,
            prayerIshaOffset = ishaOffset,
            prayerTimes = pTimes
        )

        runInBackground {
            PrayerTimesWidgetProvider.updateAllWidgets(getApplication())
        }

        if (enabled && autoGps && (!wasEnabled || !wasAutoGps)) {
            fetchGpsLocation()
        }
        return true
    }

    fun isGpsEnabled(): Boolean {
        return locationManager.isGpsEnabled()
    }

    fun selectPrayerCity(
        cityName: String,
        latitude: Double,
        longitude: Double,
        autoGps: Boolean = false
    ) {
        if (cityName.isBlank()) return
        prefsManager.prayerCityName = cityName
        prefsManager.prayerLatitude = latitude
        prefsManager.prayerLongitude = longitude
        prefsManager.isPrayerAutoGps = autoGps

        val state = _uiState.value
        val newPrayerTimes = if (state.prayerTimesEnabled) {
            calculateCurrentPrayerTimes(lat = latitude, lng = longitude)
        } else null

        _uiState.value = state.copy(
            prayerLatitude = latitude,
            prayerLongitude = longitude,
            prayerCityName = cityName,
            prayerAutoGps = autoGps,
            prayerTimes = newPrayerTimes,
            isUpdatingLocation = false
        )
        runInBackground {
            PrayerTimesWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun fetchGpsLocation(onResult: ((Boolean) -> Unit)? = null) {
        if (!locationManager.hasLocationPermission()) {
            onResult?.invoke(false)
            return
        }
        _uiState.value = _uiState.value.copy(isUpdatingLocation = true)
        locationManager.fetchCurrentLocation { result ->
            if (result != null) {
                val cityName = result.cityName.ifBlank {
                    String.format(Locale.US, "%.2f, %.2f", result.latitude, result.longitude)
                }
                selectPrayerCity(
                    cityName = cityName,
                    latitude = result.latitude,
                    longitude = result.longitude,
                    autoGps = true
                )
                val app = getApplication<Application>()
                val msg = AppLocalization.getGpsSuccessMessage(cityName, prefsManager.language)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    com.newrozSoft.rojhejmer.ui.components.SalnameToast.show(app, msg)
                }
                onResult?.invoke(true)
            } else {
                _uiState.value = _uiState.value.copy(isUpdatingLocation = false)
                onResult?.invoke(false)
            }
        }
    }

    companion object {
        private val backgroundExecutor: ExecutorService =
            Executors.newSingleThreadExecutor { runnable ->
                Thread(runnable, "SalnameBgWorker").apply { isDaemon = true }
            }
    }
}
