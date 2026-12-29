package com.newrozSoft.rojhejmer.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.newrozSoft.rojhejmer.AboutActivity
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import com.newrozSoft.rojhejmer.ui.components.SalnameToast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.ui.AppNavigationTab
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.components.VectorCalendarIcon
import com.newrozSoft.rojhejmer.ui.components.VectorCompassIcon
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.components.VectorEventsIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMenuIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMoonIcon
import com.newrozSoft.rojhejmer.ui.components.VectorThemeIcon
import com.newrozSoft.rojhejmer.ui.theme.NightBackgroundGradient
import com.newrozSoft.rojhejmer.ui.theme.SalnameOnGradient
import com.newrozSoft.rojhejmer.ui.theme.SalnameTheme
import com.newrozSoft.rojhejmer.ui.theme.dayBackgroundGradient
import com.newrozSoft.rojhejmer.widget.PrayerTimesWidgetProvider
import com.newrozSoft.rojhejmer.widget.SalnameWidgetProvider
import com.newrozSoft.rojhejmer.widget.SmallDateWidgetProvider
import com.newrozSoft.rojhejmer.widget.TransparentSalnameWidgetProvider
import kotlinx.coroutines.launch
import java.util.Calendar

/** Resolves the current Kurdish month (1..12) directly from the device date. */
private fun currentKurdishMonth(): Int {
    val cal = Calendar.getInstance()
    return KurdishCalendarHelper.getFullCalendarDateFromGregorian(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    ).kurdishDate.month.coerceIn(1, 12)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: CalendarViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val lang = uiState.currentLanguage
    val layoutDir = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showCalendarSettingsDialog by remember { mutableStateOf(false) }
    var showWidgetSettingsDialog by remember { mutableStateOf(false) }
    var showNotificationSettingsDialog by remember { mutableStateOf(false) }
    var showPrayerSettingsDialog by remember { mutableStateOf(false) }
    var showPrayerCityDialog by remember { mutableStateOf(false) }
    var pendingPrayerAction by remember { mutableStateOf<PrayerPendingAction?>(null) }
    var prayerLocationError by remember { mutableStateOf<String?>(null) }
    var showCompassDialog by remember { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var headerMonth by remember { mutableIntStateOf(currentKurdishMonth()) }

    // Android 13+ shows no notification until the user grants this permission.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            SalnameNotificationManager.updateNotification(context)
        }
    }

    LaunchedEffect(uiState.isOnboardingCompleted, showSplash, uiState.notificationEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            uiState.isOnboardingCompleted && !showSplash && uiState.notificationEnabled &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val enableGpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.fetchGpsLocation { success ->
            if (!success) {
                prayerLocationError = when (lang) {
                    AppLanguage.KURMANJI -> "Nehat dîtin. Ji kerema xwe ve GPS veke."
                    AppLanguage.SORANI -> "نەدۆزرایەوە. تکایە GPS بکەرەوە."
                    AppLanguage.PERSIAN -> "یافت نشد. لطفاً GPS را روشن کنید."
                    AppLanguage.TURKISH -> "Bulunamadı. Lütfen GPS'i açın."
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isGranted) {
            prayerLocationError = null
            if (!viewModel.isGpsEnabled()) {
                val intent = android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                enableGpsLauncher.launch(intent)
            } else {
                viewModel.fetchGpsLocation { success ->
                    if (!success) {
                        val error = locationErrorMessage(lang, permissionDenied = false)
                        prayerLocationError = error
                        if (!showPrayerCityDialog) {
                            SalnameToast.show(context, error)
                        }
                    }
                }
            }
        } else {
            val error = locationErrorMessage(lang, permissionDenied = true)
            prayerLocationError = error
            if (!showPrayerCityDialog) {
                SalnameToast.show(context, error)
            }
        }
    }

    val triggerGpsRefresh: () -> Unit = {
        prayerLocationError = null
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            if (!viewModel.isGpsEnabled()) {
                val intent = Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                enableGpsLauncher.launch(intent)
            } else {
                viewModel.fetchGpsLocation { success ->
                    if (!success) {
                        val error = locationErrorMessage(lang, permissionDenied = false)
                        prayerLocationError = error
                        SalnameToast.show(context, error)
                    }
                }
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(pendingPrayerAction, uiState.prayerCityName, uiState.isUpdatingLocation) {
        val action = pendingPrayerAction
        if (action != null && uiState.prayerCityName.isNotBlank() && !uiState.isUpdatingLocation) {
            pendingPrayerAction = null
            prayerLocationError = null
            showPrayerCityDialog = false
            when (action) {
                PrayerPendingAction.ENABLE_AND_OPEN_SETTINGS -> {
                    viewModel.updatePrayerSettings(
                        enabled = true,
                        autoGps = uiState.prayerAutoGps
                    )
                    showPrayerSettingsDialog = true
                }
                PrayerPendingAction.ADD_PRAYER_WIDGET -> {
                    requestPinWidget(context, lang, WidgetKind.PRAYER_TIMES)
                }
            }
        }
    }

    SalnameTheme(
        darkTheme = uiState.isDarkTheme,
        themeMode = uiState.themeMode
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (uiState.isDarkTheme) {
                            NightBackgroundGradient
                        } else {
                            uiState.themeMode.dayBackgroundGradient()
                        }
                    ),
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(700),
                    label = "SplashCrossfade"
                ) { isSplashVisible ->
                    if (isSplashVisible) {
                        SplashScreen(
                            onSplashFinished = {
                                showSplash = false
                            }
                        )
                    } else if (!uiState.isOnboardingCompleted) {
                        LanguageOnboardingScreen(
                            onLanguageSelected = { selectedLang ->
                                viewModel.completeOnboarding(selectedLang)
                        }
                    )
                } else {
                    BackHandler(enabled = uiState.selectedTab != AppNavigationTab.CALENDAR) {
                        viewModel.selectTab(AppNavigationTab.CALENDAR)
                    }

                    val appTitle = AppLocalization.getAppTitle(lang)
                    val tabCalendarText = AppLocalization.getTabCalendar(lang)
                    val tabConverterText = AppLocalization.getTabConverter(lang)
                    val tabEventsText = AppLocalization.getTabEvents(lang)
                    val tabCompassText = when (lang) {
                        AppLanguage.KURMANJI -> "Kompas"
                        AppLanguage.SORANI -> "قیبلەنما"
                        AppLanguage.PERSIAN -> "قبله‌نما"
                        AppLanguage.TURKISH -> "Pusula"
                    }
                    val nightModeLabel = when (lang) {
                        AppLanguage.KURMANJI -> if (uiState.isDarkTheme) "Moda Rojê" else "Moda Şevê"
                        AppLanguage.SORANI -> if (uiState.isDarkTheme) "دۆخی ڕۆژ" else "دۆخی شەو"
                        AppLanguage.PERSIAN -> if (uiState.isDarkTheme) "حالت روز" else "حالت شب"
                        AppLanguage.TURKISH -> if (uiState.isDarkTheme) "Gündüz modu" else "Gece modu"
                    }

                    val todayDayNum = when (uiState.activeCalendar) {
                        com.newrozSoft.rojhejmer.model.ActiveCalendarType.KURDISH -> uiState.todayDate.kurdishDate.day
                        com.newrozSoft.rojhejmer.model.ActiveCalendarType.PERSIAN -> uiState.todayDate.persianDate.day
                        com.newrozSoft.rojhejmer.model.ActiveCalendarType.GREGORIAN -> uiState.todayDate.gregorianDate.day
                    }
                    val todayDayText = AppLocalization.formatNumber(todayDayNum, uiState.digitType)

                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    LaunchedEffect(drawerState.isOpen) {
                        if (drawerState.isOpen) {
                            headerMonth = currentKurdishMonth()
                        }
                    }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = true,
                        drawerContent = {
                            AppDrawerContent(
                                lang = lang,
                                isDarkTheme = uiState.isDarkTheme,
                                themeMode = uiState.themeMode,
                                appTitle = appTitle,
                                kurdishMonth = headerMonth,
                                todayDayText = todayDayText,
                                onLanguageClick = {
                                    scope.launch { drawerState.close() }
                                    showLanguageDialog = true
                                },
                                onCalendarSettingsClick = {
                                    scope.launch { drawerState.close() }
                                    showCalendarSettingsDialog = true
                                },
                                onThemeClick = {
                                    scope.launch { drawerState.close() }
                                    showThemeDialog = true
                                },
                                onWidgetClick = {
                                    scope.launch { drawerState.close() }
                                    showWidgetSettingsDialog = true
                                },
                                onNotificationClick = {
                                    scope.launch { drawerState.close() }
                                    showNotificationSettingsDialog = true
                                },
                                onPrayerClick = {
                                    scope.launch { drawerState.close() }
                                    if (uiState.prayerCityName.isBlank()) {
                                        pendingPrayerAction = PrayerPendingAction.ENABLE_AND_OPEN_SETTINGS
                                        prayerLocationError = null
                                        showPrayerCityDialog = true
                                    } else {
                                        showPrayerSettingsDialog = true
                                    }
                                },
                                onAboutClick = {
                                    scope.launch { drawerState.close() }
                                    val intent = Intent(context, AboutActivity::class.java)
                                    context.startActivity(intent)
                                },
                                onRateClick = {
                                    scope.launch { drawerState.close() }
                                    openPlayStoreRating(context)
                                }
                            )
                        }
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            topBar = {
                                TopAppBar(
                                    navigationIcon = {
                                        IconButton(
                                            onClick = {
                                                headerMonth = currentKurdishMonth()
                                                scope.launch { drawerState.open() }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            VectorMenuIcon(
                                                tint = SalnameOnGradient,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = appTitle,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SalnameOnGradient
                                        )
                                    },
                                    actions = {
                                        FilledTonalIconButton(
                                            onClick = { viewModel.setDarkTheme(!uiState.isDarkTheme) },
                                            modifier = Modifier
                                                .padding(end = 10.dp)
                                                .size(40.dp)
                                                .semantics { contentDescription = nightModeLabel },
                                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        ) {
                                            if (uiState.isDarkTheme) {
                                                VectorThemeIcon(
                                                    modifier = Modifier.size(20.dp),
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            } else {
                                                VectorMoonIcon(
                                                    modifier = Modifier.size(20.dp),
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color.Transparent,
                                        scrolledContainerColor = Color.Transparent,
                                        titleContentColor = SalnameOnGradient,
                                        navigationIconContentColor = SalnameOnGradient
                                    )
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = Color.Transparent,
                                    contentColor = SalnameOnGradient,
                                    tonalElevation = 0.dp
                                ) {
                                    val isCalendarSelected = uiState.selectedTab == AppNavigationTab.CALENDAR
                                    val isConverterSelected = uiState.selectedTab == AppNavigationTab.CONVERTER
                                    val isEventsSelected = uiState.selectedTab == AppNavigationTab.EVENTS

                                    val navColors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        selectedTextColor = SalnameOnGradient,
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                        unselectedIconColor = SalnameOnGradient.copy(alpha = 0.68f),
                                        unselectedTextColor = SalnameOnGradient.copy(alpha = 0.68f)
                                    )
                                    val selectedIconTint = MaterialTheme.colorScheme.onSecondaryContainer
                                    val unselectedIconTint = SalnameOnGradient.copy(alpha = 0.68f)

                                    NavigationBarItem(
                                        selected = isCalendarSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.CALENDAR) },
                                        icon = {
                                            VectorCalendarIcon(
                                                modifier = Modifier.size(24.dp),
                                                tint = if (isCalendarSelected) selectedIconTint else unselectedIconTint,
                                                dayNumber = todayDayText
                                            )
                                        },
                                        label = {
                                            Text(
                                                tabCalendarText,
                                                fontWeight = if (isCalendarSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = navColors
                                    )
                                    NavigationBarItem(
                                        selected = isConverterSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.CONVERTER) },
                                        icon = {
                                            VectorConverterIcon(
                                                tint = if (isConverterSelected) selectedIconTint else unselectedIconTint
                                            )
                                        },
                                        label = {
                                            Text(
                                                tabConverterText,
                                                fontWeight = if (isConverterSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = navColors
                                    )
                                    NavigationBarItem(
                                        selected = showCompassDialog,
                                        onClick = { showCompassDialog = true },
                                        icon = {
                                            VectorCompassIcon(
                                                modifier = Modifier.size(22.dp),
                                                tint = if (showCompassDialog) selectedIconTint else unselectedIconTint
                                            )
                                        },
                                        label = {
                                            Text(
                                                tabCompassText,
                                                fontWeight = if (showCompassDialog) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = navColors
                                    )
                                    NavigationBarItem(
                                        selected = isEventsSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.EVENTS) },
                                        icon = {
                                            VectorEventsIcon(
                                                tint = if (isEventsSelected) selectedIconTint else unselectedIconTint
                                            )
                                        },
                                        label = {
                                            Text(
                                                tabEventsText,
                                                fontWeight = if (isEventsSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = navColors
                                    )
                                }
                            }
                        ) { innerPadding ->
                            when (uiState.selectedTab) {
                                AppNavigationTab.CALENDAR -> {
                                    CalendarScreen(
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        modifier = Modifier.padding(innerPadding),
                                        onPrayerSettingsClick = { showPrayerSettingsDialog = true },
                                        onRequestPrayerLocation = triggerGpsRefresh
                                    )
                                }
                                AppNavigationTab.CONVERTER -> {
                                    DateConverterScreen(
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                                AppNavigationTab.EVENTS -> {
                                    EventsListScreen(
                                        uiState = uiState,
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                            }
                        }

                        if (showLanguageDialog) {
                            LanguageSettingsDialog(
                                currentLanguage = lang,
                                onLanguageSelected = { selectedLang ->
                                    viewModel.setAppLanguage(selectedLang)
                                },
                                onDismiss = { showLanguageDialog = false }
                            )
                        }

                        if (showThemeDialog) {
                            ThemeSettingsDialog(
                                currentLanguage = lang,
                                themeMode = uiState.themeMode,
                                onThemeModeSelected = { mode -> viewModel.setThemeMode(mode) },
                                onDismiss = { showThemeDialog = false }
                            )
                        }

                        if (showCalendarSettingsDialog) {
                            CalendarSettingsDialog(
                                currentLanguage = lang,
                                activeCalendar = uiState.activeCalendar,
                                firstDayOfWeek = uiState.firstDayOfWeek,
                                weekendDays = uiState.weekendDays,
                                showDiDirokeDeIro = uiState.showDiDirokeDeIro,
                                hijriOffsetDays = uiState.hijriOffsetDays,
                                onSave = { activeCalendar, firstDayOfWeek, weekendDays, showDiDirokeDeIro, hijriOffsetDays ->
                                    viewModel.setHijriOffset(hijriOffsetDays)
                                    viewModel.updateCalendarSettings(
                                        activeCalendar = activeCalendar,
                                        firstDayOfWeek = firstDayOfWeek,
                                        weekendDays = weekendDays,
                                        showDiDirokeDeIro = showDiDirokeDeIro
                                    )
                                    showCalendarSettingsDialog = false
                                },
                                onDismiss = { showCalendarSettingsDialog = false }
                            )
                        }

                        if (showWidgetSettingsDialog) {
                            WidgetSettingsDialog(
                                currentLanguage = lang,
                                showEvent = uiState.widgetShowEvent,
                                showHistory = uiState.widgetShowHistory,
                                showClock = uiState.widgetShowClock,
                                showPrayerTimes = uiState.widgetShowPrayerTimes,
                                eventType = uiState.widgetEventType,
                                primaryCalendar = uiState.widgetPrimaryCalendar,
                                transparency = uiState.widgetTransparency,
                                textSize = uiState.widgetTextSize,
                                isCentered = uiState.isWidgetCentered,
                                onAddWidget = { kind ->
                                    if (kind == WidgetKind.PRAYER_TIMES && uiState.prayerCityName.isBlank()) {
                                        showWidgetSettingsDialog = false
                                        pendingPrayerAction = PrayerPendingAction.ADD_PRAYER_WIDGET
                                        prayerLocationError = null
                                        showPrayerCityDialog = true
                                    } else {
                                        requestPinWidget(context, lang, kind)
                                    }
                                },
                                onSave = { ev, hist, clock, pTimes, evType, pri, trans, size, centered ->
                                    viewModel.updateWidgetSettings(ev, hist, clock, pTimes, evType, pri, trans, size, centered)
                                },
                                onDismiss = { showWidgetSettingsDialog = false }
                            )
                        }

                        if (showNotificationSettingsDialog) {
                            NotificationSettingsDialog(
                                currentLanguage = lang,
                                enabled = uiState.notificationEnabled,
                                showEvent = uiState.notificationShowEvent,
                                primaryCalendar = uiState.notificationPrimaryCalendar,
                                showKurdish = uiState.notificationShowKurdish,
                                showPersian = uiState.notificationShowPersian,
                                showGregorian = uiState.notificationShowGregorian,
                                showHijri = uiState.notificationShowHijri,
                                onSave = { en, ev, pri, k, p, g, h ->
                                    viewModel.updateNotificationSettings(en, ev, pri, k, p, g, h)
                                },
                                onDismiss = { showNotificationSettingsDialog = false }
                            )
                        }

                        if (showPrayerSettingsDialog) {
                            PrayerSettingsDialog(
                                currentLanguage = lang,
                                isEnabled = uiState.prayerTimesEnabled,
                                autoGps = uiState.prayerAutoGps,
                                cityName = uiState.prayerCityName,
                                isUpdatingLocation = uiState.isUpdatingLocation,
                                prayerTimes = uiState.prayerTimes,
                                fajrOffset = uiState.prayerFajrOffset,
                                dhuhrOffset = uiState.prayerDhuhrOffset,
                                asrOffset = uiState.prayerAsrOffset,
                                maghribOffset = uiState.prayerMaghribOffset,
                                ishaOffset = uiState.prayerIshaOffset,
                                onSave = { enabled, autoGps, fajr, dhuhr, asr, maghrib, isha ->
                                    if (enabled && uiState.prayerCityName.isBlank()) {
                                        showPrayerSettingsDialog = false
                                        pendingPrayerAction = PrayerPendingAction.ENABLE_AND_OPEN_SETTINGS
                                        prayerLocationError = null
                                        showPrayerCityDialog = true
                                    } else {
                                        viewModel.updatePrayerSettings(
                                            enabled = enabled,
                                            autoGps = autoGps,
                                            fajrOffset = fajr,
                                            dhuhrOffset = dhuhr,
                                            asrOffset = asr,
                                            maghribOffset = maghrib,
                                            ishaOffset = isha
                                        )
                                    }
                                },
                                onEnableWithoutCity = {
                                    showPrayerSettingsDialog = false
                                    pendingPrayerAction = PrayerPendingAction.ENABLE_AND_OPEN_SETTINGS
                                    prayerLocationError = null
                                    showPrayerCityDialog = true
                                },
                                onCityClick = {
                                    prayerLocationError = null
                                    showPrayerCityDialog = true
                                },
                                onRefreshGpsClick = triggerGpsRefresh,
                                onDismiss = { showPrayerSettingsDialog = false }
                            )
                        }

                        if (showPrayerCityDialog) {
                            PrayerCityDialog(
                                currentLanguage = lang,
                                currentCity = uiState.prayerCityName,
                                isUpdatingLocation = uiState.isUpdatingLocation,
                                locationError = prayerLocationError,
                                onRequestLocation = {
                                    prayerLocationError = null
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onCitySelected = { city ->
                                    viewModel.selectPrayerCity(
                                        cityName = city.name,
                                        latitude = city.latitude,
                                        longitude = city.longitude,
                                        autoGps = false
                                    )
                                    prayerLocationError = null
                                    showPrayerCityDialog = false
                                },
                                onDismiss = {
                                    prayerLocationError = null
                                    pendingPrayerAction = null
                                    showPrayerCityDialog = false
                                }
                            )
                        }

                        if (showCompassDialog) {
                            CompassDialog(
                                currentLanguage = lang,
                                latitude = uiState.prayerLatitude,
                                longitude = uiState.prayerLongitude,
                                cityName = uiState.prayerCityName,
                                isUpdatingLocation = uiState.isUpdatingLocation,
                                onFetchGpsLocation = {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED ||
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        prayerLocationError = null
                                        viewModel.fetchGpsLocation { success ->
                                            if (!success) {
                                                val error = locationErrorMessage(lang, permissionDenied = false)
                                                prayerLocationError = error
                                                if (!showPrayerCityDialog) {
                                                    SalnameToast.show(context, error)
                                                }
                                            }
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                onDismiss = { showCompassDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
}

private enum class PrayerPendingAction {
    ENABLE_AND_OPEN_SETTINGS,
    ADD_PRAYER_WIDGET
}

private fun openPlayStoreRating(context: Context) {
    val packageName = context.packageName
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=$packageName")
    )
    try {
        context.startActivity(marketIntent)
    } catch (_: ActivityNotFoundException) {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        )
        try {
            context.startActivity(webIntent)
        } catch (_: ActivityNotFoundException) {
            SalnameToast.show(context, "Google Play")
        }
    }
}

private fun requestPinWidget(context: Context, lang: AppLanguage, kind: WidgetKind) {
    val providerClass = when (kind) {
        WidgetKind.CALENDAR -> SalnameWidgetProvider::class.java
        WidgetKind.TRANSPARENT_CALENDAR -> TransparentSalnameWidgetProvider::class.java
        WidgetKind.PRAYER_TIMES -> PrayerTimesWidgetProvider::class.java
        WidgetKind.SMALL_DATE -> SmallDateWidgetProvider::class.java
    }
    val appWidgetManager = AppWidgetManager.getInstance(context)
    var requested = false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        appWidgetManager.isRequestPinAppWidgetSupported
    ) {
        requested = try {
            appWidgetManager.requestPinAppWidget(
                ComponentName(context, providerClass),
                null,
                null
            )
        } catch (_: Exception) {
            false
        }
    }
    if (requested) {
        val successMessage = when (lang) {
            AppLanguage.KURMANJI -> "Wîcet bi serkeftî hate çalak kirin."
            AppLanguage.SORANI -> "ویجت بە سەرکەوتوویی چالاک کرا."
            AppLanguage.PERSIAN -> "ویجت با موفقیت فعال شد."
            AppLanguage.TURKISH -> "Widget başarıyla etkinleştirildi."
        }
        SalnameToast.show(context, successMessage)
    } else {
        val message = when (lang) {
            AppLanguage.KURMANJI ->
                "Amûra te piştgirî nade zêdekirina wîcetê. Ji kerema xwe wîcetê ji rûpela sereke zêde bike."
            AppLanguage.SORANI ->
                "ئامێرەکەت پشتگیری زیادکردنی ویجت ناکات. تکایە ویجتەکە لە پەڕەی سەرەکی زیاد بکە."
            AppLanguage.PERSIAN ->
                "دستگاه شما از افزودن خودکار ویجت پشتیبانی نمی‌کند. لطفاً ویجت را از صفحه اصلی اضافه کنید."
            AppLanguage.TURKISH ->
                "Cihazınız widget eklemeyi desteklemiyor. Lütfen widget'ı ana ekrandan ekleyin."
        }
        SalnameToast.show(context, message, isLong = true)
    }
}

private fun locationErrorMessage(lang: AppLanguage, permissionDenied: Boolean): String {
    return if (permissionDenied) {
        when (lang) {
            AppLanguage.KURMANJI ->
                "Destûra cihê nayê dayîn. Ji kerema xwe destûrê bide an jî bajarî bi destan hilbijêre."
            AppLanguage.SORANI ->
                "مۆڵەتی شوێن نەدرا. تکایە مۆڵەت بدە یان بە دەستی شار هەڵبژێرە."
            AppLanguage.PERSIAN ->
                "دسترسی موقعیت مکانی داده نشد. لطفاً اجازه دهید یا شهر را دستی انتخاب کنید."
            AppLanguage.TURKISH ->
                "Konum izni verilmedi. Lütfen izin verin veya şehri elle seçin."
        }
    } else {
        when (lang) {
            AppLanguage.KURMANJI ->
                "Cih nayê dîtin. Ji kerema xwe dîsa biceribîne an jî bajarî bi destan hilbijêre."
            AppLanguage.SORANI ->
                "شوێن نەدۆزرایەوە. تکایە دووبارە هەوڵ بدە یان بە دەستی شار هەڵبژێرە."
            AppLanguage.PERSIAN ->
                "موقعیت مکانی دریافت نشد. لطفاً دوباره تلاش کنید یا شهر را دستی انتخاب کنید."
            AppLanguage.TURKISH ->
                "Konum alınamadı. Lütfen tekrar deneyin veya şehri elle seçin."
        }
    }
}
