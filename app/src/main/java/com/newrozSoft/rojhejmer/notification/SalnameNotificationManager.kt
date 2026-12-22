package com.newrozSoft.rojhejmer.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.newrozSoft.rojhejmer.MainActivity
import com.newrozSoft.rojhejmer.R
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.KurdishEventsProvider
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.DigitType
import java.util.Calendar

object SalnameNotificationManager {

    private const val CHANNEL_ID = "salname_daily_notification_channel"
    private const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = when (PreferencesManager(context).language) {
                AppLanguage.KURMANJI -> "Agahdarkirina Salnameyê"
                AppLanguage.SORANI -> "ئاگاداریی ڕۆژژمێر"
            }
            val descriptionText = "Daily status bar notification showing date and events"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setShowBadge(false)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun updateNotification(context: Context) {
        val prefs = PreferencesManager(context)
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (!prefs.isNotificationEnabled) {
            notificationManager.cancel(NOTIFICATION_ID)
            return
        }

        createNotificationChannel(context)

        val cal = Calendar.getInstance()
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val today = KurdishCalendarHelper.getFullCalendarDateFromGregorian(gYear, gMonth, gDay)
        val lang = prefs.language
        val digitType = DigitType.LATIN

        val primaryDayNum = when (prefs.notificationPrimaryCalendar) {
            ActiveCalendarType.KURDISH -> today.kurdishDate.day
            ActiveCalendarType.PERSIAN -> today.persianDate.day
            ActiveCalendarType.GREGORIAN -> today.gregorianDate.day
        }
        val todayDayText = AppLocalization.formatNumber(primaryDayNum, digitType)

        val dowName = AppLocalization.getDayOfWeekName(today.dayOfWeek, lang)

        val kNumDay = AppLocalization.formatNumber(today.kurdishDate.day, digitType)
        val kMonthName = AppLocalization.getKurdishMonthName(today.kurdishDate.month, lang)
        val kNumYear = AppLocalization.formatNumber(today.kurdishDate.year, digitType)

        val pNumDay = AppLocalization.formatNumber(today.persianDate.day, digitType)
        val pMonthName = AppLocalization.getPersianMonthName(today.persianDate.month, lang)
        val pNumYear = AppLocalization.formatNumber(today.persianDate.year, digitType)

        val gNumDay = AppLocalization.formatNumber(today.gregorianDate.day, digitType)
        val gMonthName = AppLocalization.getGregorianMonthName(today.gregorianDate.month, lang)
        val gNumYear = AppLocalization.formatNumber(today.gregorianDate.year, digitType)

        val hNumDay = AppLocalization.formatNumber(today.hijriDate.day, digitType)
        val hMonthName = AppLocalization.getHijriMonthName(today.hijriDate.month, lang)
        val hNumYear = AppLocalization.formatNumber(today.hijriDate.year, digitType)

        val kurdishStr = "$kNumDay $kMonthName $kNumYear"
        val persianStr = "$pNumDay $pMonthName $pNumYear"
        val gregorianStr = "$gNumDay $gMonthName $gNumYear"
        val hijriStr = "$hNumDay $hMonthName $hNumYear"

        val primaryDateStr = when (prefs.notificationPrimaryCalendar) {
            ActiveCalendarType.KURDISH -> kurdishStr
            ActiveCalendarType.PERSIAN -> persianStr
            ActiveCalendarType.GREGORIAN -> gregorianStr
        }

        val title = "$dowName، $primaryDateStr"

        val secondaryList = mutableListOf<String>()

        if (prefs.isNotificationShowKurdish && prefs.notificationPrimaryCalendar != ActiveCalendarType.KURDISH) {
            secondaryList.add(kurdishStr)
        }
        if (prefs.isNotificationShowPersian && prefs.notificationPrimaryCalendar != ActiveCalendarType.PERSIAN) {
            secondaryList.add(persianStr)
        }
        if (prefs.isNotificationShowGregorian && prefs.notificationPrimaryCalendar != ActiveCalendarType.GREGORIAN) {
            secondaryList.add(gregorianStr)
        }
        if (prefs.isNotificationShowHijri) {
            secondaryList.add(hijriStr)
        }

        val contentText = secondaryList.joinToString("  |  ")

        val eventLines = mutableListOf<String>()

        if (prefs.isNotificationShowEvent) {
            val events = KurdishEventsProvider.getEventsForDay(today.kurdishDate.month, today.kurdishDate.day)
            if (events.isNotEmpty()) {
                val evTitle = if (lang == AppLanguage.KURMANJI) {
                    events.first().titleKurmanji
                } else {
                    events.first().titleSorani
                }
                val evPrefix = when (lang) {
                    AppLanguage.KURMANJI -> "Bûyera rojê"
                    AppLanguage.SORANI -> "بۆنەی ڕۆژ"
                }
                eventLines.add("🎉 $evPrefix: $evTitle")
            }
        }

        val bigTextBuilder = StringBuilder()
        if (contentText.isNotEmpty()) {
            bigTextBuilder.append(contentText)
        }
        for (line in eventLines) {
            if (bigTextBuilder.isNotEmpty()) bigTextBuilder.append("\n")
            bigTextBuilder.append(line)
        }

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Dynamic Small Calendar Icon with Day Number
        val dayIconBitmap = createDynamicCalendarIconBitmap(todayDayText)
        val dayIconCompat = IconCompat.createWithBitmap(dayIconBitmap)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(dayIconCompat)
            .setContentTitle(title)
            .setContentText(if (eventLines.isNotEmpty()) eventLines.first() else contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBuilder.toString()))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        try {
            notificationManager.notify(NOTIFICATION_ID, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelNotification(context: Context) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun createDynamicCalendarIconBitmap(dayText: String): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val goldColor = Color.parseColor("#FFC107")
        val strokeWidth = 12f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
        }

        // Outer rounded calendar box
        val rect = RectF(size * 0.08f, size * 0.18f, size * 0.92f, size * 0.92f)
        val rx = size * 0.14f
        canvas.drawRoundRect(rect, rx, rx, paint)

        // Binding rings
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = strokeWidth * 1.3f
        canvas.drawLine(size * 0.30f, size * 0.06f, size * 0.30f, size * 0.24f, paint)
        canvas.drawLine(size * 0.70f, size * 0.06f, size * 0.70f, size * 0.24f, paint)

        // Top banner divider line
        paint.strokeWidth = strokeWidth
        canvas.drawLine(size * 0.08f, size * 0.38f, size * 0.92f, size * 0.38f, paint)

        // Draw day text centered in bottom half
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.FILL
            textSize = size * (if (dayText.length > 2) 0.32f else 0.42f)
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val fontMetrics = textPaint.fontMetrics
        val baseline = (size * 0.65f) - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(dayText, size / 2f, baseline, textPaint)

        return bitmap
    }
}
