package com.newrozSoft.rojhejmer.data

import android.content.Context
import android.content.SharedPreferences
import com.newrozSoft.rojhejmer.model.ActiveCalendarType
import com.newrozSoft.rojhejmer.model.UserNote
import org.json.JSONArray
import org.json.JSONObject
import com.newrozSoft.rojhejmer.ui.theme.AppThemeMode

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    KURMANJI("kmr", "Kurdî (Kurmancî)", false),
    SORANI("ckb", "کوردی (سۆرانی)", true),
    PERSIAN("fa", "فارسی", true),
    TURKISH("tr", "Türkçe", false)
}

enum class WidgetTextSize(val scale: Float) {
    SMALL(0.85f),
    MEDIUM(1.0f),
    LARGE(1.2f)
}

enum class WidgetEventType(val id: String) {
    ALL("all"),
    HOLIDAYS("holidays"),
    KURDISH("kurdish"),
    HISTORICAL("historical")
}

enum class WidgetColorTheme(val id: String, val backgroundColor: Int, val borderColor: Int) {
    DEFAULT("default", 0x161C24, 0xFFC107),
    BLUE("blue", 0x1A2332, 0x42A5F5),
    GREEN("green", 0x1B2E23, 0x66BB6A),
    PURPLE("purple", 0x281C32, 0xAB47BC),
    DARK("dark", 0x121212, 0x9E9E9E),
    BURGUNDY("burgundy", 0x321A1A, 0xEF5350);

