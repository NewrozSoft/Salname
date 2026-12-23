package com.newrozSoft.rojhejmer.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PrayerTimesDatabaseHelper(private val context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "rojhejmer_offline_times.db"
        private const val DB_VERSION = 5
        private const val TAG = "PrayerTimesDB"
    }

    private val dbPath: String = context.getDatabasePath(DB_NAME).path

    init {
        copyDatabaseIfNotExist()
    }

    private fun copyDatabaseIfNotExist() {
        val dbFile = File(dbPath)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            try {
                copyDatabase()
                Log.d(TAG, "Database copied successfully.")
            } catch (e: IOException) {
                Log.e(TAG, "Error copying database", e)
            }
        }
    }

    private fun copyDatabase() {
        context.assets.open("databases/$DB_NAME").use { inputStream ->
            FileOutputStream(dbPath).use { outputStream ->
                val buffer = ByteArray(1024)
                var length: Int
                while (inputStream.read(buffer).also { length = it } > 0) {
                    outputStream.write(buffer, 0, length)
                }
                outputStream.flush()
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Nothing to do here since we're using a pre-populated DB
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Drop and recopy if version changes
        if (newVersion > oldVersion) {
            File(dbPath).delete()
            copyDatabaseIfNotExist()
        }
    }

    /**
     * Gets pre-calculated prayer times from the SQLite DB.
     * @param cityId The ID of the city (e.g. "ir_sanandaj")
     * @param dateString The date in "DD-MM-YYYY" format
     */
    fun getPrayerTimesForLocation(lat: Double, lng: Double, dateString: String): PrayerTimesFromDb? {
        var result: PrayerTimesFromDb? = null
        val db = readableDatabase
        
        // 1. Find the nearest city id, BUT ONLY if it's within a reasonable bounding box (e.g. ~1.5 degrees / ~150km)
        // This ensures users in Europe/America don't incorrectly match with a city in the Middle East.
        val threshold = 1.5 
        val cursorCity = db.rawQuery(
            "SELECT source_id, ((lat - ?) * (lat - ?) + (lon - ?) * (lon - ?)) AS dist FROM cities WHERE abs(lat - ?) < ? AND abs(lon - ?) < ? ORDER BY dist ASC LIMIT 1",
            arrayOf(
                lat.toString(), lat.toString(), lng.toString(), lng.toString(),
                lat.toString(), threshold.toString(), lng.toString(), threshold.toString()
            )
        )
        
        var sourceId = -1
        if (cursorCity.moveToFirst()) {
            sourceId = cursorCity.getInt(0)
        }
        cursorCity.close()

        if (sourceId != -1) {
            // 2. Fetch prayer times using the mapped source_id and date (format: MM-DD)
            val cursor = db.rawQuery(
                "SELECT fajr, sunrise, dhuhr, asr, maghrib, isha FROM prayer_times WHERE source_id = ? AND date = ?",
                arrayOf(sourceId.toString(), dateString)
            )

            if (cursor.moveToFirst()) {
                result = PrayerTimesFromDb(
                    fajr = cursor.getString(0),
                    sunrise = cursor.getString(1),
                    dhuhr = cursor.getString(2),
                    asr = cursor.getString(3),
                    maghrib = cursor.getString(4),
                    isha = cursor.getString(5)
                )
            }
            cursor.close()
        }
        
        db.close()
        return result
    }

    /**
     * Gets the nearest city name from the SQLite DB based on latitude and longitude coordinates.
     */
    fun getNearestCityName(lat: Double, lng: Double): String? {
        var cityName: String? = null
        try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT name FROM cities ORDER BY ((lat - ?) * (lat - ?) + (lon - ?) * (lon - ?)) ASC LIMIT 1",
                arrayOf(lat.toString(), lat.toString(), lng.toString(), lng.toString())
            )
            if (cursor.moveToFirst()) {
                cityName = cursor.getString(0)
            }
            cursor.close()
            db.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving nearest city from DB", e)
        }
        return cityName
    }
}

data class PrayerTimesFromDb(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)
