package com.newrozSoft.rojhejmer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.newrozSoft.rojhejmer.widget.PrayerTimesWidgetProvider
import com.newrozSoft.rojhejmer.widget.SalnameWidgetProvider

/**
 * Refreshes the daily notification and widgets at midnight (via the alarm
 * scheduled by [SalnameNotificationScheduler]) and reschedules the alarm after
 * boot, time/date/timezone changes.
 */
class SalnameDailyRefreshReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        Thread({
            try {
                // updateNotification also schedules the next midnight alarm
                // (or cancels the alarm when the notification is disabled).
                SalnameNotificationManager.updateNotification(appContext)
                SalnameWidgetProvider.updateAllWidgets(appContext)
                PrayerTimesWidgetProvider.updateAllWidgets(appContext)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }, "SalnameDailyRefresh").start()
    }
}
