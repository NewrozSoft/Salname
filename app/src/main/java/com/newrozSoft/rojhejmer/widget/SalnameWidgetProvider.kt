package com.newrozSoft.rojhejmer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.model.DigitType
import java.util.Calendar

class SalnameWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = PreferencesManager(context)
            val cal = Calendar.getInstance()
            val gYear = cal.get(Calendar.YEAR)
            val gMonth = cal.get(Calendar.MONTH) + 1
            val gDay = cal.get(Calendar.DAY_OF_MONTH)

            val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)
            val lang = prefs.language

            val dowName = AppLocalization.getDayOfWeekName(today.dayOfWeek, lang)
            val kMonthName = AppLocalization.getKurdishMonthName(today.kurdishDate.month, lang)
            val pMonthName = AppLocalization.getPersianMonthName(today.persianDate.month, lang)
            val gMonthName = AppLocalization.getGregorianMonthName(today.gregorianDate.month, lang)

            val kNumDay = AppLocalization.formatNumber(today.kurdishDate.day, DigitType.LATIN)
            val kNumYear = AppLocalization.formatNumber(today.kurdishDate.year, DigitType.LATIN)
            val pNumDay = AppLocalization.formatNumber(today.persianDate.day, DigitType.LATIN)
            val pNumYear = AppLocalization.formatNumber(today.persianDate.year, DigitType.LATIN)
            val gNumDay = AppLocalization.formatNumber(today.gregorianDate.day, DigitType.LATIN)
            val gNumYear = AppLocalization.formatNumber(today.gregorianDate.year, DigitType.LATIN)

            val kurdishDateText = "$kNumDay $kMonthName $kNumYear"
            val secondaryText = "$pNumDay $pMonthName $pNumYear | $gNumDay $gMonthName $gNumYear"

            val views = RemoteViews(context.packageName, R.layout.widget_salname)
            views.setTextViewText(R.id.widget_day_name, dowName)
            views.setTextViewText(R.id.widget_kurdish_date, kurdishDateText)
            views.setTextViewText(R.id.widget_secondary_dates, secondaryText)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
