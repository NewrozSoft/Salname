package com.newrozSoft.rojhejmer.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PrayerLocationManager
import com.newrozSoft.rojhejmer.data.PrayerTimes
import com.newrozSoft.rojhejmer.data.PrayerTimesCalculator
import com.newrozSoft.rojhejmer.data.PrayerTimesDatabaseHelper
import com.newrozSoft.rojhejmer.data.PrayerType
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerTimesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_REFRESH_GPS) {
            val locationManager = PrayerLocationManager(context.applicationContext)
            if (locationManager.hasLocationPermission()) {
                locationManager.fetchCurrentLocation { result ->
                    if (result != null) {
                        val prefs = PreferencesManager(context.applicationContext)
                        val cityName = result.cityName.ifBlank {
                            String.format(Locale.US, "%.2f, %.2f", result.latitude, result.longitude)
                        }
                        prefs.prayerCityName = cityName
                        prefs.prayerLatitude = result.latitude
                        prefs.prayerLongitude = result.longitude
                        prefs.isPrayerAutoGps = true

                        val msg = AppLocalization.getGpsSuccessMessage(cityName, prefs.language)
                        android.widget.Toast.makeText(context.applicationContext, msg, android.widget.Toast.LENGTH_SHORT).show()

                        updateAllWidgets(context.applicationContext)
                        SalnameWidgetProvider.updateAllWidgets(context.applicationContext)
                    }
                }
            } else {
                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                context.startActivity(openIntent)
            }
        } else if (action == ACTION_COUNTDOWN_TICK || action == Intent.ACTION_TIME_TICK) {
            updateCountdownViews(context)
            scheduleCountdownTick(context)
        } else if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            action == ACTION_REFRESH_TIMER
        ) {
            updateAllWidgets(context)
            SalnameWidgetProvider.scheduleClockTick(context)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        SalnameWidgetProvider.scheduleClockTick(context)
        scheduleCountdownTick(context)
    }

    companion object {
        private const val ACTION_REFRESH_TIMER =
            "com.newrozSoft.rojhejmer.action.REFRESH_PRAYER_TIMER"
        private const val TIMER_ALARM_REQUEST_CODE = 2001
        private const val ACTION_REFRESH_GPS =
            "com.newrozSoft.rojhejmer.action.REFRESH_PRAYER_GPS"
        private const val GPS_REFRESH_REQUEST_CODE = 2002
        private const val ACTION_COUNTDOWN_TICK =
            "com.newrozSoft.rojhejmer.action.COUNTDOWN_TICK"
        private const val COUNTDOWN_TICK_REQUEST_CODE = 3004
        private const val WIDGET_STATE_PREFS = "salname_prayer_widget_state"
        private const val KEY_NEXT_PRAYER_TARGET_MS = "next_prayer_target_ms"

        private fun usesLatinDigits(): Boolean {
            return try {
                val systemLocale = Resources.getSystem().configuration.locales[0]
                DecimalFormatSymbols.getInstance(systemLocale).zeroDigit == '0'
            } catch (_: Exception) {
                true
            }
        }

        private fun saveNextPrayerTarget(context: Context, targetMs: Long) {
            try {
                context.applicationContext
                    .getSharedPreferences(WIDGET_STATE_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_NEXT_PRAYER_TARGET_MS, targetMs)
                    .apply()
            } catch (_: Exception) {
            }
        }

        private fun formatCountdownText(remainingMillis: Long): String {
            val totalSeconds = remainingMillis.coerceAtLeast(0L) / 1000L
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            val timeText = if (hours > 0L) {
                String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(Locale.US, "%02d:%02d", minutes, seconds)
            }
            return "⏳ $timeText"
        }

        /**
         * Lightweight partial update of the countdown text only, using Latin digits
         * independent of the device locale.
         */
        fun updateCountdownViews(context: Context) {
            val appContext = context.applicationContext
            try {
                val targetMs = appContext
                    .getSharedPreferences(WIDGET_STATE_PREFS, Context.MODE_PRIVATE)
                    .getLong(KEY_NEXT_PRAYER_TARGET_MS, 0L)
                if (targetMs <= 0L) return

                val appWidgetManager = AppWidgetManager.getInstance(appContext)
                val ids = appWidgetManager.getAppWidgetIds(
                    ComponentName(appContext, PrayerTimesWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return

                val text = formatCountdownText(targetMs - System.currentTimeMillis())
                for (id in ids) {
                    try {
                        val partial = RemoteViews(appContext.packageName, R.layout.widget_prayer_times)
                        partial.setTextViewText(R.id.widget_prayer_timer_countdown_latin, text)
                        appWidgetManager.partiallyUpdateAppWidget(id, partial)
                    } catch (_: Exception) {
                    }
                }
            } catch (_: Exception) {
            }
        }

        fun scheduleCountdownTick(context: Context) {
            val appContext = context.applicationContext
            val alarmManager =
                appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(appContext, PrayerTimesWidgetProvider::class.java).apply {
                action = ACTION_COUNTDOWN_TICK
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                COUNTDOWN_TICK_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val hasPrayerWidgets = appWidgetManager.getAppWidgetIds(
                ComponentName(appContext, PrayerTimesWidgetProvider::class.java)
            ).isNotEmpty()

            if (!hasPrayerWidgets || usesLatinDigits()) {
                try {
                    alarmManager.cancel(pendingIntent)
                } catch (_: Exception) {
                }
                return
            }

            val nextSecond = ((System.currentTimeMillis() / 1000L) + 1L) * 1000L + 60L
            try {
                val canUseExact = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    alarmManager.canScheduleExactAlarms()
                } else {
                    true
                }
                if (canUseExact) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextSecond,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextSecond,
                        pendingIntent
                    )
                }
            } catch (_: Exception) {
                try {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextSecond,
                        pendingIntent
                    )
                } catch (_: Exception) {
                }
            }
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, PrayerTimesWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (id in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, id)
            }
            scheduleCountdownTick(context)
        }

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            try {
                val prefs = PreferencesManager(context)
                val lang = prefs.language

            val cal = Calendar.getInstance()
            val gYear = cal.get(Calendar.YEAR)
            val gMonth = cal.get(Calendar.MONTH) + 1
            val gDay = cal.get(Calendar.DAY_OF_MONTH)
            val currentTime = Date()

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)

            // Follow the selected app language, not the device locale, for RTL/LTR.
            views.setInt(
                R.id.widget_prayer_root,
                "setLayoutDirection",
                if (lang.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            )

            // Dynamic background with rounded golden border (22:66 aspect ratio: 660x220)
            val bgBitmap = createWidgetBackgroundBitmap(660, 220, prefs.widgetTransparency, prefs.widgetColorTheme)
            views.setImageViewBitmap(R.id.widget_prayer_bg, bgBitmap)
            views.setLong(R.id.widget_prayer_bg, "setTag", System.currentTimeMillis())

            val grav = if (prefs.isWidgetCentered) android.view.Gravity.CENTER else (if (lang.isRtl) android.view.Gravity.RIGHT else android.view.Gravity.LEFT)
            views.setInt(R.id.widget_prayer_title, "setGravity", grav)
            views.setInt(R.id.widget_prayer_date, "setGravity", grav)
            views.setInt(R.id.widget_prayer_city, "setGravity", grav)

            // Top Bar
            val titleText = AppLocalization.getPrayerTimesTitle(lang)
            views.setTextViewText(R.id.widget_prayer_title, titleText)

            // Today's primary date with weekday, centered below the prayer times
            val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)
            val dowName = AppLocalization.getDayOfWeekName(today.dayOfWeek, lang)
            val digitType = DigitType.LATIN
            val mainDateText = when (prefs.widgetPrimaryCalendar) {
                ActiveCalendarType.KURDISH -> AppLocalization.formatKurdishDate(
                    today.kurdishDate.day, today.kurdishDate.month, today.kurdishDate.year,
                    digitType, lang, showType = false
                )
                ActiveCalendarType.PERSIAN -> AppLocalization.formatPersianDate(
                    today.persianDate.day, today.persianDate.month, today.persianDate.year,
                    digitType, lang, showType = false
                )
                ActiveCalendarType.GREGORIAN -> AppLocalization.formatGregorianDate(
                    today.gregorianDate.day, today.gregorianDate.month, today.gregorianDate.year,
                    digitType, lang, showType = false
                )
            }
            val dateSeparator = if (lang.isRtl) "، " else ", "
            views.setTextViewText(R.id.widget_prayer_date, "$dowName$dateSeparator$mainDateText")

            // Click pending intent to launch MainActivity
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_prayer_root, pendingIntent)

            // Click pending intent for GPS refresh button
            val gpsIntent = Intent(context, PrayerTimesWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_GPS
            }
            val gpsPendingIntent = PendingIntent.getBroadcast(
                context,
                GPS_REFRESH_REQUEST_CODE,
                gpsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_prayer_refresh_gps, gpsPendingIntent)

            // 6 Prayer Times Items
            val items = listOf(
                Triple(PrayerType.FAJR, R.id.widget_prayer_item_fajr, Pair(R.id.widget_prayer_name_fajr, R.id.widget_prayer_time_fajr)),
                Triple(PrayerType.SUNRISE, R.id.widget_prayer_item_sunrise, Pair(R.id.widget_prayer_name_sunrise, R.id.widget_prayer_time_sunrise)),
                Triple(PrayerType.DHUHR, R.id.widget_prayer_item_dhuhr, Pair(R.id.widget_prayer_name_dhuhr, R.id.widget_prayer_time_dhuhr)),
                Triple(PrayerType.ASR, R.id.widget_prayer_item_asr, Pair(R.id.widget_prayer_name_asr, R.id.widget_prayer_time_asr)),
                Triple(PrayerType.MAGHRIB, R.id.widget_prayer_item_maghrib, Pair(R.id.widget_prayer_name_maghrib, R.id.widget_prayer_time_maghrib)),
                Triple(PrayerType.ISHA, R.id.widget_prayer_item_isha, Pair(R.id.widget_prayer_name_isha, R.id.widget_prayer_time_isha))
            )

            // No city selected yet: show a friendly prompt instead of wrong 0,0 times.
            if (!prefs.hasPrayerCity) {
                val selectCityText = when (lang) {
                    com.newrozSoft.rojhejmer.data.AppLanguage.KURMANJI -> "Bajar hilbijêre"
                    com.newrozSoft.rojhejmer.data.AppLanguage.SORANI -> "شار هەڵبژێرە"
                    com.newrozSoft.rojhejmer.data.AppLanguage.PERSIAN -> "شهر را انتخاب کنید"
                    com.newrozSoft.rojhejmer.data.AppLanguage.TURKISH -> "Şehir seçin"
                }
                views.setTextViewText(R.id.widget_prayer_city, "📍 $selectCityText")
                views.setViewVisibility(R.id.widget_prayer_timer_badge, View.GONE)
                for ((type, containerId, textIds) in items) {
                    views.setTextViewText(textIds.first, AppLocalization.getPrayerName(type, lang))
                    views.setTextViewText(textIds.second, "--:--")
                    views.setInt(
                        containerId,
                        "setBackgroundResource",
                        R.drawable.widget_prayer_item_normal_bg
                    )
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            }

            val lat = prefs.prayerLatitude
            val lng = prefs.prayerLongitude
            val cityName = prefs.prayerCityName
            val calcMethod = prefs.prayerCalculationMethod
            val asrMethod = prefs.prayerAsrMethod

            val tzOffsetHours = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3600000.0

            val dateString = String.format(Locale.US, "%02d-%02d", gMonth, gDay)
            val dbHelper = PrayerTimesDatabaseHelper.getInstance(context)
            val dbTimes = dbHelper.getPrayerTimesForLocation(lat, lng, dateString)

            val fajrOffset = prefs.prayerFajrOffset
            val dhuhrOffset = prefs.prayerDhuhrOffset
            val asrOffset = prefs.prayerAsrOffset
            val maghribOffset = prefs.prayerMaghribOffset
            val ishaOffset = prefs.prayerIshaOffset

            val prayerTimes = if (dbTimes != null) {
                PrayerTimes(
                    fajr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.fajr, fajrOffset),
                    sunrise = dbTimes.sunrise,
                    dhuhr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.dhuhr, dhuhrOffset),
                    asr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.asr, asrOffset),
                    maghrib = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.maghrib, maghribOffset),
                    isha = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.isha, ishaOffset),
                    fajrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.fajr, fajrOffset),
                    sunriseDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.sunrise, 0),
                    dhuhrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.dhuhr, dhuhrOffset),
                    asrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.asr, asrOffset),
                    maghribDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.maghrib, maghribOffset),
                    ishaDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.isha, ishaOffset)
                )
            } else {
                PrayerTimesCalculator.calculatePrayerTimes(
                    year = gYear,
                    month = gMonth,
                    day = gDay,
                    latitude = lat,
                    longitude = lng,
                    timeZoneOffsetHours = tzOffsetHours,
                    method = calcMethod,
                    asrMethod = asrMethod,
                    fajrOffsetMinutes = fajrOffset,
                    dhuhrOffsetMinutes = dhuhrOffset,
                    asrOffsetMinutes = asrOffset,
                    maghribOffsetMinutes = maghribOffset,
                    ishaOffsetMinutes = ishaOffset
                )
            }

            val nextInfo = PrayerTimesCalculator.getNextPrayerInfo(prayerTimes, currentTime)

            views.setViewVisibility(R.id.widget_prayer_timer_badge, View.VISIBLE)
            views.setTextViewText(R.id.widget_prayer_city, "📍 $cityName")

            // Timer Badge: native Chronometer when system uses Latin digits, otherwise
            // a Latin-digit TextView refreshed every second by our own countdown alarm.
            val nextPrayerName = AppLocalization.getPrayerName(nextInfo.nextPrayer, lang)
            views.setTextViewText(R.id.widget_prayer_timer_name, nextPrayerName)
            saveNextPrayerTarget(context, System.currentTimeMillis() + nextInfo.timeRemainingMillis.coerceAtLeast(0L))
            if (usesLatinDigits()) {
                views.setViewVisibility(R.id.widget_prayer_timer_countdown, View.VISIBLE)
                views.setViewVisibility(R.id.widget_prayer_timer_countdown_latin, View.GONE)
                val countdownBase = SystemClock.elapsedRealtime() + nextInfo.timeRemainingMillis.coerceAtLeast(0L)
                views.setChronometer(
                    R.id.widget_prayer_timer_countdown,
                    countdownBase,
                    "⏳ %s",
                    true
                )
                views.setChronometerCountDown(R.id.widget_prayer_timer_countdown, true)
            } else {
                views.setViewVisibility(R.id.widget_prayer_timer_countdown, View.GONE)
                views.setViewVisibility(R.id.widget_prayer_timer_countdown_latin, View.VISIBLE)
                views.setTextViewText(
                    R.id.widget_prayer_timer_countdown_latin,
                    formatCountdownText(nextInfo.timeRemainingMillis)
                )
            }
            scheduleTimerRefresh(context, nextInfo.timeRemainingMillis)

            for ((type, containerId, textIds) in items) {
                val pName = AppLocalization.getPrayerName(type, lang)
                val pTime = when (type) {
                    PrayerType.FAJR -> prayerTimes.fajr
                    PrayerType.SUNRISE -> prayerTimes.sunrise
                    PrayerType.DHUHR -> prayerTimes.dhuhr
                    PrayerType.ASR -> prayerTimes.asr
                    PrayerType.MAGHRIB -> prayerTimes.maghrib
                    PrayerType.ISHA -> prayerTimes.isha
                }

                views.setTextViewText(textIds.first, pName)
                views.setTextViewText(textIds.second, pTime)

                val isNext = (type == nextInfo.nextPrayer)
                val bgRes = if (isNext) R.drawable.widget_prayer_item_highlighted_bg else R.drawable.widget_prayer_item_normal_bg
                views.setInt(containerId, "setBackgroundResource", bgRes)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        private fun scheduleTimerRefresh(context: Context, remainingMillis: Long) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, PrayerTimesWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_TIMER
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                TIMER_ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAtMillis = System.currentTimeMillis() + remainingMillis.coerceAtLeast(0L) + 1000L
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }

        private fun createWidgetBackgroundBitmap(width: Int, height: Int, transparencyPercent: Int, colorTheme: com.newrozSoft.rojhejmer.data.WidgetColorTheme): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val alpha = ((100 - transparencyPercent.coerceIn(0, 100)) * 255 / 100).coerceIn(0, 255)
            val rx = 14f
            val rect = RectF(4f, 4f, width - 4f, height - 4f)

            if (alpha > 0) {
                val bgR = (colorTheme.backgroundColor shr 16) and 0xFF
                val bgG = (colorTheme.backgroundColor shr 8) and 0xFF
                val bgB = colorTheme.backgroundColor and 0xFF
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alpha, bgR, bgG, bgB)
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(rect, rx, rx, bgPaint)
            }

            val strokeAlpha = alpha.coerceAtLeast(140).coerceIn(140, 255)
            val borderR = (colorTheme.borderColor shr 16) and 0xFF
            val borderG = (colorTheme.borderColor shr 8) and 0xFF
            val borderB = colorTheme.borderColor and 0xFF
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(strokeAlpha, borderR, borderG, borderB)
                style = Paint.Style.STROKE
                strokeWidth = 1.75f
            }
            canvas.drawRoundRect(rect, rx, rx, strokePaint)

            return bitmap
        }
    }
}