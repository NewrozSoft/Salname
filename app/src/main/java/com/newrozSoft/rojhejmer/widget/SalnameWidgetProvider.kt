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
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.data.WidgetEventType
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import com.newrozSoft.rojhejmer.notification.SalnameNotificationManager
import java.util.Calendar

class SalnameWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, transparent = false)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == AppWidgetManager.ACTION_APPWIDGET_UPDATE
        ) {
            updateAllWidgets(context)
            SalnameNotificationManager.updateNotification(context)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            updateAllWidgets(context, SalnameWidgetProvider::class.java, transparent = false)
            updateAllWidgets(context, TransparentSalnameWidgetProvider::class.java, transparent = true)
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

            if (!transparent) {
                // Dynamic Background Image with Transparency (35:64 aspect ratio: 640x350)
                val bgBitmap = createWidgetBackgroundBitmap(640, 350, prefs.widgetTransparency)
                views.setImageViewBitmap(R.id.widget_background_image, bgBitmap)
            }

            views.setTextViewText(R.id.widget_kurdish_date, mainDateText)
            views.setTextViewText(R.id.widget_secondary_dates, secondaryText)

            // Header row switching for RTL (Sorani / Persian) vs LTR (Kurmanji / Turkish)
            val textScale = prefs.widgetTextSize.scale
            if (lang.isRtl) {
                views.setViewVisibility(R.id.widget_day_header_row_rtl, View.VISIBLE)
                views.setViewVisibility(R.id.widget_day_header_row_ltr, View.GONE)
                views.setTextViewText(R.id.widget_day_name_rtl, dowName)
                views.setTextViewTextSize(R.id.widget_day_name_rtl, TypedValue.COMPLEX_UNIT_SP, 14f * textScale)
            } else {
                views.setViewVisibility(R.id.widget_day_header_row_ltr, View.VISIBLE)
                views.setViewVisibility(R.id.widget_day_header_row_rtl, View.GONE)
                views.setTextViewText(R.id.widget_day_name_ltr, dowName)
                views.setTextViewTextSize(R.id.widget_day_name_ltr, TypedValue.COMPLEX_UNIT_SP, 14f * textScale)
            }

            views.setTextViewTextSize(R.id.widget_kurdish_date, TypedValue.COMPLEX_UNIT_SP, 14f * textScale)
            views.setTextViewTextSize(R.id.widget_secondary_dates, TypedValue.COMPLEX_UNIT_SP, 11f * textScale)
            views.setTextViewTextSize(R.id.widget_event_text, TypedValue.COMPLEX_UNIT_SP, 12f * textScale)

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
                    views.setTextViewText(R.id.widget_event_text, "🎉 $eventTitle")
                    views.setViewVisibility(R.id.widget_event_text, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_event_text, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.widget_event_text, View.GONE)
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
                    if (ev != null) {
                        AppLocalization.toLatinDigits(if (lang.isRtl) ev.titleSorani else ev.titleKurmanji)
                    } else {
                        DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gMonth, gDay)
                            .firstOrNull()
                            ?.let { AppLocalization.toLatinDigits(if (lang.isRtl) it.textSorani else it.textKurmanji) }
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

        private fun createWidgetBackgroundBitmap(width: Int, height: Int, transparencyPercent: Int): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val alpha = ((100 - transparencyPercent.coerceIn(0, 100)) * 255 / 100).coerceIn(0, 255)
            val rx = 14f // Reduced corner radius for a sleeker golden frame
            val rect = RectF(4f, 4f, width - 4f, height - 4f)

            if (alpha > 0) {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alpha, 0x16, 0x1C, 0x24)
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(rect, rx, rx, bgPaint)
            }

            val strokeAlpha = alpha.coerceAtLeast(140).coerceIn(140, 255)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(strokeAlpha, 0xFF, 0xC1, 0x07)
                style = Paint.Style.STROKE
                strokeWidth = 1.75f // Reduced border thickness by 50% (from 3.5f to 1.75f)
            }
            canvas.drawRoundRect(rect, rx, rx, strokePaint)

            return bitmap
        }
    }
}
