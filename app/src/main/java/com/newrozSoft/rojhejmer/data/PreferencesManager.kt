package com.newrozSoft.rojhejmer.data

import android.content.Context
import android.content.SharedPreferences
import com.newrozSoft.rojhejmer.model.ActiveCalendarType

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    KURMANJI("kmr", "Kurmancî", false),
    SORANI("ckb", "سۆرانی", true)
}

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("salname_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LANGUAGE = "key_app_language"
        private const val KEY_ONBOARDING_DONE = "key_onboarding_done"
        private const val KEY_ACTIVE_CALENDAR = "key_active_calendar"
        private const val KEY_DARK_THEME = "key_dark_theme"
    }

    var language: AppLanguage
        get() {
            val code = prefs.getString(KEY_LANGUAGE, AppLanguage.SORANI.code) ?: AppLanguage.SORANI.code
            return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.SORANI
        }
        set(value) {
            prefs.edit().putString(KEY_LANGUAGE, value.code).apply()
        }

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()
        }

    var activeCalendar: ActiveCalendarType
        get() {
            val id = prefs.getString(KEY_ACTIVE_CALENDAR, ActiveCalendarType.KURDISH.id) ?: ActiveCalendarType.KURDISH.id
            return ActiveCalendarType.entries.firstOrNull { it.id == id } ?: ActiveCalendarType.KURDISH
        }
        set(value) {
            prefs.edit().putString(KEY_ACTIVE_CALENDAR, value.id).apply()
        }

    var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, false)
        set(value) {
            prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()
        }
}
