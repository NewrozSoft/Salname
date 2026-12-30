package com.newrozSoft.rojhejmer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.DiDirokeDeIroProvider
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import com.newrozSoft.rojhejmer.data.PrayerTimes
import com.newrozSoft.rojhejmer.data.PrayerTimesCalculator
import com.newrozSoft.rojhejmer.data.PrayerTimesDatabaseHelper
import com.newrozSoft.rojhejmer.data.PrayerType
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.data.WidgetEventType
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import java.util.Calendar
import java.util.Locale

class SalnameWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, transparent = false)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_CLOCK_TICK || action == Intent.ACTION_TIME_TICK) {
            updateClockViews(context)
            scheduleClockTick(context)
        } else if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == AppWidgetManager.ACTION_APPWIDGET_UPDATE
        ) {
            updateAllWidgets(context)
            SalnameNotificationManager.updateNotification(context)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        scheduleClockTick(context)
    }

    companion object {
        internal const val ACTION_CLOCK_TICK =
            "com.newrozSoft.rojhejmer.action.WIDGET_CLOCK_TICK"
        private const val CLOCK_TICK_REQUEST_CODE = 3003

        fun updateAllWidgets(context: Context) {
            updateAllWidgets(context, SalnameWidgetProvider::class.java, transparent = false)
            updateAllWidgets(context, TransparentSalnameWidgetProvider::class.java, transparent = true)
            SmallDateWidgetProvider.updateAllWidgets(context)
            scheduleClockTick(context)
            PrayerTimesWidgetProvider.scheduleCountdownTick(context)
        }

        /**
         * Updates only the digital clock text using Latin digits, so the clock does not
         * depend on the device locale (which can force Persian/Arabic digits in the
         * platform TextClock) and avoids a full widget rebuild every minute.
         */
        fun updateClockViews(context: Context) {
            val appContext = context.applicationContext
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val cal = Calendar.getInstance()
            val clockText = String.format(
                Locale.US,
                "%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE)
            )

            updateClockViewsForProvider(
                appContext,
                appWidgetManager,
                SalnameWidgetProvider::class.java,
                R.layout.widget_salname,
                clockText
            )
            updateClockViewsForProvider(
                appContext,
                appWidgetManager,
                TransparentSalnameWidgetProvider::class.java,
                R.layout.widget_salname_transparent,
                clockText
            )
            PrayerTimesWidgetProvider.updateCountdownViews(appContext)
        }

        private fun updateClockViewsForProvider(
            context: Context,
            appWidgetManager: AppWidgetManager,
            providerClass: Class<*>,
            layoutRes: Int,
            clockText: String
        ) {
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, providerClass))
            if (ids.isEmpty()) return
            for (id in ids) {
                try {
                    val partial = RemoteViews(context.packageName, layoutRes)
                    partial.setTextViewText(R.id.widget_clock_ltr, clockText)
                    partial.setTextViewText(R.id.widget_clock_rtl, clockText)
                    appWidgetManager.partiallyUpdateAppWidget(id, partial)
                } catch (_: Exception) {
                }
            }
        }

        fun scheduleClockTick(context: Context) {
            val appContext = context.applicationContext
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val hasWidgets =
                appWidgetManager.getAppWidgetIds(ComponentName(appContext, SalnameWidgetProvider::class.java)).isNotEmpty() ||
                    appWidgetManager.getAppWidgetIds(ComponentName(appContext, TransparentSalnameWidgetProvider::class.java)).isNotEmpty() ||
                    appWidgetManager.getAppWidgetIds(ComponentName(appContext, PrayerTimesWidgetProvider::class.java)).isNotEmpty()

            val alarmManager =
                appContext.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager ?: return
            val intent = Intent(appContext, SalnameWidgetProvider::class.java).apply {
                action = ACTION_CLOCK_TICK
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                CLOCK_TICK_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!hasWidgets || USE_SYSTEM_CLOCK || usesLatinDigits()) {
                try {
                    alarmManager.cancel(pendingIntent)
                } catch (_: Exception) {
                }
                return
            }

            val nextMinute = Calendar.getInstance().apply {
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, 1)
                add(Calendar.MILLISECOND, 250)
            }.timeInMillis

            try {
                val canUseExact = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    alarmManager.canScheduleExactAlarms()
                } else {
                    true
                }
                if (canUseExact) {
                    alarmManager.setExactAndAllowWhileIdle(
                        android.app.AlarmManager.RTC,
                        nextMinute,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        android.app.AlarmManager.RTC,
                        nextMinute,
                        pendingIntent
                    )
                }
            } catch (_: Exception) {
                try {
                    alarmManager.setAndAllowWhileIdle(
                        android.app.AlarmManager.RTC,
                        nextMinute,
                        pendingIntent
                    )
                } catch (_: Exception) {
                }
            }
        }

        internal fun updateAllWidgets(context: Context, providerClass: Class<*>, transparent: Boolean) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, providerClass)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (id in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, id, transparent)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            transparent: Boolean = false
        ) {
            try {
                val prefs = PreferencesManager(context)
            val cal = Calendar.getInstance()
            val gYear = cal.get(Calendar.YEAR)
            val gMonth = cal.get(Calendar.MONTH) + 1
            val gDay = cal.get(Calendar.DAY_OF_MONTH)

            val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)
            val lang = prefs.language
            val digitType = DigitType.LATIN

            val primaryCalendar = prefs.widgetPrimaryCalendar

            val dowName = AppLocalization.getDayOfWeekName(today.dayOfWeek, lang)
            val kurdishDateText = AppLocalization.formatKurdishDate(today.kurdishDate.day, today.kurdishDate.month, today.kurdishDate.year, digitType, lang, showType = false)
            val persianDateText = AppLocalization.formatPersianDate(today.persianDate.day, today.persianDate.month, today.persianDate.year, digitType, lang, showType = false)
            val gregorianDateText = AppLocalization.formatGregorianDate(today.gregorianDate.day, today.gregorianDate.month, today.gregorianDate.year, digitType, lang, showType = false)
            val hijriDateText = AppLocalization.formatHijriDate(today.hijriDate.day, today.hijriDate.month, today.hijriDate.year, digitType, lang, showType = false)

            val mainDateText: String
            val secondaryText: String

            when (primaryCalendar) {
                ActiveCalendarType.KURDISH -> {
                    mainDateText = kurdishDateText
                    secondaryText = "$persianDateText | $gregorianDateText | $hijriDateText"
                }
                ActiveCalendarType.PERSIAN -> {
                    mainDateText = persianDateText
                    secondaryText = "$kurdishDateText | $gregorianDateText | $hijriDateText"
                }
                ActiveCalendarType.GREGORIAN -> {
                    mainDateText = gregorianDateText
                    secondaryText = "$kurdishDateText | $persianDateText | $hijriDateText"
                }
            }

            val layoutRes = if (transparent) {
                R.layout.widget_salname_transparent
            } else {
                R.layout.widget_salname
            }
            val views = RemoteViews(context.packageName, layoutRes)

            // Widgets inherit layout direction from the device locale, not from the
            // in-app language. Force it from the selected app language so Kurmanji /
            // Turkish content stays LTR even on Persian/Arabic (RTL) devices.
            views.setInt(
                R.id.widget_root,
                "setLayoutDirection",
                if (lang.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            )

            if (!transparent) {
                // Dynamic Background Image with Transparency (35:64 aspect ratio: 640x350)
                val bgBitmap = createWidgetBackgroundBitmap(640, 350, prefs.widgetTransparency, prefs.widgetColorTheme)
                views.setImageViewBitmap(R.id.widget_background_image, bgBitmap)
            }

            val grav = if (prefs.isWidgetCentered) android.view.Gravity.CENTER else (if (lang.isRtl) android.view.Gravity.RIGHT else android.view.Gravity.LEFT)
            val ltrGrav = if (prefs.isWidgetCentered) android.view.Gravity.CENTER else (android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.LEFT)
            val rtlGrav = if (prefs.isWidgetCentered) android.view.Gravity.CENTER else (android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.RIGHT)

            views.setInt(R.id.widget_clock_container_ltr, "setGravity", ltrGrav)
            views.setInt(R.id.widget_clock_container_rtl, "setGravity", rtlGrav)
            views.setInt(R.id.widget_day_header_row_ltr, "setGravity", ltrGrav)
            views.setInt(R.id.widget_day_header_row_rtl, "setGravity", rtlGrav)
            views.setTextGravity(R.id.widget_kurdish_date, grav)
            views.setTextGravity(R.id.widget_secondary_dates, grav)
            views.setTextGravity(R.id.widget_event_text, grav)
            views.setTextGravity(R.id.widget_salname_prayer_city, grav)

            views.setTextViewText(R.id.widget_kurdish_date, widgetText(mainDateText, prefs.isWidgetCentered))
            views.setTextViewText(R.id.widget_secondary_dates, widgetText(secondaryText, prefs.isWidgetCentered))

            // Header row switching for RTL (Sorani / Persian) vs LTR (Kurmanji / Turkish)
            val textScale = prefs.widgetTextSize.scale
            if (lang.isRtl) {
                views.setViewVisibility(R.id.widget_day_header_row_rtl, View.VISIBLE)
                views.setViewVisibility(R.id.widget_day_header_row_ltr, View.GONE)
                views.setTextViewText(R.id.widget_day_name_rtl, dowName)
                views.setTextViewTextSize(R.id.widget_day_name_rtl, TypedValue.COMPLEX_UNIT_SP, 28f * textScale)
            } else {
                views.setViewVisibility(R.id.widget_day_header_row_ltr, View.VISIBLE)
                views.setViewVisibility(R.id.widget_day_header_row_rtl, View.GONE)
                views.setTextViewText(R.id.widget_day_name_ltr, dowName)
                views.setTextViewTextSize(R.id.widget_day_name_ltr, TypedValue.COMPLEX_UNIT_SP, 28f * textScale)
            }

            views.setTextViewTextSize(R.id.widget_kurdish_date, TypedValue.COMPLEX_UNIT_SP, 14f * textScale)
            views.setTextViewTextSize(R.id.widget_secondary_dates, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
            views.setTextViewTextSize(R.id.widget_event_text, TypedValue.COMPLEX_UNIT_SP, 12f * textScale)

            // Digital Clock (Hours, Minutes, Seconds) — always Latin digits
            val clockText = String.format(
                Locale.US,
                "%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE)
            )
            views.setTextViewText(R.id.widget_clock_ltr, clockText)
            views.setTextViewText(R.id.widget_clock_rtl, clockText)
            // TextClock is updated by the system, so it needs no alarm. It follows the
            // device locale, so keep our own TextView where digits are not Latin.
            val systemClock = USE_SYSTEM_CLOCK || usesLatinDigits()
            for ((textId, clockId) in listOf(
                R.id.widget_clock_ltr to R.id.widget_textclock_ltr,
                R.id.widget_clock_rtl to R.id.widget_textclock_rtl
            )) {
                views.setViewVisibility(textId, if (systemClock) View.GONE else View.VISIBLE)
                views.setViewVisibility(clockId, if (systemClock) View.VISIBLE else View.GONE)
                views.setTextViewTextSize(clockId, TypedValue.COMPLEX_UNIT_SP, 30f * textScale)
            }
            if (prefs.isWidgetShowClock) {
                if (lang.isRtl) {
                    views.setViewVisibility(R.id.widget_clock_container_rtl, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_clock_container_ltr, View.GONE)
                    views.setTextViewTextSize(R.id.widget_clock_rtl, TypedValue.COMPLEX_UNIT_SP, 30f * textScale)
                } else {
                    views.setViewVisibility(R.id.widget_clock_container_ltr, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_clock_container_rtl, View.GONE)
                    views.setTextViewTextSize(R.id.widget_clock_ltr, TypedValue.COMPLEX_UNIT_SP, 30f * textScale)
                }
            } else {
                views.setViewVisibility(R.id.widget_clock_container_ltr, View.GONE)
                views.setViewVisibility(R.id.widget_clock_container_rtl, View.GONE)
            }

            // Daily Event
            if (prefs.isWidgetShowEvent) {
                val eventTitle = resolveWidgetEventTitle(
                    prefs = prefs,
                    lang = lang,
                    kMonth = today.kurdishDate.month,
                    kDay = today.kurdishDate.day,
                    gMonth = gMonth,
                    gDay = gDay
                )
                if (eventTitle != null) {
                    views.setTextViewText(R.id.widget_event_text, widgetText("🎉 $eventTitle", prefs.isWidgetCentered))
                    views.setViewVisibility(R.id.widget_event_text, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_event_text, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.widget_event_text, View.GONE)
            }

            // Prayer Times Container
            if (prefs.isWidgetShowPrayerTimes) {
                if (prefs.hasPrayerCity) {
                    val lat = prefs.prayerLatitude
                    val lng = prefs.prayerLongitude
                    val cityName = prefs.prayerCityName
                    val dateString = String.format(Locale.US, "%02d-%02d", gMonth, gDay)
                    val dbHelper = PrayerTimesDatabaseHelper.getInstance(context)
                    val zone = com.newrozSoft.rojhejmer.data.prayerTimeZone(context, lat, lng)
                    val dbTimes = dbHelper.getPrayerTimesForLocation(lat, lng, dateString, gYear, zone)

                    val fajrOffset = prefs.prayerFajrOffset
                    val dhuhrOffset = prefs.prayerDhuhrOffset
                    val asrOffset = prefs.prayerAsrOffset
                    val maghribOffset = prefs.prayerMaghribOffset
                    val ishaOffset = prefs.prayerIshaOffset

                    val pTimes = if (dbTimes != null) {
                        PrayerTimes(
                            fajr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.fajr, fajrOffset),
                            sunrise = dbTimes.sunrise,
                            dhuhr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.dhuhr, dhuhrOffset),
                            asr = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.asr, asrOffset),
                            maghrib = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.maghrib, maghribOffset),
                            isha = PrayerTimesCalculator.formatDbTimeWithOffset(dbTimes.isha, ishaOffset),
                            fajrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.fajr, fajrOffset, zone),
                            sunriseDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.sunrise, 0, zone),
                            dhuhrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.dhuhr, dhuhrOffset, zone),
                            asrDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.asr, asrOffset, zone),
                            maghribDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.maghrib, maghribOffset, zone),
                            ishaDate = PrayerTimesCalculator.parseDbTimeToDate(gYear, gMonth, gDay, dbTimes.isha, ishaOffset, zone),
                            fromTable = true
                        )
                    } else {
                        PrayerTimesCalculator.calculatePrayerTimes(
                            year = gYear,
                            month = gMonth,
                            day = gDay,
                            latitude = lat,
                            longitude = lng,
                            timeZone = zone,
                            method = prefs.prayerCalculationMethod,
                            asrMethod = prefs.prayerAsrMethod,
                            fajrOffsetMinutes = fajrOffset,
                            dhuhrOffsetMinutes = dhuhrOffset,
                            asrOffsetMinutes = asrOffset,
                            maghribOffsetMinutes = maghribOffset,
                            ishaOffsetMinutes = ishaOffset
                        )
                    }

                    views.setTextViewText(R.id.widget_salname_prayer_city, widgetText("📍 $cityName", prefs.isWidgetCentered))

                    views.setTextViewText(R.id.widget_salname_pname_fajr, AppLocalization.getPrayerName(PrayerType.FAJR, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_fajr, pTimes.fajr)

                    views.setTextViewText(R.id.widget_salname_pname_sunrise, AppLocalization.getPrayerName(PrayerType.SUNRISE, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_sunrise, pTimes.sunrise)

                    views.setTextViewText(R.id.widget_salname_pname_dhuhr, AppLocalization.getPrayerName(PrayerType.DHUHR, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_dhuhr, pTimes.dhuhr)

                    views.setTextViewText(R.id.widget_salname_pname_asr, AppLocalization.getPrayerName(PrayerType.ASR, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_asr, pTimes.asr)

                    views.setTextViewText(R.id.widget_salname_pname_maghrib, AppLocalization.getPrayerName(PrayerType.MAGHRIB, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_maghrib, pTimes.maghrib)

                    views.setTextViewText(R.id.widget_salname_pname_isha, AppLocalization.getPrayerName(PrayerType.ISHA, lang))
                    views.setTextViewText(R.id.widget_salname_ptime_isha, pTimes.isha)

                    views.setTextViewTextSize(R.id.widget_salname_prayer_city, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_fajr, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_fajr, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_sunrise, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_sunrise, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_dhuhr, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_dhuhr, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_asr, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_asr, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_maghrib, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_maghrib, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_pname_isha, TypedValue.COMPLEX_UNIT_SP, 9f * textScale)
                    views.setTextViewTextSize(R.id.widget_salname_ptime_isha, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)

                    views.setViewVisibility(R.id.widget_salname_prayer_container, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_salname_prayer_container, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.widget_salname_prayer_container, View.GONE)
            }

            // Today in History (Scrollable ListView)
            if (prefs.isWidgetShowHistory) {
                val histEvents = DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gMonth, gDay)
                if (histEvents.isNotEmpty()) {
                    val historyIntent = Intent(context, SalnameWidgetService::class.java).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
                    }
                    views.setRemoteAdapter(R.id.widget_history_list, historyIntent)
                    views.setViewVisibility(R.id.widget_history_list, View.VISIBLE)
                    appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_history_list)
                } else {
                    views.setViewVisibility(R.id.widget_history_list, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.widget_history_list, View.GONE)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        private fun resolveWidgetEventTitle(
            prefs: PreferencesManager,
            lang: AppLanguage,
            kMonth: Int,
            kDay: Int,
            gMonth: Int,
            gDay: Int
        ): String? {
            val kurdishEvents = KurdishEventsProvider.getEventsForDay(kMonth, kDay)
            return when (prefs.widgetEventType) {
                WidgetEventType.ALL -> {
                    val ev = kurdishEvents.firstOrNull { it.isHoliday } ?: kurdishEvents.firstOrNull()
                    ev?.let {
                        AppLocalization.toLatinDigits(if (lang.isRtl) it.titleSorani else it.titleKurmanji)
                    }
                }
                WidgetEventType.HOLIDAYS -> {
                    kurdishEvents.firstOrNull { it.isHoliday }?.let {
                        AppLocalization.toLatinDigits(if (lang.isRtl) it.titleSorani else it.titleKurmanji)
                    }
                }
                WidgetEventType.KURDISH -> {
                    kurdishEvents.firstOrNull()?.let {
                        AppLocalization.toLatinDigits(if (lang.isRtl) it.titleSorani else it.titleKurmanji)
                    }
                }
                WidgetEventType.HISTORICAL -> {
                    DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gMonth, gDay)
                        .firstOrNull()
                        ?.let { AppLocalization.toLatinDigits(if (lang.isRtl) it.textSorani else it.textKurmanji) }
                }
            }
        }

        private fun createWidgetBackgroundBitmap(width: Int, height: Int, transparencyPercent: Int, colorTheme: com.newrozSoft.rojhejmer.data.WidgetColorTheme): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val alpha = ((100 - transparencyPercent.coerceIn(0, 100)) * 255 / 100).coerceIn(0, 255)
            val rx = 14f // Reduced corner radius for a sleeker golden frame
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
                strokeWidth = 1.75f // Reduced border thickness by 50% (from 3.5f to 1.75f)
            }
            canvas.drawRoundRect(rect, rx, rx, strokePaint)

            return bitmap
        }
    }
}
