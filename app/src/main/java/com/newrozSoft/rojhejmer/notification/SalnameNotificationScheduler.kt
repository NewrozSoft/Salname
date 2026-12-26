package com.newrozSoft.rojhejmer.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Schedules a daily refresh just after local midnight so the ongoing date
 * notification (and widgets) update even when the app is not opened and the
 * implicit ACTION_DATE_CHANGED broadcast is not delivered.
 */
object SalnameNotificationScheduler {

    const val ACTION_DAILY_REFRESH =
        "com.newrozSoft.rojhejmer.action.DAILY_NOTIFICATION_REFRESH"

    private const val REQUEST_CODE_DAILY_REFRESH = 3001
    private const val MIDNIGHT_OFFSET_SECONDS = 2

    fun scheduleNext(context: Context) {
        val appContext = context.applicationContext
        val alarmManager =
            appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(appContext)
        val triggerAtMillis = nextMidnightMillis()

        try {
            val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: Exception) {
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } catch (_: Exception) {
            }
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val alarmManager =
            appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            alarmManager.cancel(buildPendingIntent(appContext))
        } catch (_: Exception) {
        }
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SalnameDailyRefreshReceiver::class.java).apply {
            action = ACTION_DAILY_REFRESH
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_REFRESH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun nextMidnightMillis(): Long {
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, MIDNIGHT_OFFSET_SECONDS)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis
    }
}
