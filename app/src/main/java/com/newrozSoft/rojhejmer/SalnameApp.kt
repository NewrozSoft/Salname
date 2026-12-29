package com.newrozSoft.rojhejmer

import android.app.Application
import com.newrozSoft.rojhejmer.calendar.KurdishCalendarHelper
import com.newrozSoft.rojhejmer.data.PreferencesManager

class SalnameApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KurdishCalendarHelper.hijriOffsetDays = PreferencesManager(this).hijriOffsetDays
    }
}
