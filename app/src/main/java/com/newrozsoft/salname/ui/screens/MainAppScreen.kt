package com.newrozsoft.salname.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozsoft.salname.data.AppLocalization
import com.newrozsoft.salname.ui.AppNavigationTab
import com.newrozsoft.salname.ui.CalendarViewModel
import com.newrozsoft.salname.ui.components.KurdishSunLogo
import com.newrozsoft.salname.ui.components.VectorCalendarIcon
import com.newrozsoft.salname.ui.components.VectorConverterIcon
import com.newrozsoft.salname.ui.components.VectorEventsIcon
import com.newrozsoft.salname.ui.theme.SalnameTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: CalendarViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val lang = uiState.currentLanguage
    val layoutDir = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    SalnameTheme {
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

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        KurdishSunLogo(
                                            modifier = Modifier.size(28.dp),
                                            sunColor = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = appTitle,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                },
                                actions = {
                                    // Quick Language Switcher Button
                                    FilterChip(
                                        selected = true,
                                        onClick = { viewModel.toggleLanguageDialect() },
                                        label = { Text(lang.nativeName, fontWeight = FontWeight.Bold) }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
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
                }
            }
        }
    }
}
