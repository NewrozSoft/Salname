package com.newrozSoft.rojhejmer.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.components.VectorEventsIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMenuIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMoonIcon
import com.newrozSoft.rojhejmer.ui.components.VectorThemeIcon
import com.newrozSoft.rojhejmer.ui.theme.NightBackgroundGradient
import com.newrozSoft.rojhejmer.ui.theme.SalnameOnGradient
import com.newrozSoft.rojhejmer.ui.theme.SalnameTheme
import com.newrozSoft.rojhejmer.ui.theme.dayBackgroundGradient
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

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showWidgetSettingsDialog by remember { mutableStateOf(false) }
    var showNotificationSettingsDialog by remember { mutableStateOf(false) }
    var showPrayerSettingsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showCompassDialog by remember { mutableStateOf(false) }
    var headerMonth by remember { mutableIntStateOf(currentKurdishMonth()) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isGranted) {
            viewModel.fetchGpsLocation()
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
                if (!uiState.isOnboardingCompleted) {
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
                                    showPrayerSettingsDialog = true
                                },
                                onConverterClick = {
                                    scope.launch { drawerState.close() }
                                    viewModel.selectTab(AppNavigationTab.CONVERTER)
                                },
                                onAboutClick = {
                                    scope.launch { drawerState.close() }
                                    showAboutDialog = true
                                },
                                onCompassClick = {
                                    scope.launch { drawerState.close() }
                                    showCompassDialog = true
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
                                        onPrayerSettingsClick = { showPrayerSettingsDialog = true }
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

                        if (showWidgetSettingsDialog) {
                            WidgetSettingsDialog(
                                currentLanguage = lang,
                                showEvent = uiState.widgetShowEvent,
                                showHistory = uiState.widgetShowHistory,
                                primaryCalendar = uiState.widgetPrimaryCalendar,
                                transparency = uiState.widgetTransparency,
                                textSize = uiState.widgetTextSize,
                                onSave = { ev, hist, pri, trans, size ->
                                    viewModel.updateWidgetSettings(ev, hist, pri, trans, size)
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
                                onSave = { enabled, autoGps ->
                                    viewModel.updatePrayerSettings(
                                        enabled = enabled,
                                        autoGps = autoGps
                                    )
                                },
                                onRefreshGpsClick = {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onDismiss = { showPrayerSettingsDialog = false }
                            )
                        }

                        if (showAboutDialog) {
                            AboutKurdishCalendarDialog(
                                currentLanguage = lang,
                                onDismiss = { showAboutDialog = false }
                            )
                        }

                        if (showCompassDialog) {
                            CompassDialog(
                                currentLanguage = lang,
                                onDismiss = { showCompassDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
