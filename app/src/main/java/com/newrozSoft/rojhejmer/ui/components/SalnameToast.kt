package com.newrozSoft.rojhejmer.ui.components

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.newrozSoft.rojhejmer.R

object SalnameToast {

    fun show(context: Context, message: String, isLong: Boolean = false) {
        if (message.isBlank()) return
        val duration = if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT

        try {
            val density = context.resources.displayMetrics.density
            fun dp(value: Int): Int = (value * density).toInt()

            // Custom Toast layout matching Salname Material 3 theme
            val container = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(10), dp(20), dp(10))

                // Elegant Pill shape card matching Salname dark theme & gold accent
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(24).toFloat()
                    setColor(Color.parseColor("#1E293B")) // Slate 800 background
                    setStroke(dp(1), Color.parseColor("#FFB300")) // Kurdish Sun Gold border
                }
            }

            // New App Icon
            val iconView = ImageView(context).apply {
                setImageResource(R.mipmap.ic_launcher_round)
                val iconSize = dp(30)
                layoutParams = LinearLayout.LayoutParams(iconSize, iconSize).apply {
                    setMargins(0, 0, dp(12), 0)
                }
            }
            container.addView(iconView)

            // Toast Message Text
            val textView = TextView(context).apply {
                text = message
                setTextColor(Color.parseColor("#F8FAFC")) // Slate 50 text
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER_VERTICAL
            }
            container.addView(textView)

            val toast = Toast(context.applicationContext)
            toast.duration = duration
            @Suppress("DEPRECATION")
            toast.view = container
            toast.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, dp(80))
            toast.show()
        } catch (_: Exception) {
            // Safe fallback to standard toast if custom toast view is restricted
            Toast.makeText(context.applicationContext, message, duration).show()
        }
    }
}
