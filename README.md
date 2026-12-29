# Salname (Salnameya Kurdî)

Kurdish calendar for Android: Kurdish, Persian, Gregorian and Hijri dates, offline prayer times, events and home screen widgets.

## Build

Needs JDK 17 and the Android SDK (compileSdk 37).

    ./gradlew testDebugUnitTest assembleDebug

## Data

- Historical events: `app/src/main/resources/history/events.tsv` (from Kurdish Wikipedia, CC BY-SA 4.0). Set the first column to `0` to hide an entry.
- Prayer tables: `app/src/main/assets/databases/rojhejmer_offline_times.db`. After changing it, raise `DB_VERSION` in `PrayerTimesDatabaseHelper`. The `cities` table needs `tz_id` pointing to `zones`.

The older event and database generator scripts predate this layout and need updating before reuse.
