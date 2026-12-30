package com.newrozSoft.rojhejmer.widget

import android.content.res.Resources
import android.os.Build
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AlignmentSpan
import android.widget.RemoteViews
import java.text.DecimalFormatSymbols

/** TextView.setGravity is only allowed in RemoteViews from Android 12 (API 31). */
internal fun RemoteViews.setTextGravity(viewId: Int, gravity: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setInt(viewId, "setGravity", gravity)
}

/** Centers text on Android 11 and older, where setTextGravity does nothing. */
internal fun widgetText(text: CharSequence, centered: Boolean): CharSequence {
    if (!centered || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return text
    return SpannableString(text).apply {
        setSpan(
            AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER),
            0, length, Spanned.SPAN_INCLUSIVE_INCLUSIVE
        )
    }
}

/**
 * Let the system draw the clock and countdown on every device, so they need no
 * per-minute alarm. On Persian/Arabic system languages the digits are then local.
 * Set to false to force Latin digits (less reliable there).
 */
internal const val USE_SYSTEM_CLOCK = true

internal fun usesLatinDigits(): Boolean = try {
    val locale = Resources.getSystem().configuration.locales[0]
    DecimalFormatSymbols.getInstance(locale).zeroDigit == '0'
} catch (_: Exception) {
    true
}
