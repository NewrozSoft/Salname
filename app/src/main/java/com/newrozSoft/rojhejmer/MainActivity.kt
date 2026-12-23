package com.newrozSoft.rojhejmer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import com.newrozSoft.rojhejmer.ui.CalendarViewModel
import com.newrozSoft.rojhejmer.ui.screens.MainAppScreen
import com.newrozSoft.rojhejmer.widget.PrayerTimesWidgetProvider
import com.newrozSoft.rojhejmer.widget.SalnameWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val calendarViewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainAppScreen(viewModel = calendarViewModel)
        }
        lifecycleScope.launch(Dispatchers.Default) {
            SalnameWidgetProvider.updateAllWidgets(this@MainActivity)
            PrayerTimesWidgetProvider.updateAllWidgets(this@MainActivity)
            SalnameNotificationManager.updateNotification(this@MainActivity)
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.Default) {
            SalnameWidgetProvider.updateAllWidgets(this@MainActivity)
            PrayerTimesWidgetProvider.updateAllWidgets(this@MainActivity)
            SalnameNotificationManager.updateNotification(this@MainActivity)
        }
    }
}