    fun getLocalizedTitle(lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.KURMANJI -> when (this) {
                DEFAULT -> "Zêrînê Klasîk"
                BLUE -> "Şîna Okyanûsê"
                GREEN -> "Keskê Zumrodî"
                PURPLE -> "Pransa Qral"
                DARK -> "Reşê Tarî"
                BURGUNDY -> "Sorê Xwîn"
            }
            AppLanguage.SORANI -> when (this) {
                DEFAULT -> "زێڕینی کلاسیک"
                BLUE -> "شینی زەریا"
                GREEN -> "سەوزی زمڕوودی"
                PURPLE -> "پەمەیی پاشایەتی"
                DARK -> "ڕەشی تۆخ"
                BURGUNDY -> "سوری تێر"
            }
            AppLanguage.PERSIAN -> when (this) {
                DEFAULT -> "طلایی کلاسیک"
                BLUE -> "آبی اقیانوس"
                GREEN -> "سبز زمردی"
                PURPLE -> "بنفش سلطنتی"
                DARK -> "دودی تیره"
                BURGUNDY -> "سرخ / بورگاندی"
            }
            AppLanguage.TURKISH -> when (this) {
                DEFAULT -> "Klasik Altın"
                BLUE -> "Okyanus Mavisi"
                GREEN -> "Zümrüt Yeşili"
                PURPLE -> "Kraliyet Moru"
                DARK -> "Koyu Gri"
                BURGUNDY -> "Bordo"
            }
        }
    }
}

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("salname_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LANGUAGE = "key_app_language"
        private const val KEY_ONBOARDING_DONE = "key_onboarding_done"
        private const val KEY_ACTIVE_CALENDAR = "key_active_calendar"
        private const val KEY_DARK_THEME = "key_dark_theme"
        private const val KEY_THEME_MODE = "key_theme_mode"

        // Calendar Settings
        private const val KEY_FIRST_DAY_OF_WEEK = "key_first_day_of_week"
        private const val KEY_WEEKEND_DAYS = "key_weekend_days"
        private const val KEY_SHOW_DI_DIROKE = "key_show_di_diroke"

        // Widget Settings
        private const val KEY_WIDGET_SHOW_EVENT = "key_widget_show_event"
        private const val KEY_WIDGET_SHOW_HISTORY = "key_widget_show_history"
        private const val KEY_WIDGET_SHOW_CLOCK = "key_widget_show_clock"
        private const val KEY_WIDGET_SHOW_PRAYER_TIMES = "key_widget_show_prayer_times"
        private const val KEY_WIDGET_EVENT_TYPE = "key_widget_event_type"
        private const val KEY_WIDGET_PRIMARY_CALENDAR = "key_widget_primary_calendar"
        private const val KEY_WIDGET_TRANSPARENCY = "key_widget_transparency"
        private const val KEY_WIDGET_TEXT_SIZE = "key_widget_text_size"
        private const val KEY_WIDGET_COLOR_THEME = "key_widget_color_theme"
        private const val KEY_WIDGET_CENTERED = "key_widget_centered"

        // Notification Bar Settings
        private const val KEY_NOTIF_ENABLED = "key_notif_enabled"
        private const val KEY_NOTIF_SHOW_EVENT = "key_notif_show_event"
        private const val KEY_NOTIF_PRIMARY_CALENDAR = "key_notif_primary_calendar"
        private const val KEY_NOTIF_SHOW_KURDISH = "key_notif_show_kurdish"
        private const val KEY_NOTIF_SHOW_PERSIAN = "key_notif_show_persian"
        private const val KEY_NOTIF_SHOW_GREGORIAN = "key_notif_show_gregorian"
        private const val KEY_NOTIF_SHOW_HIJRI = "key_notif_show_hijri"

        // Prayer Times Settings
        private const val KEY_PRAYER_ENABLED = "key_prayer_enabled"
        private const val KEY_PRAYER_METHOD = "key_prayer_method"
        private const val KEY_PRAYER_ASR_METHOD = "key_prayer_asr_method"
        private const val KEY_PRAYER_AUTO_GPS = "key_prayer_auto_gps"
        private const val KEY_PRAYER_LATITUDE = "key_prayer_latitude"
        private const val KEY_PRAYER_LONGITUDE = "key_prayer_longitude"
        private const val KEY_PRAYER_CITY_NAME = "key_prayer_city_name"
    }

    var language: AppLanguage
        get() {
            val code = prefs.getString(KEY_LANGUAGE, null)
            if (code == null) {
                val systemLang = try {
                    android.content.res.Resources.getSystem().configuration.locales[0].language
                } catch (_: Exception) {
                    "ckb"
                }
                return when (systemLang) {
                    "fa" -> AppLanguage.PERSIAN
                    "tr" -> AppLanguage.TURKISH
                    "kmr", "ku" -> AppLanguage.KURMANJI
                    else -> AppLanguage.SORANI
                }
            }
            return AppLanguage.entries.firstOrNull { it.code == code || (code == "ku" && it == AppLanguage.KURMANJI) } ?: AppLanguage.SORANI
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
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) {
            prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()
        }

    var themeMode: AppThemeMode
        get() {
            val id = prefs.getString(KEY_THEME_MODE, AppThemeMode.AUTO.id) ?: AppThemeMode.AUTO.id
            return AppThemeMode.entries.firstOrNull { it.id == id } ?: AppThemeMode.AUTO
        }
        set(value) {
            prefs.edit().putString(KEY_THEME_MODE, value.id).apply()
        }

    // --- Calendar Preferences ---

    var firstDayOfWeek: Int
        get() = prefs.getInt(KEY_FIRST_DAY_OF_WEEK, 0)
        set(value) {
            prefs.edit().putInt(KEY_FIRST_DAY_OF_WEEK, value.coerceIn(0, 6)).apply()
        }

    var weekendDays: Set<Int>
        get() {
            val set = prefs.getStringSet(KEY_WEEKEND_DAYS, setOf("6")) ?: setOf("6")
            return set.mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { setOf(6) }
        }
        set(value) {
            val stringSet = value.map { it.toString() }.toSet()
            prefs.edit().putStringSet(KEY_WEEKEND_DAYS, stringSet).apply()
        }

    var isDiDirokeDeIroShow: Boolean
        get() = prefs.getBoolean(KEY_SHOW_DI_DIROKE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SHOW_DI_DIROKE, value).apply()
        }

    // --- Widget Preferences ---

    var isWidgetShowEvent: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_SHOW_EVENT, true)
        set(value) {
            prefs.edit().putBoolean(KEY_WIDGET_SHOW_EVENT, value).apply()
        }

    var isWidgetShowHistory: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_SHOW_HISTORY, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WIDGET_SHOW_HISTORY, value).apply()
        }

    var widgetEventType: WidgetEventType
        get() {
            val id = prefs.getString(KEY_WIDGET_EVENT_TYPE, WidgetEventType.ALL.id) ?: WidgetEventType.ALL.id
            return WidgetEventType.entries.firstOrNull { it.id == id } ?: WidgetEventType.ALL
        }
        set(value) {
            prefs.edit().putString(KEY_WIDGET_EVENT_TYPE, value.id).apply()
        }

    var widgetPrimaryCalendar: ActiveCalendarType
        get() {
            val id = prefs.getString(KEY_WIDGET_PRIMARY_CALENDAR, ActiveCalendarType.KURDISH.id) ?: ActiveCalendarType.KURDISH.id
            return ActiveCalendarType.entries.firstOrNull { it.id == id } ?: ActiveCalendarType.KURDISH
        }
        set(value) {
            prefs.edit().putString(KEY_WIDGET_PRIMARY_CALENDAR, value.id).apply()
        }

    var widgetTransparency: Int
        get() = prefs.getInt(KEY_WIDGET_TRANSPARENCY, 20)
        set(value) {
            prefs.edit().putInt(KEY_WIDGET_TRANSPARENCY, value.coerceIn(0, 100)).apply()
        }

    var widgetTextSize: WidgetTextSize
        get() {
            val name = prefs.getString(KEY_WIDGET_TEXT_SIZE, WidgetTextSize.MEDIUM.name) ?: WidgetTextSize.MEDIUM.name
            return WidgetTextSize.entries.firstOrNull { it.name == name } ?: WidgetTextSize.MEDIUM
        }
        set(value) {
            prefs.edit().putString(KEY_WIDGET_TEXT_SIZE, value.name).apply()
        }

    var isWidgetShowClock: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_SHOW_CLOCK, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WIDGET_SHOW_CLOCK, value).commit()
        }

    var widgetColorTheme: WidgetColorTheme
        get() {
            val id = prefs.getString(KEY_WIDGET_COLOR_THEME, WidgetColorTheme.DEFAULT.id) ?: WidgetColorTheme.DEFAULT.id
            return WidgetColorTheme.entries.firstOrNull { it.id == id } ?: WidgetColorTheme.DEFAULT
        }
        set(value) {
            prefs.edit().putString(KEY_WIDGET_COLOR_THEME, value.id).commit()
        }

    var isWidgetCentered: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_CENTERED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WIDGET_CENTERED, value).commit()
        }

    var isWidgetShowPrayerTimes: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_SHOW_PRAYER_TIMES, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WIDGET_SHOW_PRAYER_TIMES, value).apply()
        }

    // --- Notification Preferences ---

    var isNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_ENABLED, value).apply()
        }

    var isNotificationShowEvent: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_SHOW_EVENT, false)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_SHOW_EVENT, value).apply()
        }

    var notificationPrimaryCalendar: ActiveCalendarType
        get() {
            val id = prefs.getString(KEY_NOTIF_PRIMARY_CALENDAR, ActiveCalendarType.KURDISH.id) ?: ActiveCalendarType.KURDISH.id
            return ActiveCalendarType.entries.firstOrNull { it.id == id } ?: ActiveCalendarType.KURDISH
        }
        set(value) {
            prefs.edit().putString(KEY_NOTIF_PRIMARY_CALENDAR, value.id).apply()
        }

    var isNotificationShowKurdish: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_SHOW_KURDISH, true)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_SHOW_KURDISH, value).apply()
        }

    var isNotificationShowPersian: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_SHOW_PERSIAN, false)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_SHOW_PERSIAN, value).apply()
        }

    var isNotificationShowGregorian: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_SHOW_GREGORIAN, true)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_SHOW_GREGORIAN, value).apply()
        }

    var isNotificationShowHijri: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_SHOW_HIJRI, false)
        set(value) {
            prefs.edit().putBoolean(KEY_NOTIF_SHOW_HIJRI, value).apply()
        }

    // --- Prayer Times Preferences ---

    var isPrayerTimesEnabled: Boolean
        get() = prefs.getBoolean(KEY_PRAYER_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_PRAYER_ENABLED, value).apply()
        }

    var prayerCalculationMethod: PrayerCalculationMethod
        get() {
            val code = prefs.getString(KEY_PRAYER_METHOD, PrayerCalculationMethod.MWL.code)
            return PrayerCalculationMethod.entries.firstOrNull { it.code == code } ?: PrayerCalculationMethod.MWL
        }
        set(value) {
            prefs.edit().putString(KEY_PRAYER_METHOD, value.code).apply()
        }

    var prayerAsrMethod: PrayerAsrMethod
        get() {
            val name = prefs.getString(KEY_PRAYER_ASR_METHOD, PrayerAsrMethod.SHAFI_STANDARD.name)
            return PrayerAsrMethod.entries.firstOrNull { it.name == name } ?: PrayerAsrMethod.SHAFI_STANDARD
        }
        set(value) {
            prefs.edit().putString(KEY_PRAYER_ASR_METHOD, value.name).apply()
        }

    var isPrayerAutoGps: Boolean
        get() = prefs.getBoolean(KEY_PRAYER_AUTO_GPS, true)
        set(value) {
            prefs.edit().putBoolean(KEY_PRAYER_AUTO_GPS, value).apply()
        }

    var prayerLatitude: Double
        get() = Double.fromBits(prefs.getLong(KEY_PRAYER_LATITUDE, 0.0.toBits()))
        set(value) {
            prefs.edit().putLong(KEY_PRAYER_LATITUDE, value.toBits()).apply()
        }

    var prayerLongitude: Double
        get() = Double.fromBits(prefs.getLong(KEY_PRAYER_LONGITUDE, 0.0.toBits()))
        set(value) {
            prefs.edit().putLong(KEY_PRAYER_LONGITUDE, value.toBits()).apply()
        }

    var hijriOffsetDays: Int
        get() = prefs.getInt("key_hijri_offset", 0).coerceIn(-2, 2)
        set(value) {
            prefs.edit().putInt("key_hijri_offset", value.coerceIn(-2, 2)).apply()
        }

    // --- User Notes ---

    var userNotes: List<UserNote>
        get() = try {
            val array = JSONArray(prefs.getString("key_user_notes", "[]"))
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                UserNote(
                    id = o.getString("id"),
                    kurdishYear = o.getInt("year"),
                    kurdishMonth = o.getInt("month"),
                    kurdishDay = o.getInt("day"),
                    title = o.getString("title"),
                    content = o.getString("content"),
                    timestamp = o.getLong("timestamp")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
        set(value) {
            val array = JSONArray()
            value.forEach { note ->
                array.put(
                    JSONObject()
                        .put("id", note.id)
                        .put("year", note.kurdishYear)
                        .put("month", note.kurdishMonth)
                        .put("day", note.kurdishDay)
                        .put("title", note.title)
                        .put("content", note.content)
                        .put("timestamp", note.timestamp)
                )
            }
            prefs.edit().putString("key_user_notes", array.toString()).apply()
        }

    var prayerCityName: String
        get() = prefs.getString(KEY_PRAYER_CITY_NAME, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_PRAYER_CITY_NAME, value).apply()
        }

    val hasPrayerCity: Boolean
        get() = prayerCityName.isNotBlank()

    var prayerDhuhrOffset: Int
        get() = prefs.getInt("key_prayer_dhuhr_offset", 0)
        set(value) {
            prefs.edit().putInt("key_prayer_dhuhr_offset", value).apply()
        }

    var prayerFajrOffset: Int
        get() = prefs.getInt("key_prayer_fajr_offset", 0)
        set(value) {
            prefs.edit().putInt("key_prayer_fajr_offset", value).apply()
        }

    var prayerAsrOffset: Int
        get() = prefs.getInt("key_prayer_asr_offset", 0)
        set(value) {
            prefs.edit().putInt("key_prayer_asr_offset", value).apply()
        }

    var prayerMaghribOffset: Int
        get() = prefs.getInt("key_prayer_maghrib_offset", 0)
        set(value) {
            prefs.edit().putInt("key_prayer_maghrib_offset", value).apply()
        }

    var prayerIshaOffset: Int
        get() = prefs.getInt("key_prayer_isha_offset", 0)
        set(value) {
            prefs.edit().putInt("key_prayer_isha_offset", value).apply()
        }
}


