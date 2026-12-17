package com.newrozSoft.rojhejmer.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.ui.AppNavigationTab
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.components.VectorCalendarIcon
import com.newrozSoft.rojhejmer.ui.components.VectorConverterIcon
import com.newrozSoft.rojhejmer.ui.components.VectorEventsIcon
import com.newrozSoft.rojhejmer.ui.components.VectorMenuIcon
import com.newrozSoft.rojhejmer.ui.theme.SalnameTheme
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
    var showAboutDialog by remember { mutableStateOf(false) }
    var showCompassDialog by remember { mutableStateOf(false) }
    var headerMonth by remember { mutableIntStateOf(currentKurdishMonth()) }

    SalnameTheme(darkTheme = uiState.isDarkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (!uiState.isOnboardingCompleted) {
                    LanguageOnboardingScreen(
                        onLanguageSelected = { selectedLang ->
                            viewModel.completeOnboarding(selectedLang)
                        }
                    )
                } else {
                    val appTitle = AppLocalization.getAppTitle(lang)
                    val tabCalendarText = AppLocalization.getTabCalendar(lang)
                    val tabConverterText = AppLocalization.getTabConverter(lang)
                    val tabEventsText = AppLocalization.getTabEvents(lang)

                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = true,
                        drawerContent = {
                            AppDrawerContent(
                                lang = lang,
                                isDarkTheme = uiState.isDarkTheme,
                                appTitle = appTitle,
                                kurdishMonth = headerMonth,
                                onLanguageClick = {
                                    scope.launch { drawerState.close() }
                                    showLanguageDialog = true
                                },
                                onThemeClick = {
                                    scope.launch { drawerState.close() }
                                    showThemeDialog = true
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
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = appTitle,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                                    )
                                )
                            },
                            bottomBar = {
                                NavigationBar {
                                    val isCalendarSelected = uiState.selectedTab == AppNavigationTab.CALENDAR
                                    val isConverterSelected = uiState.selectedTab == AppNavigationTab.CONVERTER
                                    val isEventsSelected = uiState.selectedTab == AppNavigationTab.EVENTS

                                    NavigationBarItem(
                                        selected = isCalendarSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.CALENDAR) },
                                        icon = {
                                            VectorCalendarIcon(
                                                tint = if (isCalendarSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = { Text(tabCalendarText) }
                                    )
                                    NavigationBarItem(
                                        selected = isConverterSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.CONVERTER) },
                                        icon = {
                                            VectorConverterIcon(
                                                tint = if (isConverterSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = { Text(tabConverterText) }
                                    )
                                    NavigationBarItem(
                                        selected = isEventsSelected,
                                        onClick = { viewModel.selectTab(AppNavigationTab.EVENTS) },
                                        icon = {
                                            VectorEventsIcon(
                                                tint = if (isEventsSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = { Text(tabEventsText) }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            when (uiState.selectedTab) {
                                AppNavigationTab.CALENDAR -> {
                                    CalendarScreen(
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        modifier = Modifier.padding(innerPadding)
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
                                isDarkTheme = uiState.isDarkTheme,
                                onThemeSelected = { dark -> viewModel.setDarkTheme(dark) },
                                onDismiss = { showThemeDialog = false }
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
