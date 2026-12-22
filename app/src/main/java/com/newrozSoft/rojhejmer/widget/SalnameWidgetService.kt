package com.newrozSoft.rojhejmer.widget

import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.data.AppLanguage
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

    private var historyList: List<String> = emptyList()
    private var textScale: Float = PreferencesManager(context).widgetTextSize.scale

    override fun onCreate() {
        loadData()
    }

    override fun onDataSetChanged() {
        loadData()
    }

    private fun loadData() {
        val prefs = PreferencesManager(context)
        textScale = prefs.widgetTextSize.scale
        if (!prefs.isWidgetShowHistory) {
            historyList = emptyList()
            return
        }

        val cal = Calendar.getInstance()
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val lang = prefs.language
        val histEvents = DiDirokeDeIroProvider.getHistoricalEventsForGregorianDate(gMonth, gDay)

        historyList = histEvents.map { ev ->
            val text = if (lang.isRtl) ev.textSorani else ev.textKurmanji
            "📜 $text"
        }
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
        views.setTextViewText(R.id.widget_item_text, historyList[position])
        views.setTextViewTextSize(R.id.widget_item_text, TypedValue.COMPLEX_UNIT_SP, 11.5f * textScale)

        val fillInIntent = Intent()
        views.setOnClickFillInIntent(R.id.widget_item_text, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true
}
