package com.newrozSoft.rojhejmer.widget

import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.DiDirokeDeIroProvider
import com.newrozSoft.rojhejmer.data.PreferencesManager
import java.util.Calendar

class SalnameWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return SalnameHistoryWidgetFactory(applicationContext)
    }
}

class SalnameHistoryWidgetFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private data class HistoryRow(val text: String, val isHeader: Boolean)

    private var historyList: List<HistoryRow> = emptyList()
    private var textScale: Float = PreferencesManager(context).widgetTextSize.scale
    private var isRtl: Boolean = PreferencesManager(context).language.isRtl

    override fun onCreate() {
        loadData()
    }

    override fun onDataSetChanged() {
        loadData()
    }

    private fun loadData() {
        val prefs = PreferencesManager(context)
        textScale = prefs.widgetTextSize.scale
        val lang = prefs.language
        isRtl = lang.isRtl
        if (!prefs.isWidgetShowHistory) {
            historyList = emptyList()
            return
        }

        val cal = Calendar.getInstance()
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val histEvents = DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gMonth, gDay)

        val grouped = histEvents.groupBy {
            it.getCategoryName(lang)
        }
        val rows = ArrayList<HistoryRow>()
        grouped.forEach { (category, categoryEvents) ->
            rows.add(HistoryRow("▫ $category:", isHeader = true))
            categoryEvents.forEach { ev ->
                val text = if (lang.isRtl) ev.textSorani else ev.textKurmanji
                rows.add(HistoryRow("📜 ${AppLocalization.toLatinDigits(text)}", isHeader = false))
            }
        }
        historyList = rows
    }

    override fun onDestroy() {
        historyList = emptyList()
    }

    override fun getCount(): Int = historyList.size

    override fun getViewAt(position: Int): RemoteViews {
        if (position !in historyList.indices) {
            return RemoteViews(context.packageName, R.layout.widget_history_item)
        }

        val views = RemoteViews(context.packageName, R.layout.widget_history_item)
        val layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        views.setInt(R.id.widget_history_root, "setLayoutDirection", layoutDirection)
        val row = historyList[position]

        if (row.isHeader) {
            views.setViewVisibility(R.id.widget_item_header, View.VISIBLE)
            views.setViewVisibility(R.id.widget_item_text, View.GONE)
            views.setTextViewText(R.id.widget_item_header, row.text)
            views.setTextViewTextSize(R.id.widget_item_header, TypedValue.COMPLEX_UNIT_SP, 12.5f * textScale)
        } else {
            views.setViewVisibility(R.id.widget_item_header, View.GONE)
            views.setViewVisibility(R.id.widget_item_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_item_text, row.text)
            views.setTextViewTextSize(R.id.widget_item_text, TypedValue.COMPLEX_UNIT_SP, 11.5f * textScale)
        }

        val fillInIntent = Intent()
        views.setOnClickFillInIntent(R.id.widget_item_text, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true
}
