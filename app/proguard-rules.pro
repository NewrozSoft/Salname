# ProGuard / R8 rules for Salname (Rojhejmer)

# Keep model and data classes (enums, preference keys, localization models)
-keepclassmembers class com.newrozSoft.rojhejmer.model.** { *; }
-keepclassmembers class com.newrozSoft.rojhejmer.data.** { *; }
-keepclassmembers enum com.newrozSoft.rojhejmer.data.** { *; }

# Keep AppWidget Providers and Services referenced in AndroidManifest.xml
-keep class com.newrozSoft.rojhejmer.widget.** extends android.appwidget.AppWidgetProvider { *; }
-keep class com.newrozSoft.rojhejmer.widget.** extends android.app.Service { *; }
-keep class com.newrozSoft.rojhejmer.notification.** extends android.content.BroadcastReceiver { *; }
-keep class com.newrozSoft.rojhejmer.notification.** extends android.service.quicksettings.TileService { *; }
