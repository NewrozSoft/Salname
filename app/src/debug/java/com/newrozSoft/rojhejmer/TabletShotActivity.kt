package com.newrozSoft.rojhejmer

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.newrozSoft.rojhejmer.ui.AppNavigationTab
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.screens.CompassDialog
import com.newrozSoft.rojhejmer.ui.screens.MainAppScreen
import kotlinx.coroutines.delay

class TabletShotActivity : ComponentActivity() {
    private val calendarViewModel: CalendarViewModel by viewModels()
    private var restoreDarkTheme: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.BLACK
        window.navigationBarColor = AndroidColor.BLACK
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val screen = intent.getStringExtra("screen") ?: "calendar"
        val wantDark = intent.getBooleanExtra("dark", false)
        calendarViewModel.setDarkTheme(wantDark)
        when (screen) {
            "converter" -> calendarViewModel.selectTab(AppNavigationTab.CONVERTER)
            "events" -> calendarViewModel.selectTab(AppNavigationTab.EVENTS)
            else -> calendarViewModel.selectTab(AppNavigationTab.CALENDAR)
        }

        setContent {
            val baseConfig = LocalConfiguration.current
            val tabletConfig = remember(baseConfig) {
                Configuration(baseConfig).apply {
                    screenWidthDp = 1280
                    screenHeightDp = 720
                    smallestScreenWidthDp = 720
                    orientation = Configuration.ORIENTATION_LANDSCAPE
                    densityDpi = 240
                    fontScale = 1f
                }
            }
            // Safety: restore the user's theme preference shortly after the screenshot is taken.
            LaunchedEffect(Unit) {
                if (restoreDarkTheme != null) {
                    delay(11000)
                    restoreDarkTheme?.let {
                        calendarViewModel.setDarkTheme(it)
                        restoreDarkTheme = null
                    }
                }
            }
            CompositionLocalProvider(
                LocalConfiguration provides tabletConfig,
                LocalDensity provides Density(density = 1.5f, fontScale = 1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.requiredSize(width = 1280.dp, height = 720.dp)) {
                        MainAppScreen(viewModel = calendarViewModel)
                        if (screen == "compass") {
                            var showCompass by remember { mutableStateOf(false) }
                            val state by calendarViewModel.uiState.collectAsState()
                            LaunchedEffect(Unit) {
                                delay(7500)
                                showCompass = true
                            }
                            if (showCompass) {
                                CompassDialog(
                                    currentLanguage = state.currentLanguage,
                                    latitude = 36.1911,
                                    longitude = 44.0092,
                                    cityName = "Hewlêr",
                                    isUpdatingLocation = false,
                                    onFetchGpsLocation = null,
                                    onDismiss = { showCompass = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        restoreDarkTheme?.let { calendarViewModel.setDarkTheme(it) }
        restoreDarkTheme = null
        super.onDestroy()
    }
}
