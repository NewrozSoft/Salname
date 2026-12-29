package com.newrozSoft.rojhejmer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import java.util.Calendar

/**
 * Small square, transparent date-only widget.
 *
 * It intentionally draws no background, card, or border; the date is rendered
 * directly over the home screen wallpaper using text with soft shadows.
 */
class SmallDateWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_TIME_TICK,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> updateAllWidgets(context)
        }
    }

    companion object {
        private const val CLICK_REQUEST_CODE = 4001

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(appContext, SmallDateWidgetProvider::class.java)
            )
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(appContext, appWidgetManager, appWidgetId)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            try {
                val prefs = PreferencesManager(context)
                val cal = Calendar.getInstance()
                val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                val lang = prefs.language
                val primaryCalendar = prefs.widgetPrimaryCalendar

                val dayNumber: Int
                val monthNumber: Int
                val yearNumber: Int
                when (primaryCalendar) {
                    ActiveCalendarType.KURDISH -> {
                        dayNumber = today.kurdishDate.day
                        monthNumber = today.kurdishDate.month
                        yearNumber = today.kurdishDate.year
                    }
                    ActiveCalendarType.PERSIAN -> {
                        dayNumber = today.persianDate.day
                        monthNumber = today.persianDate.month
                        yearNumber = today.persianDate.year
                    }
                    ActiveCalendarType.GREGORIAN -> {
                        dayNumber = today.gregorianDate.day
                        monthNumber = today.gregorianDate.month
                        yearNumber = today.gregorianDate.year
                    }
                }

                val dayName = AppLocalization.getDayOfWeekName(today.dayOfWeek, lang)
                val dayNumberText = AppLocalization.formatNumber(dayNumber, DigitType.LATIN)
                val monthName = AppLocalization.getMonthName(monthNumber, lang, primaryCalendar)
                val yearText = AppLocalization.formatNumber(yearNumber, DigitType.LATIN)
                val textScale = prefs.widgetTextSize.scale

                val views = RemoteViews(context.packageName, R.layout.widget_small_date)
                views.setInt(
                    R.id.widget_small_date_root,
                    "setLayoutDirection",
                    if (lang.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
                )
                val grav = if (prefs.isWidgetCentered) android.view.Gravity.CENTER else (if (lang.isRtl) android.view.Gravity.RIGHT else android.view.Gravity.LEFT)
                views.setInt(R.id.widget_small_date_day_name, "setGravity", grav)
                views.setInt(R.id.widget_small_date_day_number, "setGravity", grav)
                views.setInt(R.id.widget_small_date_meta_ltr, "setGravity", grav)
                views.setInt(R.id.widget_small_date_meta_rtl, "setGravity", grav)
                views.setTextViewText(R.id.widget_small_date_day_name, dayName)
                views.setTextViewText(R.id.widget_small_date_day_number, dayNumberText)
                views.setTextViewTextSize(
                    R.id.widget_small_date_day_name,
                    TypedValue.COMPLEX_UNIT_SP,
                    13f * textScale
                )
                views.setTextViewTextSize(
                    R.id.widget_small_date_day_number,
                    TypedValue.COMPLEX_UNIT_SP,
                    44f * textScale
                )

                views.setTextViewText(R.id.widget_small_date_month_ltr, monthName)
                views.setTextViewText(R.id.widget_small_date_year_ltr, yearText)
                views.setTextViewText(R.id.widget_small_date_month_rtl, monthName)
                views.setTextViewText(R.id.widget_small_date_year_rtl, yearText)
                views.setTextViewTextSize(
                    R.id.widget_small_date_month_ltr,
                    TypedValue.COMPLEX_UNIT_SP,
                    12f * textScale
                )
                views.setTextViewTextSize(
                    R.id.widget_small_date_year_ltr,
                    TypedValue.COMPLEX_UNIT_SP,
                    12f * textScale
                )
                views.setTextViewTextSize(
                    R.id.widget_small_date_month_rtl,
                    TypedValue.COMPLEX_UNIT_SP,
                    12f * textScale
                )
                views.setTextViewTextSize(
                    R.id.widget_small_date_year_rtl,
                    TypedValue.COMPLEX_UNIT_SP,
                    12f * textScale
                )
                if (lang.isRtl) {
                    views.setViewVisibility(R.id.widget_small_date_meta_rtl, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_small_date_meta_ltr, View.GONE)
                } else {
                    views.setViewVisibility(R.id.widget_small_date_meta_ltr, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_small_date_meta_rtl, View.GONE)
                }

                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    CLICK_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_small_date_root, pendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
