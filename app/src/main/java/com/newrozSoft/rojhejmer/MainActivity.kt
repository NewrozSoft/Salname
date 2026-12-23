package com.newrozSoft.rojhejmer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.screens.MainAppScreen
import com.newrozSoft.rojhejmer.widget.PrayerTimesWidgetProvider
import com.newrozSoft.rojhejmer.widget.SalnameWidgetProvider

class MainActivity : ComponentActivity() {

    private val calendarViewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SalnameWidgetProvider.updateAllWidgets(this)
        PrayerTimesWidgetProvider.updateAllWidgets(this)
        SalnameNotificationManager.updateNotification(this)
        setContent {
            MainAppScreen(viewModel = calendarViewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        SalnameWidgetProvider.updateAllWidgets(this)
        PrayerTimesWidgetProvider.updateAllWidgets(this)
        SalnameNotificationManager.updateNotification(this)
    }
}
