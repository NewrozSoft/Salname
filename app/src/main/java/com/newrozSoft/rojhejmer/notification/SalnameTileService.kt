@file:Suppress("DEPRECATION")

package com.newrozSoft.rojhejmer.notification

import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import java.util.Calendar

class SalnameTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            startActivityAndCollapse(intent)
        }
        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val prefs = PreferencesManager(this)
        val cal = Calendar.getInstance()
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)
        val lang = prefs.language
        val digitType = DigitType.LATIN

        val todayDayNum = when (prefs.activeCalendar) {
            ActiveCalendarType.KURDISH -> today.kurdishDate.day
            ActiveCalendarType.PERSIAN -> today.persianDate.day
            ActiveCalendarType.GREGORIAN -> today.gregorianDate.day
        }
        val dayNumberText = AppLocalization.formatNumber(todayDayNum, digitType)
        val monthName = AppLocalization.getMonthName(
            when (prefs.activeCalendar) {
                ActiveCalendarType.KURDISH -> today.kurdishDate.month
                ActiveCalendarType.PERSIAN -> today.persianDate.month
                ActiveCalendarType.GREGORIAN -> today.gregorianDate.month
            },
            lang,
            prefs.activeCalendar
        )

        tile.label = "$dayNumberText $monthName"
        val iconBitmap = createDynamicTileIconBitmap(dayNumberText)
        tile.icon = Icon.createWithBitmap(iconBitmap)
        tile.state = Tile.STATE_ACTIVE
        tile.updateTile()
    }

    private fun createDynamicTileIconBitmap(dayText: String): Bitmap {
        val size = 120
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val goldColor = Color.parseColor("#FFC107")
        val strokeWidth = 8f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
        }

        val rect = RectF(size * 0.08f, size * 0.18f, size * 0.92f, size * 0.92f)
        val rx = size * 0.14f
        canvas.drawRoundRect(rect, rx, rx, paint)

        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = strokeWidth * 1.3f
        canvas.drawLine(size * 0.30f, size * 0.06f, size * 0.30f, size * 0.24f, paint)
        canvas.drawLine(size * 0.70f, size * 0.06f, size * 0.70f, size * 0.24f, paint)

        paint.strokeWidth = strokeWidth
        canvas.drawLine(size * 0.08f, size * 0.38f, size * 0.92f, size * 0.38f, paint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.FILL
            textSize = size * (if (dayText.length > 2) 0.34f else 0.44f)
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val fontMetrics = textPaint.fontMetrics
        val baseline = (size * 0.65f) - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(dayText, size / 2f, baseline, textPaint)

        return bitmap
    }
}
