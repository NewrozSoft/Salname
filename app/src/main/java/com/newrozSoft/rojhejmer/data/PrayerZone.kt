package com.newrozSoft.rojhejmer.data

import android.content.Context
import java.util.TimeZone

/**
 * GPS locations use the device's zone. A manually chosen city uses its own zone.
 */
fun prayerTimeZone(context: Context, lat: Double, lng: Double): TimeZone {
    if (PreferencesManager(context).isPrayerAutoGps) return TimeZone.getDefault()
    return PrayerTimesDatabaseHelper.getInstance(context).getTimeZoneAt(lat, lng)
        ?: TimeZone.getDefault()
}
